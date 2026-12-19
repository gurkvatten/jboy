package io.github.gurkvatten.memory;

public interface MemoryBus {
    int read(int address);
    void write(int address, int value);
}
