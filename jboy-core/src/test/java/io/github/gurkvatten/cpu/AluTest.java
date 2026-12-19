package io.github.gurkvatten.cpu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AluTest {
    private Registers registers;
    private Alu alu;

    @BeforeEach
    void setUp() {
        registers = new Registers();
        alu = new Alu(registers);
    }

    private void assertFlags(boolean zero, boolean subtract, boolean halfCarry, boolean carry) {
        assertAll("CPU flags",
                () -> assertEquals(zero, registers.getZeroFlag(), "Zero flag (Z)"),
                () -> assertEquals(subtract, registers.getSubtractFlag(), "Subtract flag (N)"),
                () -> assertEquals(halfCarry, registers.getHalfCarryFlag(), "Half-Carry flag (H)"),
                () -> assertEquals(carry, registers.getCarryFlag(), "Carry flag (C)")
        );
    }

    @Nested
    class AddTests {
        @Test
        void normalAdditionClearsAllFlags() {
            registers.setA(0x10);
            registers.setF(0xF0);

            alu.add(0x05);

            assertEquals(0x15, registers.getA());
            assertFlags(false, false, false, false);
        }

        @Test
        void halfCarryWithoutFullCarry() {
            registers.setA(0x0F);

            alu.add(0x01);

            assertEquals(0x10, registers.getA());
            assertFlags(false, false, true, false);
        }

        @Test
        void overflowWrapsToZeroAndSetsZeroHalfCarryAndCarry() {
            registers.setA(0xFF);

            alu.add(0x01);

            assertEquals(0x00, registers.getA());
            assertFlags(true, false, true, true);
        }
    }

    @Nested
    class SubAndCpTests {
        @Test
        void subEqualValuesSetsZeroAndSubtract() {
            registers.setA(0x42);

            alu.sub(0x42);

            assertEquals(0x00, registers.getA());
            assertFlags(true, true, false, false);
        }

        @Test
        void subHalfBorrowWithoutFullBorrow() {
            registers.setA(0x10);

            alu.sub(0x01);

            assertEquals(0x0F, registers.getA());
            assertFlags(false, true, true, false);
        }

        @Test
        void subUnderflowWrapsToFF() {
            registers.setA(0x00);

            alu.sub(0x01);

            assertEquals(0xFF, registers.getA());
            assertFlags(false, true, true, true);
        }

        @Test
        void cpUpdatesFlagsWithoutModifyingAccumulator() {
            registers.setA(0x10);

            alu.cp(0x20);

            assertEquals(0x10, registers.getA());
            assertFlags(false, true, false, true);
        }
    }

    @Nested
    class IncAndDecTests {
        @Test
        void incHalfCarryPreservesCarryFlagWhenSet() {
            registers.setCarryFlag(true);

            int result = alu.inc(0x0F);

            assertEquals(0x10, result);
            assertFlags(false, false, true, true);
        }

        @Test
        void incOverflowPreservesCarryFlagWhenClear() {
            registers.setCarryFlag(false);

            int result = alu.inc(0xFF);

            assertEquals(0x00, result);
            assertFlags(true, false, true, false);
        }

        @Test
        void decUnderflowPreservesCarryFlagWhenSet() {
            registers.setCarryFlag(true);

            int result = alu.dec(0x00);

            assertEquals(0xFF, result);
            assertFlags(false, true, true, true);
        }
    }

    @Nested
    class LogicalTests {
        @Test
        void andAlwaysSetsHalfCarryAndClearsSubtractAndCarry() {
            registers.setA(0x0F);
            registers.setF(0xF0);

            alu.and(0xF0);

            assertEquals(0x00, registers.getA());
            assertFlags(true, false, true, false);
        }

        @Test
        void orClearsSubtractHalfCarryAndCarry() {
            registers.setA(0x0F);
            registers.setF(0xF0);

            alu.or(0xF0);

            assertEquals(0xFF, registers.getA());
            assertFlags(false, false, false, false);
        }

        @Test
        void xorSelfProducesZero() {
            registers.setA(0xAB);
            registers.setF(0xF0);

            alu.xor(0xAB);

            assertEquals(0x00, registers.getA());
            assertFlags(true, false, false, false);
        }
    }
}