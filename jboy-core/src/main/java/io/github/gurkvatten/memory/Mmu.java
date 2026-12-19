package io.github.gurkvatten.memory;

import io.github.gurkvatten.cartridge.Cartridge;

public class Mmu implements MemoryBus {
    private static final int ROM_END = 0x7FFF;
    private static final int WRAM_START = 0xC000;
    private static final int WRAM_END = 0xDFFF;
    private static final int ECHO_START = 0xE000;
    private static final int ECHO_END = 0xFDFF;
    private static final int HRAM_START = 0xFF80;
    private static final int HRAM_END = 0xFFFE;

    private final byte[] wram = new byte[0x2000];
    private final byte[] hram = new byte[0x7F];
    private Cartridge cartridge;

    public Mmu() {
    }

    public Mmu(Cartridge cartridge) {
        this.cartridge = cartridge;
    }

    public void loadCartridge(Cartridge cartridge) {
        if (cartridge == null) {
            throw new IllegalArgumentException("Cartridge must not be null");
        }
        this.cartridge = cartridge;
    }

    @Override
    public int read(int address) {
        int addr = address & 0xFFFF;


        if (addr <= ROM_END) {
            return cartridge != null ? cartridge.read(addr) : 0xFF;
        }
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

        if (addr <= ROM_END) {
            if (cartridge != null) {
                cartridge.write(addr, value & 0xFF);
            }
        } else if (addr >= WRAM_START && addr <= WRAM_END) {
            wram[addr - WRAM_START] = byteVal;
        } else if (addr >= ECHO_START && addr <= ECHO_END) {
            wram[addr - ECHO_START] = byteVal;
        } else if (addr >= HRAM_START && addr <= HRAM_END) {
            hram[addr - HRAM_START] = byteVal;
        }
    }
}
