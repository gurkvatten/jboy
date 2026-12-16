package io.github.gurkvatten.cpu;

public class ALU {

    private Registers registers;

    public ALU(Registers registers) {
        this.registers = registers;
    }

    public int add(int a, int b) {
        int result = (a & 0xFF) + (b & 0xFF);
        updateFlagsAfterAddition(a, b, result);
        return result;
    }



    // Helper methods to update flags
    private void updateFlagsAfterAddition(int a, int b, int result) {
        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        boolean halfCarry = ((a & 0xF) + (b & 0xF)) > 0x0F;
        registers.setHalfCarryFlag(halfCarry);
        boolean carry = (a & 0xFF) + (b & 0xFF) > 255;
        registers.setCarryFlag(carry);
    }

    private void updateFlagsAfterSubtraction(int a, int b, int result) {
        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(true);
        boolean halfCarry = ((a & 0xF) - (b & 0xF)) < 0;
        registers.setHalfCarryFlag(halfCarry);
        boolean borrow = (a & 0xFF) < (b & 0xFF);
        registers.setCarryFlag(borrow);
    }

    private void updateFlagsAfterIncrement(int val, int result) {
        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        boolean halfCarry = ((val & 0xF) + 1) > 0x0F;
        registers.setHalfCarryFlag(halfCarry);
    }

    private void updateFlagsAfterDecrement(int val, int result) {
        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(true);
        boolean halfCarry = ((val & 0xF) - 1) < 0;
        registers.setHalfCarryFlag(halfCarry);
    }

    private void updateFlagsAfterAnd(int result) {
        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        registers.setHalfCarryFlag(true); // AND typically sets Half Carry
        registers.setCarryFlag(false);
    }

    private void updateFlagsAfterOr(int result) {
        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        boolean halfCarry = false; // OR does not set Half Carry
        registers.setHalfCarryFlag(halfCarry);
        boolean carry = false; // OR does not set Carry
        registers.setCarryFlag(carry);
    }

    private void updateFlagsAfterXor(int result) {
        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        boolean halfCarry = false; // XOR does not set Half Carry
        registers.setHalfCarryFlag(halfCarry);
        boolean carry = false; // XOR does not set Carry
        registers.setCarryFlag(carry);
    }
}
