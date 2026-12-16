package com.daqem.knot.api.codec;

/**
 * An encoder in member order, so instance methods like {@code MyPacket::write} can be used as a method reference.
 */
@FunctionalInterface
public interface StreamMemberEncoder<O, T> {
    void encode(T value, O buffer);
}
