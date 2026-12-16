package com.daqem.knot.api.codec;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * Codecs for the Minecraft classes that have their own {@code STREAM_CODEC} field in newer versions.
 */
public final class KnotStreamCodecs {

    public static final StreamCodec<FriendlyByteBuf, ResourceLocation> RESOURCE_LOCATION = StreamCodec.of(FriendlyByteBuf::writeResourceLocation, FriendlyByteBuf::readResourceLocation);
    public static final StreamCodec<FriendlyByteBuf, UUID> UUID = StreamCodec.of(FriendlyByteBuf::writeUUID, FriendlyByteBuf::readUUID);
    public static final StreamCodec<FriendlyByteBuf, BlockPos> BLOCK_POS = StreamCodec.of(FriendlyByteBuf::writeBlockPos, FriendlyByteBuf::readBlockPos);
    public static final StreamCodec<FriendlyByteBuf, Component> COMPONENT = StreamCodec.of(FriendlyByteBuf::writeComponent, FriendlyByteBuf::readComponent);
    /**
     * Unlike in newer versions, empty stacks are allowed.
     */
    public static final StreamCodec<FriendlyByteBuf, ItemStack> ITEM_STACK = StreamCodec.of(FriendlyByteBuf::writeItem, FriendlyByteBuf::readItem);
    public static final StreamCodec<FriendlyByteBuf, Ingredient> INGREDIENT = StreamCodec.of((buffer, value) -> value.toNetwork(buffer), Ingredient::fromNetwork);

    public static final StreamCodec<ByteBuf, Item> ITEM = ByteBufCodecs.registry(Registries.ITEM);
    public static final StreamCodec<ByteBuf, Block> BLOCK = ByteBufCodecs.registry(Registries.BLOCK);
    public static final StreamCodec<ByteBuf, MobEffect> MOB_EFFECT = ByteBufCodecs.registry(Registries.MOB_EFFECT);
    public static final StreamCodec<ByteBuf, Enchantment> ENCHANTMENT = ByteBufCodecs.registry(Registries.ENCHANTMENT);
    public static final StreamCodec<ByteBuf, BlockState> BLOCK_STATE = ByteBufCodecs.idMapper(Block::stateById, Block::getId);
    /**
     * Also works for sound events that aren't registered, like the ones from a datapack.
     */
    public static final StreamCodec<FriendlyByteBuf, SoundEvent> SOUND_EVENT = StreamCodec.of((buffer, value) -> value.writeToNetwork(buffer), SoundEvent::readFromNetwork);
    public static final StreamCodec<FriendlyByteBuf, MobEffectInstance> MOB_EFFECT_INSTANCE = StreamCodec.of((buffer, value) -> {
        MOB_EFFECT.encode(buffer, value.getEffect());
        // The effect is already in the tag as a raw id, which isn't guaranteed to match between a server and its clients
        buffer.writeNbt(value.save(new CompoundTag()));
    }, buffer -> {
        MobEffect effect = MOB_EFFECT.decode(buffer);
        CompoundTag tag = buffer.readNbt();
        if (tag == null) {
            throw new DecoderException("Expected effect data for " + effect.getDescriptionId());
        }
        tag.putInt("Id", MobEffect.getId(effect));
        return MobEffectInstance.load(tag);
    });

    private KnotStreamCodecs() {
    }

    public static <B extends FriendlyByteBuf, V extends Enum<V>> StreamCodec<B, V> enumCodec(Class<V> enumClass) {
        return StreamCodec.of(FriendlyByteBuf::writeEnum, buffer -> buffer.readEnum(enumClass));
    }

    public static <T> StreamCodec<FriendlyByteBuf, ResourceKey<T>> resourceKey(ResourceKey<? extends Registry<T>> registryKey) {
        return RESOURCE_LOCATION.map(id -> ResourceKey.create(registryKey, id), ResourceKey::location);
    }
}
