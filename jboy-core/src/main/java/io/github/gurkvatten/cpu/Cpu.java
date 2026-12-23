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
        return switch (opcode) {
            case 0x00 -> 4; // NOP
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
}