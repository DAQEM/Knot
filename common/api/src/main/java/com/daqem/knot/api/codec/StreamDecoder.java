package com.daqem.knot.api.codec;

@FunctionalInterface
public interface StreamDecoder<I, T> {
    T decode(I buffer);
}
