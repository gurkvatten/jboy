package io.github.gurkvatten.cpu;

public class Alu {
    private final Registers registers;

    public Alu(Registers registers) {
        this.registers = registers;
    }

    public void add(int value) {
        int a = registers.getA();
        int v = value & 0xFF;
        int result = a + v;

        registers.setA(result);
        registers.setZeroFlag((result & 0xFF) == 0);
        registers.setSubtractFlag(false);
        registers.setHalfCarryFlag(((a & 0x0F) + (v & 0x0F)) > 0x0F);
        registers.setCarryFlag(result > 0xFF);
    }

    public void sub(int value) {
        int result = subtractAndUpdateFlags(value);
        registers.setA(result);
    }

    public void cp(int value) {
        subtractAndUpdateFlags(value);
    }

    public int inc(int value) {
        int v = value & 0xFF;
        int result = (v + 1) & 0xFF;

        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        registers.setHalfCarryFlag((v & 0x0F) == 0x0F);
        // Carry-flaggan lämnas orörd

        return result;
    }

    public int dec(int value) {
        int v = value & 0xFF;
        int result = (v - 1) & 0xFF;

        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(true);
        registers.setHalfCarryFlag((v & 0x0F) == 0x00);
        // Carry-flaggan lämnas orörd

        return result;
    }

    public void and(int value) {
        int result = registers.getA() & (value & 0xFF);
        registers.setA(result);

        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        registers.setHalfCarryFlag(true);
        registers.setCarryFlag(false);
    }

    public void or(int value) {
        int result = registers.getA() | (value & 0xFF);
        registers.setA(result);

        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        registers.setHalfCarryFlag(false);
        registers.setCarryFlag(false);
    }

    public void xor(int value) {
        int result = registers.getA() ^ (value & 0xFF);
        registers.setA(result);

        registers.setZeroFlag(result == 0);
        registers.setSubtractFlag(false);
        registers.setHalfCarryFlag(false);
        registers.setCarryFlag(false);
    }

    private int subtractAndUpdateFlags(int value) {
        int a = registers.getA();
        int v = value & 0xFF;
        int result = a - v;

        registers.setZeroFlag((result & 0xFF) == 0);
        registers.setSubtractFlag(true);
        registers.setHalfCarryFlag((a & 0x0F) < (v & 0x0F));
        registers.setCarryFlag(a < v);

        return result & 0xFF;
    }
}