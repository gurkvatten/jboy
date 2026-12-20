package io.github.gurkvatten.memory;

/**
 * Abstraction for the Game Boy 16-bit memory bus ({@code 0x0000}–{@code 0xFFFF}).
 *
 * <p>All implementations must mask addresses to the lowest 16 bits ({@code address & 0xFFFF})
 * and written values to the lowest 8 bits ({@code value & 0xFF}) rather than throwing
 * exceptions for out-of-range inputs.
 */
public interface MemoryBus {

    /**
     * Reads a single unsigned byte from the given address.
     *
     * @param address 16-bit memory address; only the lowest 16 bits are used
     *                (e.g. {@code 0x10000} wraps to {@code 0x0000}).
     * @return unsigned 8-bit value in the range {@code 0x00}–{@code 0xFF} (0–255).
     */
    int read(int address);

    /**
     * Writes a single byte to the given address.
     *
     * @param address 16-bit memory address; only the lowest 16 bits are used
     *                (e.g. {@code 0x10000} wraps to {@code 0x0000}).
     * @param value   8-bit value to write; only the lowest 8 bits are used.
     */
    void write(int address, int value);


    /**
     * Reads a little-endian 16-bit unsigned value ({@code 0x0000–0xFFFF}) from two consecutive
     * addresses: low byte at {@code address} and high byte at {@code (address + 1) & 0xFFFF}.
     *
     * @param address the starting 16-bit memory address (masked to 16 bits)
     * @return the unsigned 16-bit value
     */
    default int read16(int address) {
        int addr = address & 0xFFFF;
        int low = read(addr) & 0xFF;
        int high = read((addr + 1) & 0xFFFF) & 0xFF;
        return (high << 8) | low;
    }

    /**
     * Writes a little-endian 16-bit value to two consecutive addresses: low byte at
     * {@code address} and high byte at {@code (address + 1) & 0xFFFF}.
     *
     * @param address the starting 16-bit memory address (masked to 16 bits)
     * @param value   the 16-bit value to write (masked to 16 bits)
     */
    default void write16(int address, int value) {
        int addr = address & 0xFFFF;
        write(addr, value & 0xFF);
        write((addr + 1) & 0xFFFF, (value >> 8) & 0xFF);
    }
}