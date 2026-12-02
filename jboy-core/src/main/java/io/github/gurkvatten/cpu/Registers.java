package io.github.gurkvatten.cpu;

public class Registers {
    private int a, b, c, d, e, f, h, l;

    public int getA() { return a; }
    public void setA(int val) { this.a = val & 0xFF; }
    public int getB() { return b; }
    public void setB(int val) { this.b = val & 0xFF; }
    public int getC() { return c; }
    public void setC(int val) { this.c = val & 0xFF; }
    public int getD() { return d; }
    public void setD(int val) { this.d = val & 0xFF; }
    public int getE() { return e; }
    public void setE(int val) { this.e = val & 0xFF; }
    public int getF() { return f; }
    public void setF(int val) { this.f = val & 0xF0; }
    public int getH() { return h; }
    public void setH(int val) { this.h = val & 0xFF; }
    public int getL() { return l; }
    public void setL(int val) { this.l = val & 0xFF; }
}
