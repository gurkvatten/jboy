package io.github.gurkvatten.cpu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ProgramCounterAndStackPointerTest {

    private Registers registers;

    @BeforeEach
    void setUp() {
        registers = new Registers();
    }

    @Test
    void shouldStoreIndependentPCAndSPValues() {
        registers.setPC(0x8123);
        registers.setSP(0xDABC);
        assertPointers(0x8123, 0xDABC);

        registers.setPC(0x1234);
        assertPointers(0x1234, 0xDABC);

        registers.setSP(0x2468);
        assertPointers(0x1234, 0x2468);
    }

    @Test
    void shouldStoreBothUnsignedBoundaries() {
        registers.setPC(0xFFFF);
        registers.setSP(0x0000);
        assertPointers(0xFFFF, 0x0000);

        registers.setPC(0x0000);
        registers.setSP(0xFFFF);
        assertPointers(0x0000, 0xFFFF);
    }

    @Test
    void shouldDiscardBitsAboveSixteenOnWrite() {
        registers.setPC(0x1ABCD);
        registers.setSP(0x23456);
        assertPointers(0xABCD, 0x3456);
    }

    @Test
    void shouldKeepLowSixteenBitsOfNegativeInputs() {
        registers.setPC(-1);
        registers.setSP(-2);
        assertPointers(0xFFFF, 0xFFFE);
    }

    @Test
    void shouldIncrementAndDecrementPCWithoutChangingSP() {
        registers.setPC(0x7FFF);
        registers.setSP(0xCAFE);

        registers.incrementPC();
        assertPointers(0x8000, 0xCAFE);

        registers.decrementPC();
        assertPointers(0x7FFF, 0xCAFE);
    }

    @Test
    void shouldIncrementAndDecrementSPWithoutChangingPC() {
        registers.setPC(0x1234);
        registers.setSP(0x0100);

        registers.decrementSP();
        assertPointers(0x1234, 0x00FF);

        registers.incrementSP();
        assertPointers(0x1234, 0x0100);
    }

    @Test
    void shouldWrapPCWhenIncrementingPastMaximum() {
        registers.setPC(0xFFFF);
        registers.incrementPC();
        assertEquals(0x0000, registers.getPC());
    }

    @Test
    void shouldWrapPCWhenDecrementingBelowZero() {
        registers.setPC(0x0000);
        registers.decrementPC();
        assertEquals(0xFFFF, registers.getPC());
    }

    @Test
    void shouldWrapSPWhenIncrementingPastMaximum() {
        registers.setSP(0xFFFF);
        registers.incrementSP();
        assertEquals(0x0000, registers.getSP());
    }

    @Test
    void shouldWrapSPWhenDecrementingBelowZero() {
        registers.setSP(0x0000);
        registers.decrementSP();
        assertEquals(0xFFFF, registers.getSP());
    }

    @Test
    void shouldPreserveOtherRegistersAfterEachPointerOperation() {
        registers.setAF(0xADA0);
        registers.setBC(0x1234);
        registers.setDE(0x5678);
        registers.setHL(0x9ABC);

        registers.setPC(0xFFFF);
        assertOtherRegistersUnchanged();
        registers.incrementPC();
        assertOtherRegistersUnchanged();
        registers.decrementPC();
        assertOtherRegistersUnchanged();

        registers.setSP(0x0000);
        assertOtherRegistersUnchanged();
        registers.decrementSP();
        assertOtherRegistersUnchanged();
        registers.incrementSP();
        assertOtherRegistersUnchanged();
    }

    private void assertPointers(int expectedPC, int expectedSP) {
        assertAll(
                () -> assertEquals(expectedPC, registers.getPC(), "PC"),
                () -> assertEquals(expectedSP, registers.getSP(), "SP")
        );
    }

    private void assertOtherRegistersUnchanged() {
        assertAll(
                () -> assertEquals(0xADA0, registers.getAF(), "AF including F"),
                () -> assertEquals(0x1234, registers.getBC(), "BC"),
                () -> assertEquals(0x5678, registers.getDE(), "DE"),
                () -> assertEquals(0x9ABC, registers.getHL(), "HL")
        );
    }
}
