package com.daqem.knot.api.codec;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

/**
 * The building blocks for a {@link StreamCodec}, mirroring the class with the same name in Minecraft 1.20.5 and newer.
 */
public interface ByteBufCodecs {

    int MAX_INITIAL_COLLECTION_SIZE = 65536;

    StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
    StreamCodec<ByteBuf, Byte> BYTE = StreamCodec.of((buffer, value) -> buffer.writeByte(value), ByteBuf::readByte);
    StreamCodec<ByteBuf, Short> SHORT = StreamCodec.of((buffer, value) -> buffer.writeShort(value), ByteBuf::readShort);
    StreamCodec<ByteBuf, Integer> UNSIGNED_SHORT = StreamCodec.of(ByteBuf::writeShort, ByteBuf::readUnsignedShort);
    StreamCodec<ByteBuf, Integer> INT = StreamCodec.of(ByteBuf::writeInt, ByteBuf::readInt);
    StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of((buffer, value) -> friendly(buffer).writeVarInt(value), buffer -> friendly(buffer).readVarInt());
    StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of((buffer, value) -> friendly(buffer).writeVarLong(value), buffer -> friendly(buffer).readVarLong());
    StreamCodec<ByteBuf, Long> LONG = StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong);
    StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
    StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
    StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = StreamCodec.of((buffer, value) -> friendly(buffer).writeByteArray(value), buffer -> friendly(buffer).readByteArray());
    StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(FriendlyByteBuf.MAX_STRING_LENGTH);
    StreamCodec<ByteBuf, Vector3f> VECTOR3F = StreamCodec.of((buffer, value) -> friendly(buffer).writeVector3f(value), buffer -> friendly(buffer).readVector3f());
    StreamCodec<ByteBuf, Quaternionf> QUATERNIONF = StreamCodec.of((buffer, value) -> friendly(buffer).writeQuaternion(value), buffer -> friendly(buffer).readQuaternion());

    /**
     * Any tag. 1.20.1 can only write compounds to a buffer, so other tags are wrapped in one.
     */
    StreamCodec<ByteBuf, Tag> TAG = StreamCodec.of((buffer, value) -> {
        CompoundTag wrapper = new CompoundTag();
        wrapper.put("", value);
        friendly(buffer).writeNbt(wrapper);
    }, buffer -> {
        CompoundTag wrapper = friendly(buffer).readNbt();
        Tag tag = wrapper == null ? null : wrapper.get("");
        if (tag == null) {
            throw new DecoderException("Expected a non-null tag");
        }
        return tag;
    });

    StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = StreamCodec.of((buffer, value) -> friendly(buffer).writeNbt(value), buffer -> {
        CompoundTag tag = friendly(buffer).readNbt();
        if (tag == null) {
            throw new DecoderException("Expected a non-null compound tag");
        }
        return tag;
    });

    StreamCodec<ByteBuf, Optional<CompoundTag>> OPTIONAL_COMPOUND_TAG = StreamCodec.of(
            (buffer, value) -> friendly(buffer).writeNbt(value.orElse(null)),
            buffer -> Optional.ofNullable(friendly(buffer).readNbt())
    );

    private static FriendlyByteBuf friendly(ByteBuf buffer) {
        return buffer instanceof FriendlyByteBuf friendlyByteBuf ? friendlyByteBuf : new FriendlyByteBuf(buffer);
    }

    static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
        return StreamCodec.of((buffer, value) -> friendly(buffer).writeUtf(value, maxLength), buffer -> friendly(buffer).readUtf(maxLength));
    }

    static StreamCodec<ByteBuf, byte[]> byteArray(int maxSize) {
        return StreamCodec.of((buffer, value) -> {
            if (value.length > maxSize) {
                throw new EncoderException("ByteArray with size " + value.length + " is bigger than allowed " + maxSize);
            }
            friendly(buffer).writeByteArray(value);
        }, buffer -> friendly(buffer).readByteArray(maxSize));
    }

    /**
     * Sends a value as NBT through its data codec.
     */
    static <T> StreamCodec<ByteBuf, T> fromCodec(Codec<T> codec) {
        return TAG.map(
                tag -> codec.parse(NbtOps.INSTANCE, tag).getOrThrow(false, error -> {
                    throw new DecoderException("Failed to decode: " + error + " " + tag);
                }),
                value -> codec.encodeStart(NbtOps.INSTANCE, value).getOrThrow(false, error -> {
                    throw new EncoderException("Failed to encode: " + error + " " + value);
                })
        );
    }

    static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(StreamCodec<? super B, V> codec) {
        return StreamCodec.of((buffer, value) -> {
            buffer.writeBoolean(value.isPresent());
            value.ifPresent(present -> codec.encode(buffer, present));
        }, buffer -> buffer.readBoolean() ? Optional.of(codec.decode(buffer)) : Optional.empty());
    }

    static int readCount(ByteBuf buffer, int maxSize) {
        int count = friendly(buffer).readVarInt();
        if (count < 0 || count > maxSize) {
            throw new DecoderException(count + " elements exceeded max size of: " + maxSize);
        }
        return count;
    }

    static void writeCount(ByteBuf buffer, int count, int maxSize) {
        if (count > maxSize) {
            throw new EncoderException(count + " elements exceeded max size of: " + maxSize);
        }
        friendly(buffer).writeVarInt(count);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory, StreamCodec<? super B, V> codec) {
        return collection(factory, codec, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory, StreamCodec<? super B, V> codec, int maxSize) {
        return StreamCodec.of((buffer, value) -> {
            writeCount(buffer, value.size(), maxSize);
            for (V element : value) {
                codec.encode(buffer, element);
            }
        }, buffer -> {
            int count = readCount(buffer, maxSize);
            C collection = factory.apply(Math.min(count, MAX_INITIAL_COLLECTION_SIZE));
            for (int i = 0; i < count; i++) {
                collection.add(codec.decode(buffer));
            }
            return collection;
        });
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(IntFunction<C> factory) {
        return codec -> collection(factory, codec);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return list(Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int maxSize) {
        return codec -> collection(ArrayList::new, codec, maxSize);
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory, StreamCodec<? super B, K> keyCodec, StreamCodec<? super B, V> valueCodec) {
        return map(factory, keyCodec, valueCodec, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory, StreamCodec<? super B, K> keyCodec, StreamCodec<? super B, V> valueCodec, int maxSize) {
        return StreamCodec.of((buffer, value) -> {
            writeCount(buffer, value.size(), maxSize);
            value.forEach((key, element) -> {
                keyCodec.encode(buffer, key);
                valueCodec.encode(buffer, element);
            });
        }, buffer -> {
            int count = readCount(buffer, maxSize);
            M map = factory.apply(Math.min(count, MAX_INITIAL_COLLECTION_SIZE));
            for (int i = 0; i < count; i++) {
                map.put(keyCodec.decode(buffer), valueCodec.decode(buffer));
            }
            return map;
        });
    }

    static <T> StreamCodec<ByteBuf, T> idMapper(IntFunction<T> idLookup, ToIntFunction<T> idGetter) {
        return StreamCodec.of((buffer, value) -> VAR_INT.encode(buffer, idGetter.applyAsInt(value)), buffer -> idLookup.apply(VAR_INT.decode(buffer)));
    }

    /**
     * A value from a built-in registry. Biomes and other datapack registries aren't available here, send their
     * {@link KnotStreamCodecs#resourceKey resource key} instead.
     */
    static <T> StreamCodec<ByteBuf, T> registry(ResourceKey<? extends Registry<T>> registryKey) {
        return StreamCodec.of((buffer, value) -> {
            ResourceLocation id = lookupRegistry(registryKey).getKey(value);
            if (id == null) {
                throw new EncoderException("Can't find id for '" + value + "' in registry " + registryKey.location());
            }
            friendly(buffer).writeResourceLocation(id);
        }, buffer -> {
            ResourceLocation id = friendly(buffer).readResourceLocation();
            return lookupRegistry(registryKey).getOptional(id)
                    .orElseThrow(() -> new DecoderException("Unknown id '" + id + "' in registry " + registryKey.location()));
        });
    }

    // Only called when the codec is used, as mods can create one before their own registries exist
    @SuppressWarnings("unchecked")
    private static <T> Registry<T> lookupRegistry(ResourceKey<? extends Registry<T>> registryKey) {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(registryKey.location());
        if (registry == null) {
            throw new IllegalStateException("Not a built-in registry: " + registryKey.location());
        }
        return registry;
    }
}
