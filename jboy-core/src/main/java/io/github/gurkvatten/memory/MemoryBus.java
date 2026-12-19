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
}