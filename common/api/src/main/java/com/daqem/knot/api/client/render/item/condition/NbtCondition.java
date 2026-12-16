package com.daqem.knot.api.client.render.item.condition;

import com.daqem.knot.api.client.render.item.ItemOverrideCondition;
import com.daqem.knot.api.util.NbtMatcher;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Matches the NBT of an item. This takes the place of the {@code knot:component} condition of versions with data components.
 *
 * @param path  Where to look in the tag, in the format of the data command. The whole tag is used without one.
 * @param value What has to be there, see {@link NbtMatcher}. Any value is fine without one.
 */
public record NbtCondition(Optional<Path> path, Optional<Tag> value) implements ItemOverrideCondition {

    public static final ResourceLocation ID = new ResourceLocation("knot", "nbt");

    public static final MapCodec<NbtCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Path.CODEC.optionalFieldOf("path").forGetter(NbtCondition::path),
            NbtMatcher.TAG_CODEC.optionalFieldOf("value").forGetter(NbtCondition::value)
    ).apply(instance, NbtCondition::new));

    @Override
    public ResourceLocation getTypeId() {
        return ID;
    }

    @Override
    public boolean test(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed, ItemDisplayContext displayContext) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return false;
        }

        List<Tag> found = path.isPresent() ? path.get().find(tag) : List.of(tag);
        return value.isPresent() ? found.stream().anyMatch(other -> NbtMatcher.matches(value.get(), other)) : !found.isEmpty();
    }

    /**
     * A parsed path that remembers how it was written.
     */
    public record Path(String text, NbtPathArgument.NbtPath parsed) {

        public static final Codec<Path> CODEC = Codec.STRING.comapFlatMap(Path::parse, Path::text);

        public static DataResult<Path> parse(String text) {
            try {
                return DataResult.success(new Path(text, NbtPathArgument.nbtPath().parse(new StringReader(text))));
            } catch (CommandSyntaxException e) {
                return DataResult.error(() -> "Invalid NBT path '" + text + "': " + e.getMessage());
            }
        }

        private List<Tag> find(Tag tag) {
            try {
                return parsed.get(tag);
            } catch (CommandSyntaxException e) {
                return List.of();
            }
        }
    }
}
