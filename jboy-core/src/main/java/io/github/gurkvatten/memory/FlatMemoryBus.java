package io.github.gurkvatten.memory;

public class FlatMemoryBus implements MemoryBus {
    private final byte[] memory = new byte[0x10000];

    @Override
    public int read(int address) {
        return memory[address & 0xFFFF] & 0xFF;
    }

    @Override
    public void write(int address, int value) {
        memory[address & 0xFFFF] = (byte) (value & 0xFF);
    }
}