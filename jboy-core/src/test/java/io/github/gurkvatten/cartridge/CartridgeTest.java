package io.github.gurkvatten.cartridge;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CartridgeTest {

    @Test
    void rejectsNullRomData() {
        assertThrows(IllegalArgumentException.class, () -> new Cartridge(null));
    }

    @Test
    void rejectsInvalidRomSizes() {
        assertThrows(IllegalArgumentException.class, () -> new Cartridge(new byte[Cartridge.ROM_ONLY_SIZE - 1]));
        assertThrows(IllegalArgumentException.class, () -> new Cartridge(new byte[Cartridge.ROM_ONLY_SIZE + 1]));
    }

    @Test
    void rejectsUnsupportedCartridgeType() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0147] = 0x01;

        assertThrows(UnsupportedOperationException.class, () -> new Cartridge(rom));
    }

    @Test
    void readsUnsignedBytesAcrossFullRomRange() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0000] = (byte) 0x80;
        rom[0x7FFF] = (byte) 0xFF;

        Cartridge cartridge = new Cartridge(rom);

        assertEquals(0x80, cartridge.read(0x0000));
        assertEquals(0xFF, cartridge.read(0x7FFF));
        assertEquals(0xFF, cartridge.read(0x8000));
    }

    @Test
    void writesDoNotModifyRomContents() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0100] = 0x42;

        Cartridge cartridge = new Cartridge(rom);
        cartridge.write(0x0100, 0x99);

        assertEquals(0x42, cartridge.read(0x0100));
    }

    @Test
    void defensivelyCopiesRomData() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0000] = 0x11;

        Cartridge cartridge = new Cartridge(rom);
        rom[0x0000] = 0x22;

        assertEquals(0x11, cartridge.read(0x0000));
    }
}