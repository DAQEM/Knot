package com.daqem.knot.api.client.render.item.condition;

import com.daqem.knot.api.client.render.item.ItemOverrideCondition;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jetbrains.annotations.Nullable;

public record EnchantmentCondition(
        ResourceKey<Enchantment> enchantment,
        int minLevel,
        int maxLevel
) implements ItemOverrideCondition {

    public static final ResourceLocation ID = new ResourceLocation("knot", "enchantment");

    public static final MapCodec<EnchantmentCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(EnchantmentCondition::enchantment),
            Codec.INT.optionalFieldOf("min_level", 1).forGetter(EnchantmentCondition::minLevel),
            Codec.INT.optionalFieldOf("max_level", Integer.MAX_VALUE).forGetter(EnchantmentCondition::maxLevel)
    ).apply(instance, EnchantmentCondition::new));

    @Override
    public ResourceLocation getTypeId() {
        return ID;
    }

    @Override
    public boolean test(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed, ItemDisplayContext displayContext) {
        ListTag enchantments = stack.getEnchantmentTags();
        for (int i = 0; i < enchantments.size(); i++) {
            CompoundTag entry = enchantments.getCompound(i);
            if (enchantment.location().equals(EnchantmentHelper.getEnchantmentId(entry))) {
                int lvl = EnchantmentHelper.getEnchantmentLevel(entry);
                return lvl >= minLevel && lvl <= maxLevel;
            }
        }
        return false;
    }
}
