package io.github.gurkvatten.cartridge;

import java.util.Arrays;

public class Cartridge {
    public static final int ROM_ONLY_SIZE = 0x8000;
    private static final int CARTRIDGE_TYPE_ADDRESS = 0x0147;
    private static final int CARTRIDGE_TYPE_ROM_ONLY = 0x00;

    private final byte[] rom;

    public Cartridge(byte[] romData) {
        if (romData == null) {
            throw new IllegalArgumentException("ROM data must not be null");
        }
        if (romData.length != ROM_ONLY_SIZE) {
            throw new IllegalArgumentException(
                    "Invalid ROM-only cartridge size: expected " + ROM_ONLY_SIZE + " bytes, got " + romData.length
            );
        }

        int cartridgeType = romData[CARTRIDGE_TYPE_ADDRESS] & 0xFF;
        if (cartridgeType != CARTRIDGE_TYPE_ROM_ONLY) {
            throw new UnsupportedOperationException(
                    String.format("Cartridge type %s is not supported", cartridgeType)
            );
        }

        this.rom = Arrays.copyOf(romData, romData.length);
    }

    public int read(int address) {
        int addr = address & 0xFFFF;
        if (addr < rom.length) {
            return rom[addr] & 0xFF;
        }
        return 0xFF;
    }

    public void write(int address, int value) {
        // ROM-only cartridges ignore writes to ROM space (0x0000–0x7FFF).
    }
}
