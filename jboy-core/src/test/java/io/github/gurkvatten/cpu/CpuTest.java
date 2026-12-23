package io.github.gurkvatten.cpu;

import io.github.gurkvatten.memory.MemoryBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpuTest {

    private TestMemoryBus memory;
    private Registers registers;
    private Cpu cpu;

    @BeforeEach
    void setUp() {
        memory = new TestMemoryBus();
        registers = new Registers();
        cpu = new Cpu(registers, memory);
    }

    @Test
    void rejectsNullDependencies() {
        assertThrows(IllegalArgumentException.class, () -> new Cpu(null));
        assertThrows(IllegalArgumentException.class, () -> new Cpu(null, memory));
        assertThrows(IllegalArgumentException.class, () -> new Cpu(registers, null));
    }

    @Test
    void stepFetchesAndExecutesNopAtPc() {
        registers.setPC(0x0100);
        memory.write(0x0100, 0x00); // NOP

        int cycles = cpu.step();

        assertEquals(4, cycles);
        assertEquals(0x0101, registers.getPC());
    }

    @Test
    void fetchByteAndFetchWordAdvancePcInLittleEndianOrder() {
        registers.setPC(0xC000);
        memory.write(0xC000, 0xFE);
        memory.write(0xC001, 0x34);
        memory.write(0xC002, 0x12);

        assertEquals(0xFE, cpu.fetchByte());
        assertEquals(0xC001, registers.getPC());

        assertEquals(0x1234, cpu.fetchWord());
        assertEquals(0xC003, registers.getPC());
    }

    @Test
    void pcWrapsAtUpperBoundaryOnOpcodeAndWordFetch() {
        registers.setPC(0xFFFF);
        memory.write(0xFFFF, 0x00); // NOP

        int cycles = cpu.step();

        assertEquals(4, cycles);
        assertEquals(0x0000, registers.getPC());

        registers.setPC(0xFFFF);
        memory.write(0xFFFF, 0x78);
        memory.write(0x0000, 0x56);

        assertEquals(0x5678, cpu.fetchWord());
        assertEquals(0x0001, registers.getPC());
    }

    @Test
    void cbPrefixedOpcodeIsDistinguishedFromUnprefixedOpcode() {
        registers.setPC(0x0100);
        memory.write(0x0100, 0xCB);
        memory.write(0x0101, 0x00);

        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, cpu::step);

        assertTrue(ex.getMessage().contains("0xCB 0x00"));
        assertEquals(0x0102, registers.getPC());
    }

    @Test
    void invalidSm83OpcodesThrowUnsupportedOperationException() {
        int[] invalidOpcodes = {
                0xD3, 0xDB, 0xDD, 0xE3, 0xE4, 0xEB, 0xEC, 0xED, 0xF4, 0xFC, 0xFD
        };

        for (int opcode : invalidOpcodes) {
            registers.setPC(0x0200);
            memory.write(0x0200, opcode);

            UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, cpu::step);
            assertTrue(ex.getMessage().contains("Invalid SM83 opcode"));
            assertEquals(0x0201, registers.getPC());
        }
    }

    @Test
    void unimplementedOpcodeThrowsInsteadOfExecutingAsNop() {
        registers.setPC(0x0300);
        memory.write(0x0300, 0x01);

        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, cpu::step);

        assertTrue(ex.getMessage().contains("Unimplemented opcode: 0x01"));
        assertEquals(0x0301, registers.getPC());
    }

    private static class TestMemoryBus implements MemoryBus {
        private final byte[] ram = new byte[0x10000];

        @Override
        public int read(int address) {
            return ram[address & 0xFFFF] & 0xFF;
        }

        @Override
        public void write(int address, int value) {
            ram[address & 0xFFFF] = (byte) (value & 0xFF);
        }
    }
}