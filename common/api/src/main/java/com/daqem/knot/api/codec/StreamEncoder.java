package com.daqem.knot.api.codec;

@FunctionalInterface
public interface StreamEncoder<O, T> {
    void encode(O buffer, T value);
}
