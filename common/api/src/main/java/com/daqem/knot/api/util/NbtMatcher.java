package com.daqem.knot.api.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * Compares NBT that comes from a JSON file with the NBT of an item, block entity or entity.
 */
public final class NbtMatcher {

    /**
     * Reads any JSON value as a tag. Strings stay strings, they aren't parsed as SNBT.
     */
    public static final Codec<Tag> TAG_CODEC = Codec.PASSTHROUGH.xmap(
            dynamic -> dynamic.convert(NbtOps.INSTANCE).getValue(),
            tag -> new Dynamic<>(NbtOps.INSTANCE, tag)
    );

    private NbtMatcher() {
    }

    /**
     * Checks if everything in {@code expected} is also in {@code actual}, which can contain more than that.
     * <p>
     * Unlike {@link net.minecraft.nbt.NbtUtils#compareNbt}, the type of a number doesn't matter. JSON has no number
     * types, so {@code 1} has to match {@code 1b}, {@code 1s} and {@code 1}.
     */
    public static boolean matches(Tag expected, @Nullable Tag actual) {
        if (actual == null) {
            return false;
        }
        if (expected instanceof CompoundTag expectedCompound) {
            return actual instanceof CompoundTag actualCompound && expectedCompound.getAllKeys().stream()
                    .allMatch(key -> matches(expectedCompound.get(key), actualCompound.get(key)));
        }
        // Includes the byte, int and long arrays, as a list of small numbers in JSON is read as a byte array
        if (expected instanceof CollectionTag<?> expectedList) {
            if (!(actual instanceof CollectionTag<?> actualList)) {
                return false;
            }
            if (expectedList.isEmpty()) {
                return actualList.isEmpty();
            }
            return expectedList.stream().map(NbtMatcher::unwrap)
                    .allMatch(element -> actualList.stream().anyMatch(other -> matches(element, unwrap(other))));
        }
        if (expected instanceof NumericTag expectedNumber && actual instanceof NumericTag actualNumber) {
            return expectedNumber.getAsLong() == actualNumber.getAsLong() && (expectedNumber.getAsDouble() == actualNumber.getAsDouble()
                    || actual instanceof FloatTag && expectedNumber.getAsFloat() == actualNumber.getAsFloat());
        }
        return expected.equals(actual);
    }

    /**
     * {@link NbtOps} puts the elements of a list with different types in compounds with an empty key.
     */
    private static Tag unwrap(Tag tag) {
        Tag wrapped = tag instanceof CompoundTag compound && compound.size() == 1 ? compound.get("") : null;
        return wrapped == null ? tag : wrapped;
    }
}
