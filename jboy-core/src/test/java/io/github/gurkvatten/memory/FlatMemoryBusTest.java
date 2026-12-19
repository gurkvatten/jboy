package io.github.gurkvatten.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlatMemoryBusTest {
    private MemoryBus bus;

    @BeforeEach
    void setUp() {
        bus = new FlatMemoryBus();
    }

    @Test
    void memoryIsZeroInitialized() {
        assertEquals(0x00, bus.read(0x0000));
        assertEquals(0x00, bus.read(0x8000));
        assertEquals(0x00, bus.read(0xFFFF));
    }

    @Test
    void writeAndReadBackDoesNotAffectNeighboringAddresses() {
        bus.write(0xC000, 0x42);

        assertEquals(0x42, bus.read(0xC000));
        assertEquals(0x00, bus.read(0xBFFF));
        assertEquals(0x00, bus.read(0xC001));
    }

    @Test
    void writingToSameAddressOverwritesPreviousValue() {
        bus.write(0xC000, 0x12);
        bus.write(0xC000, 0x34);

        assertEquals(0x34, bus.read(0xC000));
    }

    @Test
    void supportsLowestAndHighestValidAddresses() {
        bus.write(0x0000, 0x11);
        bus.write(0xFFFF, 0x22);

        assertEquals(0x11, bus.read(0x0000));
        assertEquals(0x22, bus.read(0xFFFF));
    }

    @Test
    void readReturnsUnsignedValueWhenSignBitIsSet() {
        bus.write(0xC000, 0x80);

        assertEquals(0x80, bus.read(0xC000));
    }

    @Test
    void readReturnsUnsignedValueForMaxByte() {
        bus.write(0xC001, 0xFF);

        assertEquals(0xFF, bus.read(0xC001));
    }

    @Test
    void writeMasksValuesAboveEightBits() {
        bus.write(0xC000, 0x1AB);

        assertEquals(0xAB, bus.read(0xC000));
    }

    @Test
    void writeMasksNegativeValuesToEightBits() {
        bus.write(0xC000, -1);
        bus.write(0xC001, -2);

        assertEquals(0xFF, bus.read(0xC000));
        assertEquals(0xFE, bus.read(0xC001));
    }

    @Test
    void addressesAboveSixteenBitsWrapAround() {
        bus.write(0x10000, 0x55);

        assertEquals(0x55, bus.read(0x0000));
        assertEquals(0x55, bus.read(0x10000));
    }

    @Test
    void negativeAddressesWrapAroundToTopOfMemory() {
        bus.write(-1, 0xAA);

        assertEquals(0xAA, bus.read(0xFFFF));
        assertEquals(0xAA, bus.read(-1));
    }
}