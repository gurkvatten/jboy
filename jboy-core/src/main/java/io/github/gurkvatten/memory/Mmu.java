package io.github.gurkvatten.memory;

import io.github.gurkvatten.cartridge.Cartridge;

/**
 * Memory Management Unit (MMU) implementing the original Game Boy (DMG) memory map.
 *
 * <p>Currently mapped regions:
 * <ul>
 *   <li>{@code 0x0000–0x7FFF}: Cartridge ROM (returns {@code 0xFF} if no cartridge is loaded)</li>
 *   <li>{@code 0x8000–0x9FFF}: Video RAM (VRAM)</li>
 *   <li>{@code 0xC000–0xDFFF}: Work RAM (WRAM)</li>
 *   <li>{@code 0xE000–0xFDFF}: Echo RAM (mirrors {@code 0xC000–0xDDFF})</li>
 *   <li>{@code 0xFE00–0xFE9F}: Object Attribute Memory (OAM)</li>
 *   <li>{@code 0xFEA0–0xFEFF}: Unusable memory (reads return {@code 0xFF}, writes are ignored)</li>
 *   <li>{@code 0xFF00–0xFF7F}: Hardware I/O registers (unimplemented; reads return {@code 0xFF}, writes are ignored)</li>
 *   <li>{@code 0xFF80–0xFFFE}: High RAM (HRAM)</li>
 *   <li>{@code 0xFFFF}: Interrupt Enable (IE) register</li>
 * </ul>
 *
 * <p>Unsupported hardware behavior:
 * <ul>
 *   <li>External cartridge RAM ({@code 0xA000–0xBFFF}) is not mapped; reads return {@code 0xFF} and writes are ignored.</li>
 *   <li>Timing-dependent PPU access restrictions on VRAM and OAM are not enforced.</li>
 *   <li>I/O registers, DMA transfers, timers, audio, joypad, and interrupt processing are not yet implemented.</li>
 * </ul>
 */
public class Mmu implements MemoryBus {
    private static final int ROM_END = 0x7FFF;
    private static final int VRAM_START = 0x8000;
    private static final int VRAM_END = 0x9FFF;
    private static final int WRAM_START = 0xC000;
    private static final int WRAM_END = 0xDFFF;
    private static final int ECHO_START = 0xE000;
    private static final int ECHO_END = 0xFDFF;
    private static final int OAM_START = 0xFE00;
    private static final int OAM_END = 0xFE9F;
    private static final int UNUSABLE_START = 0xFEA0;
    private static final int UNUSABLE_END = 0xFEFF;
    private static final int IO_START = 0xFF00;
    private static final int IO_END = 0xFF7F;
    private static final int HRAM_START = 0xFF80;
    private static final int HRAM_END = 0xFFFE;
    private static final int IE_ADDRESS = 0xFFFF;

    private final byte[] vram = new byte[0x2000];
    private final byte[] wram = new byte[0x2000];
    private final byte[] oam = new byte[0xA0];
    private final byte[] hram = new byte[0x7F];
    private byte interruptEnable;
    private Cartridge cartridge;

    public Mmu() {
    }

    public Mmu(Cartridge cartridge) {
        loadCartridge(cartridge);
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
        if (addr >= VRAM_START && addr <= VRAM_END) {
            return vram[addr - VRAM_START] & 0xFF;
        }
        if (addr >= WRAM_START && addr <= WRAM_END) {
            return wram[addr - WRAM_START] & 0xFF;
        }
        if (addr >= ECHO_START && addr <= ECHO_END) {
            return wram[addr - ECHO_START] & 0xFF;
        }
        if (addr >= OAM_START && addr <= OAM_END) {
            return oam[addr - OAM_START] & 0xFF;
        }
        if (addr >= UNUSABLE_START && addr <= UNUSABLE_END) {
            return 0xFF;
        }
        if (addr >= IO_START && addr <= IO_END) {
            return readIoRegister(addr);
        }
        if (addr >= HRAM_START && addr <= HRAM_END) {
            return hram[addr - HRAM_START] & 0xFF;
        }
        if (addr == IE_ADDRESS) {
            return interruptEnable & 0xFF;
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
        } else if (addr >= VRAM_START && addr <= VRAM_END) {
            vram[addr - VRAM_START] = byteVal;
        } else if (addr >= WRAM_START && addr <= WRAM_END) {
            wram[addr - WRAM_START] = byteVal;
        } else if (addr >= ECHO_START && addr <= ECHO_END) {
            wram[addr - ECHO_START] = byteVal;
        } else if (addr >= OAM_START && addr <= OAM_END) {
            oam[addr - OAM_START] = byteVal;
        } else if (addr >= UNUSABLE_START && addr <= UNUSABLE_END) {
            // Unusable region: writes are ignored.
        } else if (addr >= IO_START && addr <= IO_END) {
            writeIoRegister(addr, value & 0xFF);
        } else if (addr >= HRAM_START && addr <= HRAM_END) {
            hram[addr - HRAM_START] = byteVal;
        } else if (addr == IE_ADDRESS) {
            interruptEnable = byteVal;
        }
    }

    private int readIoRegister(int address) {
        // Hardware I/O registers (0xFF00–0xFF7F) are not yet implemented.
        return 0xFF;
    }

    private void writeIoRegister(int address, int value) {
        // Hardware I/O registers (0xFF00–0xFF7F) are not yet implemented.
    }
}