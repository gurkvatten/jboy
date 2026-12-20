package io.github.gurkvatten.memory;

import io.github.gurkvatten.cartridge.Cartridge;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MmuTest {
    private MemoryBus mmu;

    @BeforeEach
    void setUp() {
        mmu = new Mmu();
    }

    @Test
    void wramIsReadableAndWritableAcrossFullRange() {
        assertEquals(0x00, mmu.read(0xC000));
        assertEquals(0x00, mmu.read(0xDFFF));

        mmu.write(0xC000, 0x12);
        mmu.write(0xDFFF, 0xFF);

        assertEquals(0x12, mmu.read(0xC000));
        assertEquals(0xFF, mmu.read(0xDFFF));
    }

    @Test
    void hramIsReadableAndWritableAcrossFullRange() {
        assertEquals(0x00, mmu.read(0xFF80));
        assertEquals(0x00, mmu.read(0xFFFE));

        mmu.write(0xFF80, 0x80); 
        mmu.write(0xFFFE, 0x34);

        assertEquals(0x80, mmu.read(0xFF80));
        assertEquals(0x34, mmu.read(0xFFFE));
    }

    @Test
    void writesToWramAreReflectedInEchoRam() {
        mmu.write(0xC000, 0xAB);
        mmu.write(0xDDFF, 0xCD);

        assertEquals(0xAB, mmu.read(0xE000));
        assertEquals(0xCD, mmu.read(0xFDFF));
    }

    @Test
    void writesToEchoRamAreReflectedInWram() {
        mmu.write(0xE000, 0x55);
        mmu.write(0xFDFF, 0xAA);

        assertEquals(0x55, mmu.read(0xC000));
        assertEquals(0xAA, mmu.read(0xDDFF));
    }

    @Test
    void upperWramRegionIsNotMirroredPastEchoRam() {
        mmu.write(0xDE00, 0x42);

        assertEquals(0x42, mmu.read(0xDE00));
        assertEquals(0x00, mmu.read(0xFE00));
    }

    @Test
    void wramAndHramAreIndependent() {
        mmu.write(0xC000, 0x11);
        mmu.write(0xFF80, 0x22);

        assertEquals(0x11, mmu.read(0xC000));
        assertEquals(0x22, mmu.read(0xFF80));
    }

    @Test
    void unmappedAddressesAroundRegionsIgnoreWritesAndReturnFF() {
        int[] unmappedBoundaries = { 0xA000, 0xBFFF };

        for (int addr : unmappedBoundaries) {
            mmu.write(addr, 0x42);
            assertEquals(0xFF, mmu.read(addr));
        }
    }

    @Test
    void adheresToMemoryBusAddressAndValueMaskingContract() {
        mmu.write(0x1C000, 0x1AB);

        assertEquals(0xAB, mmu.read(0xC000));
        assertEquals(0xAB, mmu.read(0x1C000));
    }

    @Test
    void readsFromLoadedCartridgeAcrossRomRange() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0000] = 0x31;
        rom[0x7FFF] = (byte) 0xFE;

        Mmu mmuWithRom = new Mmu(new Cartridge(rom));

        assertEquals(0x31, mmuWithRom.read(0x0000));
        assertEquals(0xFE, mmuWithRom.read(0x7FFF));
        assertEquals(0x00, mmuWithRom.read(0x8000));
    }

    @Test
    void writesToRomSpaceThroughMmuDoNotModifyCartridge() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0100] = 0x5A;

        Mmu mmuWithRom = new Mmu(new Cartridge(rom));
        mmuWithRom.write(0x0100, 0x99);

        assertEquals(0x5A, mmuWithRom.read(0x0100));
    }

    @Test
    void romReadsReturnFFAndWritesAreIgnoredWhenNoCartridgeIsLoaded() {
        mmu.write(0x0000, 0x42);
        mmu.write(0x7FFF, 0x42);

        assertEquals(0xFF, mmu.read(0x0000));
        assertEquals(0xFF, mmu.read(0x7FFF));
    }

    @Test
    void loadCartridgeExposesRomWithoutAffectingInternalRam() {
        Mmu mmuWithLoad = new Mmu();
        mmuWithLoad.write(0xC000, 0x77);

        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0000] = 0x12;
        mmuWithLoad.loadCartridge(new Cartridge(rom));

        assertEquals(0x12, mmuWithLoad.read(0x0000));
        assertEquals(0x77, mmuWithLoad.read(0xC000));
    }

    @Test
    void loadCartridgeRejectsNullWithoutRemovingLoadedCartridge() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0000] = 0x12;

        Mmu mmuWithRom = new Mmu(new Cartridge(rom));

        assertThrows(IllegalArgumentException.class, () -> mmuWithRom.loadCartridge(null));
        assertEquals(0x12, mmuWithRom.read(0x0000));
    }

    @Test
    void vramIsReadableAndWritableAcrossFullRange() {
        assertEquals(0x00, mmu.read(0x8000));
        assertEquals(0x00, mmu.read(0x9FFF));

        mmu.write(0x8000, 0x81);
        mmu.write(0x9FFF, 0xFF);

        assertEquals(0x81, mmu.read(0x8000));
        assertEquals(0xFF, mmu.read(0x9FFF));
    }

    @Test
    void oamIsReadableAndWritableAcrossFullRange() {
        assertEquals(0x00, mmu.read(0xFE00));
        assertEquals(0x00, mmu.read(0xFE9F));

        mmu.write(0xFE00, 0x24);
        mmu.write(0xFE9F, 0xFE);

        assertEquals(0x24, mmu.read(0xFE00));
        assertEquals(0xFE, mmu.read(0xFE9F));
    }

    @Test
    void unusableRegionReturnsFFAndIgnoresWrites() {
        mmu.write(0xFEA0, 0x12);
        mmu.write(0xFEFF, 0x34);

        assertEquals(0xFF, mmu.read(0xFEA0));
        assertEquals(0xFF, mmu.read(0xFEFF));
    }

    @Test
    void ioRegisterRegionIsDistinguishableFromOrdinaryRam() {
        mmu.write(0xFF00, 0x55);
        mmu.write(0xFF7F, 0xAA);

        assertEquals(0xFF, mmu.read(0xFF00));
        assertEquals(0xFF, mmu.read(0xFF7F));
    }

    @Test
    void interruptEnableRegisterIsMappedSeparatelyFromHram() {
        assertEquals(0x00, mmu.read(0xFFFF));

        mmu.write(0xFFFE, 0x11);
        mmu.write(0xFFFF, 0x1F);

        assertEquals(0x11, mmu.read(0xFFFE));
        assertEquals(0x1F, mmu.read(0xFFFF));
    }

    @Test
    void read16AndWrite16FollowLittleEndianByteOrder() {
        mmu.write16(0xC000, 0x1234);

        assertEquals(0x34, mmu.read(0xC000));
        assertEquals(0x12, mmu.read(0xC001));
        assertEquals(0x1234, mmu.read16(0xC000));
    }

    @Test
    void read16AndWrite16AcrossWritableRegionBoundary() {
        mmu.write16(0xFFFE, 0x1F8A);

        assertEquals(0x8A, mmu.read(0xFFFE));
        assertEquals(0x1F, mmu.read(0xFFFF));
        assertEquals(0x1F8A, mmu.read16(0xFFFE));
    }

    @Test
    void write16AcrossRomAndVramBoundaryRespectsRomWriteProtection() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x7FFF] = 0x11;

        Mmu mmuWithRom = new Mmu(new Cartridge(rom));
        mmuWithRom.write16(0x7FFF, 0x5678);

        assertEquals(0x11, mmuWithRom.read(0x7FFF));
        assertEquals(0x56, mmuWithRom.read(0x8000));
        assertEquals(0x5611, mmuWithRom.read16(0x7FFF));
    }

    @Test
    void read16AndWrite16WrapAtUpperAddressBoundary() {
        byte[] rom = new byte[Cartridge.ROM_ONLY_SIZE];
        rom[0x0000] = (byte) 0xAB;

        Mmu mmuWithRom = new Mmu(new Cartridge(rom));
        mmuWithRom.write16(0xFFFF, 0xCD1F);

        assertEquals(0x1F, mmuWithRom.read(0xFFFF));
        assertEquals(0xAB, mmuWithRom.read(0x0000));
        assertEquals(0xAB1F, mmuWithRom.read16(0xFFFF));
    }

    @Test
    void read16AndWrite16MaskAddressesAndValuesTo16Bits() {
        mmu.write16(0x1C000, 0x1ABCD);

        assertEquals(0xABCD, mmu.read16(0xC000));
        assertEquals(0xABCD, mmu.read16(0x1C000));
    }

    @Test
    void wramBoundariesAreReadableAndWritable() {
        mmu.write(0xC000, 0x1A);
        mmu.write(0xDFFF, 0x9F);

        assertEquals(0x1A, mmu.read(0xC000));
        assertEquals(0x9F, mmu.read(0xDFFF));
    }

    @Test
    void echoRamMirrorsWramAtFirstAndLastAddress() {
        mmu.write(0xC000, 0x33);
        mmu.write(0xDDFF, 0x77);

        assertEquals(0x33, mmu.read(0xE000));
        assertEquals(0x77, mmu.read(0xFDFF));

        mmu.write(0xE000, 0x44);
        mmu.write(0xFDFF, 0x88);

        assertEquals(0x44, mmu.read(0xC000));
        assertEquals(0x88, mmu.read(0xDDFF));
    }

    @Test
    void hramBoundariesAreReadableAndWritable() {
        mmu.write(0xFF80, 0x55);
        mmu.write(0xFFFE, 0xAA);

        assertEquals(0x55, mmu.read(0xFF80));
        assertEquals(0xAA, mmu.read(0xFFFE));
    }

    @Test
    void unsigned8BitAnd16BitValuesAreNotSignExtended() {
        mmu.write(0xC000, 0x80);
        mmu.write(0xC001, 0xFF);

        assertEquals(0x80, mmu.read(0xC000));
        assertEquals(0xFF, mmu.read(0xC001));

        mmu.write16(0xC010, 0x8000);
        mmu.write16(0xC012, 0xFFFF);

        assertEquals(0x8000, mmu.read16(0xC010));
        assertEquals(0xFFFF, mmu.read16(0xC012));
    }
}
