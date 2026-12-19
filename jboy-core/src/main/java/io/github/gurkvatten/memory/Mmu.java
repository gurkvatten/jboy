package io.github.gurkvatten.memory;

public class Mmu implements MemoryBus {
    private static final int WRAM_START = 0xC000;
    private static final int WRAM_END = 0xDFFF;
    private static final int ECHO_START = 0xE000;
    private static final int ECHO_END = 0xFDFF;
    private static final int HRAM_START = 0xFF80;
    private static final int HRAM_END = 0xFFFE;

    private final byte[] wram = new byte[0x2000];
    private final byte[] hram = new byte[0x7F];

    @Override
    public int read(int address) {
        int addr = address & 0xFFFF;

        if (addr >= WRAM_START && addr <= WRAM_END) {
            return wram[addr - WRAM_START] & 0xFF;
        }
        if (addr >= ECHO_START && addr <= ECHO_END) {
            return wram[addr - ECHO_START] & 0xFF;
        }
        if (addr >= HRAM_START && addr <= HRAM_END) {
            return hram[addr - HRAM_START] & 0xFF;
        }

        return 0xFF;
    }

    @Override
    public void write(int address, int value) {
        int addr = address & 0xFFFF;
        byte byteVal = (byte) (value & 0xFF);

        if (addr >= WRAM_START && addr <= WRAM_END) {
            wram[addr - WRAM_START] = byteVal;
        } else if (addr >= ECHO_START && addr <= ECHO_END) {
            wram[addr - ECHO_START] = byteVal;
        } else if (addr >= HRAM_START && addr <= HRAM_END) {
            hram[addr - HRAM_START] = byteVal;
        }
    }
}
