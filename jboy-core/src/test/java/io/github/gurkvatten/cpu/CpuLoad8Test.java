package io.github.gurkvatten.cpu;

import io.github.gurkvatten.memory.FlatMemoryBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpuLoad8Test {

    private FlatMemoryBus memory;
    private Registers registers;
    private Cpu cpu;

    @BeforeEach
    void setUp() {
        memory = new FlatMemoryBus();
        registers = new Registers();
        cpu = new Cpu(registers, memory);
    }

    @Test
    void allLdR8R8AndIndirectHlOpcodesTransferValueWithCorrectCyclesAndUnchangedFlags() {
        for (int dst = 0; dst < 8; dst++) {
            for (int src = 0; src < 8; src++) {
                int opcode = 0x40 | (dst << 3) | src;
                if (opcode == 0x76) {
                    continue; // HALT, not LD [HL], [HL]
                }

                FlatMemoryBus mem = new FlatMemoryBus();
                Registers regs = new Registers();
                Cpu localCpu = new Cpu(regs, mem);

                regs.setPC(0x0100);
                regs.setB(0x11);
                regs.setC(0x22);
                regs.setD(0x33);
                regs.setE(0x44);
                regs.setHL(0xC123);
                regs.setA(0x77);
                regs.setF(0xF0);
                mem.write(0xC123, 0x66);
                mem.write(0x0100, opcode);

                int expectedValue = readOperand(regs, mem, src);
                int expectedCycles = (dst == 6 || src == 6) ? 8 : 4;

                int cycles = localCpu.step();

                assertEquals(expectedCycles, cycles,
                        String.format("Cycles mismatch for opcode 0x%02X", opcode));
                assertEquals(0x0101, regs.getPC(),
                        String.format("PC mismatch for opcode 0x%02X", opcode));
                assertEquals(0xF0, regs.getF(),
                        String.format("Flags changed for opcode 0x%02X", opcode));
                assertEquals(expectedValue, readOperand(regs, mem, dst),
                        String.format("Destination value mismatch for opcode 0x%02X", opcode));
                assertEquals(expectedValue, readOperand(regs, mem, dst),
                        String.format("Destination value mismatch for opcode 0x%02X", opcode));

                if (dst != 4 && dst != 5) {
                    assertEquals(0xC123, regs.getHL(),
                            String.format("HL unexpectedly changed for opcode 0x%02X",
                                    opcode));
                }
            }
        }
    }

    @Test
    void opcode0x76IsNotHandledAs8BitLoad() {
        registers.setPC(0x0100);
        memory.write(0x0100, 0x76);

        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                cpu::step);

        assertTrue(ex.getMessage().contains("Unimplemented opcode: 0x76"));
        assertEquals(0x0101, registers.getPC());
    }

    @Test
    void allLdR8ImmediateAndIndirectHlImmediateOpcodesLoadImmediateByte() {
        for (int dst = 0; dst < 8; dst++) {
            int opcode = (dst << 3) | 0x06;

            FlatMemoryBus mem = new FlatMemoryBus();
            Registers regs = new Registers();
            Cpu localCpu = new Cpu(regs, mem);

            regs.setPC(0x0200);
            regs.setHL(0xC200);
            regs.setF(0xA0);
            mem.write(0x0200, opcode);
            mem.write(0x0201, 0xAB);

            int cycles = localCpu.step();

            assertEquals(dst == 6 ? 12 : 8, cycles,
                    String.format("Cycles mismatch for opcode 0x%02X", opcode));
            assertEquals(0x0202, regs.getPC(), String.format("PC mismatch for opcode 0x%02X",
                            opcode));
            assertEquals(0xA0, regs.getF(), String.format("Flags changed for opcode 0x%02X",
                    opcode));
            assertEquals(0xAB, readOperand(regs, mem, dst),
                    String.format("Destination value mismatch for opcode 0x%02X", opcode));

            if (dst == 6) {
                assertEquals(0xC200, regs.getHL());
            }
        }
    }

    @Test
    void indirectBcAndDeLoadsTransferBetweenAAndMemoryWithoutModifyingPointers() {
        // LD [BC], A (0x02)
        registers.setPC(0x0300);
        registers.setBC(0xC010);
        registers.setA(0x5A);
        registers.setF(0x50);
        memory.write(0x0300, 0x02);

        assertEquals(8, cpu.step());
        assertEquals(0x5A, memory.read(0xC010));
        assertEquals(0xC010, registers.getBC());
        assertEquals(0x0301, registers.getPC());
        assertEquals(0x50, registers.getF());

        // LD A, [BC] (0x0A)
        registers.setA(0x00);
        memory.write(0xC010, 0x9E);
        memory.write(0x0301, 0x0A);

        assertEquals(8, cpu.step());
        assertEquals(0x9E, registers.getA());
        assertEquals(0xC010, registers.getBC());
        assertEquals(0x0302, registers.getPC());
        assertEquals(0x50, registers.getF());

        // LD [DE], A (0x12)
        registers.setDE(0xC020);
        registers.setA(0x3C);
        memory.write(0x0302, 0x12);

        assertEquals(8, cpu.step());
        assertEquals(0x3C, memory.read(0xC020));
        assertEquals(0xC020, registers.getDE());
        assertEquals(0x0303, registers.getPC());
        assertEquals(0x50, registers.getF());

        // LD A, [DE] (0x1A)
        registers.setA(0x00);
        memory.write(0xC020, 0xE7);
        memory.write(0x0303, 0x1A);

        assertEquals(8, cpu.step());
        assertEquals(0xE7, registers.getA());
        assertEquals(0xC020, registers.getDE());
        assertEquals(0x0304, registers.getPC());
        assertEquals(0x50, registers.getF());
    }

    @Test
    void indirectHlIncrementAndDecrementLoadsUpdateHlAndWrapAtBoundaries() {
        // LD [HL+], A (0x22) normal
        registers.setPC(0x0400);
        registers.setHL(0xC000);
        registers.setA(0x41);
        registers.setF(0xF0);
        memory.write(0x0400, 0x22);

        assertEquals(8, cpu.step());
        assertEquals(0x41, memory.read(0xC000));
        assertEquals(0xC001, registers.getHL());
        assertEquals(0x0401, registers.getPC());
        assertEquals(0xF0, registers.getF());

        // LD [HL+], A (0x22) wrap 0xFFFF -> 0x0000
        registers.setHL(0xFFFF);
        registers.setA(0x42);
        memory.write(0x0401, 0x22);

        assertEquals(8, cpu.step());
        assertEquals(0x42, memory.read(0xFFFF));
        assertEquals(0x0000, registers.getHL());
        assertEquals(0xF0, registers.getF());

        // LD A, [HL+] (0x2A) wrap 0xFFFF -> 0x0000
        registers.setHL(0xFFFF);
        registers.setA(0x00);
        memory.write(0xFFFF, 0x84);
        memory.write(0x0402, 0x2A);

        assertEquals(8, cpu.step());
        assertEquals(0x84, registers.getA());
        assertEquals(0x0000, registers.getHL());
        assertEquals(0xF0, registers.getF());

        // LD [HL-], A (0x32) wrap 0x0000 -> 0xFFFF
        registers.setHL(0x0000);
        registers.setA(0x99);
        memory.write(0x0403, 0x32);

        assertEquals(8, cpu.step());
        assertEquals(0x99, memory.read(0x0000));
        assertEquals(0xFFFF, registers.getHL());
        assertEquals(0xF0, registers.getF());

        // LD A, [HL-] (0x3A) wrap 0x0000 -> 0xFFFF
        registers.setHL(0x0000);
        registers.setA(0x00);
        memory.write(0x0000, 0x7E);
        memory.write(0x0404, 0x3A);

        assertEquals(8, cpu.step());
        assertEquals(0x7E, registers.getA());
        assertEquals(0xFFFF, registers.getHL());
        assertEquals(0xF0, registers.getF());
    }

    @Test
    void ldhImmediateAndCOffsetLoadsAccessHighRamPageIncludingBoundaries() {
        int[] offsets = {0x00, 0x42, 0xFF};

        for (int offset : offsets) {
            int expectedAddress = 0xFF00 | offset;

            // LDH [a8], A (0xE0)
            registers.setPC(0x0500);
            registers.setA(0x31);
            registers.setF(0xC0);
            memory.write(0x0500, 0xE0);
            memory.write(0x0501, offset);

            assertEquals(12, cpu.step());
            assertEquals(0x31, memory.read(expectedAddress));
            assertEquals(0x0502, registers.getPC());
            assertEquals(0xC0, registers.getF());

            // LDH A, [a8] (0xF0)
            registers.setA(0x00);
            memory.write(expectedAddress, 0x62);
            memory.write(0x0502, 0xF0);
            memory.write(0x0503, offset);

            assertEquals(12, cpu.step());
            assertEquals(0x62, registers.getA());
            assertEquals(0x0504, registers.getPC());
            assertEquals(0xC0, registers.getF());

            // LDH [C], A (0xE2)
            registers.setC(offset);
            registers.setA(0x93);
            memory.write(0x0504, 0xE2);

            assertEquals(8, cpu.step());
            assertEquals(0x93, memory.read(expectedAddress));
            assertEquals(offset, registers.getC());
            assertEquals(0x0505, registers.getPC());
            assertEquals(0xC0, registers.getF());

            // LDH A, [C] (0xF2)
            registers.setA(0x00);
            memory.write(expectedAddress, 0xC4);
            memory.write(0x0505, 0xF2);

            assertEquals(8, cpu.step());
            assertEquals(0xC4, registers.getA());
            assertEquals(offset, registers.getC());
            assertEquals(0x0506, registers.getPC());
            assertEquals(0xC0, registers.getF());
        }
    }

    @Test
    void directAbsolute16BitLoadsDecodeLittleEndianAddressAndHandlePcWrap() {
        // LD [a16], A (0xEA)
        registers.setPC(0x0600);
        registers.setA(0xD5);
        registers.setF(0x30);
        memory.write(0x0600, 0xEA);
        memory.write(0x0601, 0x34);
        memory.write(0x0602, 0x12);

        assertEquals(16, cpu.step());
        assertEquals(0xD5, memory.read(0x1234));
        assertEquals(0x0603, registers.getPC());
        assertEquals(0x30, registers.getF());

        // LD A, [a16] (0xFA) with PC wrapping across 0xFFFF -> 0x0000
        registers.setPC(0xFFFE);
        registers.setA(0x00);
        memory.write(0xFFFE, 0xFA);
        memory.write(0xFFFF, 0x78);
        memory.write(0x0000, 0x56);
        memory.write(0x5678, 0xB9);

        assertEquals(16, cpu.step());
        assertEquals(0xB9, registers.getA());
        assertEquals(0x0001, registers.getPC());
        assertEquals(0x30, registers.getF());
    }

    private int readOperand(Registers regs, FlatMemoryBus mem, int index) {
        return switch (index) {
            case 0 -> regs.getB();
            case 1 -> regs.getC();
            case 2 -> regs.getD();
            case 3 -> regs.getE();
            case 4 -> regs.getH();
            case 5 -> regs.getL();
            case 6 -> mem.read(regs.getHL());
            case 7 -> regs.getA();
            default -> throw new IllegalArgumentException("Invalid operand index: " + index);
        };
    }
}
