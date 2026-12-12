package io.github.gurkvatten.cpu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RegistersTest {

    private Registers registers;

    @BeforeEach
    public void setUp() {
        registers = new Registers();
    }

    @Test
    public void shouldStoreRegisterValue() {
        registers.setA(42);
        assertEquals(42, registers.getA());
    }

    @Test
    public void shouldStoreMaximumRegisterValue() {
        registers.setA(255);
        assertEquals(255, registers.getA());
    }

    @Test
    public void shouldStoreMinimumRegisterValue() {
        registers.setA(42);
        registers.setA(0);
        assertEquals(0, registers.getA());
    }

    @Test
    public void shouldWrapOnOverflow() {
        registers.setA(256);
        assertEquals(0, registers.getA());

        registers.setA(257);
        assertEquals(1, registers.getA());
    }

    @Test
    public void shouldMaskNegativeValue() {
        registers.setA(-1);
        assertEquals(255, registers.getA());

        registers.setF(-1);
        assertEquals(240, registers.getF());
    }

    @Test
    public void shouldClearLowerBitsOfFlagRegister() {
        registers.setF(255);
        assertEquals(240, registers.getF());
    }

    @Test
    public void shouldEnforceEightBitWidthForAllRegisters() {
        registers.setA(0x1FF);
        registers.setB(0x1FF);
        registers.setC(0x1FF);
        registers.setD(0x1FF);
        registers.setE(0x1FF);
        registers.setF(0x1FF);
        registers.setH(0x1FF);
        registers.setL(0x1FF);

        assertEquals(0xFF, registers.getA());
        assertEquals(0xFF, registers.getB());
        assertEquals(0xFF, registers.getC());
        assertEquals(0xFF, registers.getD());
        assertEquals(0xFF, registers.getE());
        assertEquals(0xF0, registers.getF());
        assertEquals(0xFF, registers.getH());
        assertEquals(0xFF, registers.getL());
    }

    @Test
    public void shouldKeepRegistersIndependent() {
        registers.setA(10);
        registers.setB(20);
        registers.setC(30);
        registers.setD(40);
        registers.setE(50);
        registers.setF(0x60);
        registers.setH(70);
        registers.setL(80);

        registers.setA(99);
        assertAllRegisters(99, 20, 30, 40, 50, 0x60, 70, 80);

        registers.setB(101);
        assertAllRegisters(99, 101, 30, 40, 50, 0x60, 70, 80);

        registers.setC(102);
        assertAllRegisters(99, 101, 102, 40, 50, 0x60, 70, 80);

        registers.setD(103);
        assertAllRegisters(99, 101, 102, 103, 50, 0x60, 70, 80);

        registers.setE(104);
        assertAllRegisters(99, 101, 102, 103, 104, 0x60, 70, 80);

        registers.setF(0xB0);
        assertAllRegisters(99, 101, 102, 103, 104, 0xB0, 70, 80);

        registers.setH(106);
        assertAllRegisters(99, 101, 102, 103, 104, 0xB0, 106, 80);

        registers.setL(107);
        assertAllRegisters(99, 101, 102, 103, 104, 0xB0, 106, 107);
    }

    private void assertAllRegisters(int a, int b, int c, int d, int e, int f, int h, int l) {
        assertEquals(a, registers.getA());
        assertEquals(b, registers.getB());
        assertEquals(c, registers.getC());
        assertEquals(d, registers.getD());
        assertEquals(e, registers.getE());
        assertEquals(f, registers.getF());
        assertEquals(h, registers.getH());
        assertEquals(l, registers.getL());
    }

    @Test
    public void shouldCombineHighAndLowRegistersIntoBC() {
        registers.setB(0x12);
        registers.setC(0x34);
        assertEquals(0x1234, registers.getBC());
    }

    @Test
    public void shouldSplitBCIntoHighAndLowRegisters() {
        registers.setBC(0xABCD);
        assertEquals(0xAB, registers.getB());
        assertEquals(0xCD, registers.getC());
    }

    @Test
    public void shouldStoreMaximum16BitValueInBC() {
        registers.setBC(0xFFFF);
        assertEquals(0xFFFF, registers.getBC());
    }

    @Test
    public void shouldStoreMinimum16BitValueInBC() {
        registers.setBC(0x1234);
        registers.setBC(0x0000);
        assertEquals(0x0000, registers.getBC());
    }

    @Test
    public void shouldWrapBCOnExact16BitOverflow() {
        registers.setBC(0x10000);
        assertEquals(0x0000, registers.getBC());
    }

    @Test
    public void shouldMaskUpperBitsOn16BitOverflow() {
        registers.setBC(0x12345);
        assertEquals(0x2345, registers.getBC());
    }

    @Test
    public void shouldMaskNegativeValueInBC() {
        registers.setBC(-1);
        assertEquals(0xFFFF, registers.getBC());
    }

    @Test
    public void shouldClearLowerFourBitsWhenSettingMaxAF() {
        registers.setAF(0xFFFF);
        assertEquals(0xFFF0, registers.getAF());
    }

    @Test
    public void shouldClearLowerFourBitsWhenSettingAF() {
        registers.setAF(0x1234);
        assertEquals(0x1230, registers.getAF());
    }

    @Test
    public void shouldCombineAllRegisterPairs() {
        registers.setA(0x12);
        registers.setF(0x30);
        registers.setB(0x45);
        registers.setC(0x67);
        registers.setD(0x89);
        registers.setE(0xAB);
        registers.setH(0xCD);
        registers.setL(0xEF);

        assertEquals(0x1230, registers.getAF());
        assertEquals(0x4567, registers.getBC());
        assertEquals(0x89AB, registers.getDE());
        assertEquals(0xCDEF, registers.getHL());
    }

    @Test
    public void shouldSplitAllRegisterPairs() {
        registers.setAF(0x1234);
        registers.setBC(0x4567);
        registers.setDE(0x89AB);
        registers.setHL(0xCDEF);

        assertEquals(0x12, registers.getA());
        assertEquals(0x30, registers.getF());
        assertEquals(0x45, registers.getB());
        assertEquals(0x67, registers.getC());
        assertEquals(0x89, registers.getD());
        assertEquals(0xAB, registers.getE());
        assertEquals(0xCD, registers.getH());
        assertEquals(0xEF, registers.getL());
    }

    @Test
    public void shouldKeepRegisterPairsIndependent() {
        registers.setAF(0x1110);
        registers.setBC(0x2222);
        registers.setDE(0x3333);
        registers.setHL(0x4444);

        registers.setAF(0xAAA0);
        assertAllRegisterPairs(0xAAA0, 0x2222, 0x3333, 0x4444);

        registers.setBC(0xBBBB);
        assertAllRegisterPairs(0xAAA0, 0xBBBB, 0x3333, 0x4444);

        registers.setDE(0xCCCC);
        assertAllRegisterPairs(0xAAA0, 0xBBBB, 0xCCCC, 0x4444);

        registers.setHL(0xDDDD);
        assertAllRegisterPairs(0xAAA0, 0xBBBB, 0xCCCC, 0xDDDD);
    }

    @Test
    public void shouldEnforceSixteenBitWidthForAllRegisterPairs() {
        registers.setAF(0x1FFFF);
        registers.setBC(0x1FFFF);
        registers.setDE(0x1FFFF);
        registers.setHL(0x1FFFF);

        assertEquals(0xFFF0, registers.getAF());
        assertEquals(0xFFFF, registers.getBC());
        assertEquals(0xFFFF, registers.getDE());
        assertEquals(0xFFFF, registers.getHL());
    }

    @Test
    public void shouldReflectIndividualRegisterChangesInPairs() {
        registers.setAF(0x1230);
        registers.setBC(0x4567);
        registers.setDE(0x89AB);
        registers.setHL(0xCDEF);

        registers.setA(0xAA);
        assertEquals(0xAA30, registers.getAF());
        registers.setF(0xF0);
        assertEquals(0xAAF0, registers.getAF());

        registers.setB(0xBB);
        assertEquals(0xBB67, registers.getBC());
        registers.setC(0xCC);
        assertEquals(0xBBCC, registers.getBC());

        registers.setD(0xDD);
        assertEquals(0xDDAB, registers.getDE());
        registers.setE(0xEE);
        assertEquals(0xDDEE, registers.getDE());

        registers.setH(0x11);
        assertEquals(0x11EF, registers.getHL());
        registers.setL(0x22);
        assertEquals(0x1122, registers.getHL());
    }

    private void assertAllRegisterPairs(int af, int bc, int de, int hl) {
        assertEquals(af, registers.getAF());
        assertEquals(bc, registers.getBC());
        assertEquals(de, registers.getDE());
        assertEquals(hl, registers.getHL());
    }

    @Test
    public void shouldReadIndividualFlags() {
        assertAllFlags(false, false, false, false);

        registers.setF(0x80);
        assertAllFlags(true, false, false, false);

        registers.setF(0x40);
        assertAllFlags(false, true, false, false);

        registers.setF(0x20);
        assertAllFlags(false, false, true, false);

        registers.setF(0x10);
        assertAllFlags(false, false, false, true);
    }

    @Test
    public void shouldSetIndividualFlags() {
        registers.setZeroFlag(true);
        assertTrue(registers.getZeroFlag());

        registers.setSubtractFlag(true);
        assertTrue(registers.getSubtractFlag());

        registers.setHalfCarryFlag(true);
        assertTrue(registers.getHalfCarryFlag());

        registers.setCarryFlag(true);
        assertTrue(registers.getCarryFlag());
    }

    @Test
    public void shouldClearIndividualFlags() {
        registers.setF(0xF0);

        registers.setZeroFlag(false);
        assertFalse(registers.getZeroFlag());

        registers.setSubtractFlag(false);
        assertFalse(registers.getSubtractFlag());

        registers.setHalfCarryFlag(false);
        assertFalse(registers.getHalfCarryFlag());

        registers.setCarryFlag(false);
        assertFalse(registers.getCarryFlag());
    }

    @Test
    public void shouldKeepFlagsIndependent() {
        registers.setZeroFlag(true);
        assertAllFlags(true, false, false, false);

        registers.setSubtractFlag(true);
        assertAllFlags(true, true, false, false);

        registers.setHalfCarryFlag(true);
        assertAllFlags(true, true, true, false);

        registers.setCarryFlag(true);
        assertAllFlags(true, true, true, true);

        registers.setZeroFlag(false);
        assertAllFlags(false, true, true, true);

        registers.setSubtractFlag(false);
        assertAllFlags(false, false, true, true);

        registers.setHalfCarryFlag(false);
        assertAllFlags(false, false, false, true);

        registers.setCarryFlag(false);
        assertAllFlags(false, false, false, false);
    }

    @Test
    public void shouldReflectFlagChangesInF() {
        registers.setZeroFlag(true);
        assertEquals(0x80, registers.getF());

        registers.setSubtractFlag(true);
        assertEquals(0xC0, registers.getF());

        registers.setHalfCarryFlag(true);
        assertEquals(0xE0, registers.getF());

        registers.setCarryFlag(true);
        assertEquals(0xF0, registers.getF());

        registers.setSubtractFlag(false);
        assertEquals(0xB0, registers.getF());
    }

    @Test
    public void shouldReflectFlagChangesInAF() {
        registers.setA(0x12);

        registers.setZeroFlag(true);
        assertEquals(0x1280, registers.getAF());

        registers.setCarryFlag(true);
        assertEquals(0x1290, registers.getAF());

        registers.setZeroFlag(false);
        assertEquals(0x1210, registers.getAF());
    }

    @Test
    public void shouldReflectDirectWritesToF() {
        registers.setF(0xA0); // Z=1, N=0, H=1, C=0
        assertAllFlags(true, false, true, false);

        registers.setF(0x50); // Z=0, N=1, H=0, C=1
        assertAllFlags(false, true, false, true);

        registers.setF(0x00);
        assertAllFlags(false, false, false, false);
    }

    @Test
    public void shouldReflectDirectWritesToAF() {
        registers.setAF(0x12A0); // Z=1, N=0, H=1, C=0
        assertAllFlags(true, false, true, false);

        registers.setAF(0x3450); // Z=0, N=1, H=0, C=1
        assertAllFlags(false, true, false, true);

        registers.setAF(0x5600);
        assertAllFlags(false, false, false, false);
    }

    @Test
    public void shouldKeepLowerFourBitsOfFCleared() {
        registers.setF(0xFF);
        assertEquals(0xF0, registers.getF());

        registers.setZeroFlag(false);
        assertEquals(0x70, registers.getF());

        registers.setZeroFlag(true);
        assertEquals(0xF0, registers.getF());

        registers.setAF(0x123F);
        assertEquals(0x30, registers.getF());
    }

    @Test
    public void shouldStoreProgramCounterValue()  {
        registers.setF(0xFF);
        assertEquals(0xFF, registers.getF());
    }

    private void assertAllFlags(boolean zero, boolean subtract, boolean halfCarry, boolean carry) {
        assertEquals(zero, registers.getZeroFlag());
        assertEquals(subtract, registers.getSubtractFlag());
        assertEquals(halfCarry, registers.getHalfCarryFlag());
        assertEquals(carry, registers.getCarryFlag());
    }


}