package io.github.gurkvatten.cpu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}