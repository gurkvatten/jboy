package io.github.gurkvatten.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
        assertEquals(0xFF, mmu.read(0xFE00));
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
        int[] unmappedBoundaries = { 0xBFFF, 0xFE00, 0xFF7F, 0xFFFF };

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
}