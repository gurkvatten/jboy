package io.github.gurkvatten.cpu;

import io.github.gurkvatten.memory.MemoryBus;

/**
 * Sharp SM83 CPU core handling instruction fetch, decode, and execution.
 *
 * <p>Unsupported and invalid opcode behavior:
 * <ul>
 *   <li>The 11 illegal SM83 opcodes ({@code 0xD3}, {@code 0xDB}, {@code 0xDD}, {@code 0xE3},
 *       {@code 0xE4}, {@code 0xEB}, {@code 0xEC}, {@code 0xED}, {@code 0xF4}, {@code 0xFC},
 *       {@code 0xFD}) throw {@link UnsupportedOperationException} with an explicit invalid-opcode message.</li>
 *   <li>Unimplemented unprefixed and {@code 0xCB}-prefixed opcodes throw
 *       {@link UnsupportedOperationException} and never silently execute as {@code NOP}.</li>
 * </ul>
 */
public class Cpu {
    private static final int CB_PREFIX = 0xCB;

    private final Registers registers;
    private final MemoryBus memory;

    public Cpu(MemoryBus memory) {
        this(new Registers(), memory);
    }

    public Cpu(Registers registers, MemoryBus memory) {
        if (registers == null) {
            throw new IllegalArgumentException("Registers must not be null");
        }
        if (memory == null) {
            throw new IllegalArgumentException("MemoryBus must not be null");
        }
        this.registers = registers;
        this.memory = memory;
    }

    public Registers getRegisters() {
        return registers;
    }

    /**
     * Fetches, decodes, and executes a single instruction starting at {@code PC}.
     *
     * @return the number of T-cycles consumed by the instruction
     */
    public int step() {
        int opcodeAddress = registers.getPC();
        int opcode = fetchByte();

        if (opcode == CB_PREFIX) {
            int cbOpcode = fetchByte();
            return executeCb(cbOpcode, opcodeAddress);
        }

        return execute(opcode, opcodeAddress);
    }

    int fetchByte() {
        int value = memory.read(registers.getPC()) & 0xFF;
        registers.incrementPC();
        return value;
    }

    int fetchWord() {
        int low = fetchByte();
        int high = fetchByte();
        return (high << 8) | low;
    }

    private int execute(int opcode, int opcodeAddress) {
        if (opcode >= 0x40 && opcode <= 0x7F && opcode != 0x76) {
            return executeLdR8R8(opcode);
        }

        return switch (opcode) {
            case 0x00 -> 4;

            case 0x06, 0x0E, 0x16, 0x1E, 0x26, 0x2E, 0x36, 0x3E -> executeLdR8Immediate(opcode);

            case 0x02 -> {
                memory.write(registers.getBC(), registers.getA());
                yield 8;
            }
            case 0x0A -> {
                registers.setA(memory.read(registers.getBC()));
                yield 8;
            }
            case 0x12 -> {
                memory.write(registers.getDE(), registers.getA());
                yield 8;
            }
            case 0x1A -> {
                registers.setA(memory.read(registers.getDE()));
                yield 8;
            }

            case 0x22 -> {
                int hl = registers.getHL();
                memory.write(hl, registers.getA());
                registers.setHL((hl + 1) & 0xFFFF);
                yield 8;
            }
            case 0x2A -> {
                int hl = registers.getHL();
                registers.setA(memory.read(hl));
                registers.setHL((hl + 1) & 0xFFFF);
                yield 8;
            }
            case 0x32 -> {
                int hl = registers.getHL();
                memory.write(hl, registers.getA());
                registers.setHL((hl - 1) & 0xFFFF);
                yield 8;
            }
            case 0x3A -> {
                int hl = registers.getHL();
                registers.setA(memory.read(hl));
                registers.setHL((hl - 1) & 0xFFFF);
                yield 8;
            }

            case 0xE0 -> {
                int offset = fetchByte();
                memory.write(0xFF00 | offset, registers.getA());
                yield 12;
            }
            case 0xF0 -> {
                int offset = fetchByte();
                registers.setA(memory.read(0xFF00 | offset));
                yield 12;
            }
            case 0xE2 -> {
                memory.write(0xFF00 | registers.getC(), registers.getA());
                yield 8;
            }
            case 0xF2 -> {
                registers.setA(memory.read(0xFF00 | registers.getC()));
                yield 8;
            }

            case 0xEA -> {
                int address = fetchWord();
                memory.write(address, registers.getA());
                yield 16;
            }
            case 0xFA -> {
                int address = fetchWord();
                registers.setA(memory.read(address));
                yield 16;
            }

            case 0xD3, 0xDB, 0xDD, 0xE3, 0xE4, 0xEB, 0xEC, 0xED, 0xF4, 0xFC, 0xFD ->
                    throw new UnsupportedOperationException(
                            String.format("Invalid SM83 opcode: 0x%02X at 0x%04X", opcode, opcodeAddress)
                    );
            default -> throw new UnsupportedOperationException(
                    String.format("Unimplemented opcode: 0x%02X at 0x%04X", opcode, opcodeAddress)
            );
        };
    }

    private int executeCb(int cbOpcode, int opcodeAddress) {
        throw new UnsupportedOperationException(
                String.format("Unimplemented CB-prefixed opcode: 0xCB 0x%02X at 0x%04X", cbOpcode, opcodeAddress)
        );
    }

    private int executeLdR8R8(int opcode) {
        int dst = (opcode >> 3) & 0x07;
        int src = opcode & 0x07;
        int value = readOperand8(src);
        writeOperand8(dst, value);
        return (dst == 6 || src == 6) ? 8 : 4;
    }

    private int executeLdR8Immediate(int opcode) {
        int dst = (opcode >> 3) & 0x07;
        int value = fetchByte();
        writeOperand8(dst, value);
        return (dst == 6) ? 12 : 8;
    }

    private int readOperand8(int index) {
        return switch (index) {
            case 0 -> registers.getB();
            case 1 -> registers.getC();
            case 2 -> registers.getD();
            case 3 -> registers.getE();
            case 4 -> registers.getH();
            case 5 -> registers.getL();
            case 6 -> memory.read(registers.getHL());
            case 7 -> registers.getA();
            default -> throw new IllegalArgumentException("Invalid 8-bit operand index: " + index);
        };
    }

    private void writeOperand8(int index, int value) {
        switch (index) {
            case 0 -> registers.setB(value);
            case 1 -> registers.setC(value);
            case 2 -> registers.setD(value);
            case 3 -> registers.setE(value);
            case 4 -> registers.setH(value);
            case 5 -> registers.setL(value);
            case 6 -> memory.write(registers.getHL(), value);
            case 7 -> registers.setA(value);
            default -> throw new IllegalArgumentException("Invalid 8-bit operand index: " + index);
        }
    }
}