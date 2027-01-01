package com.daqem.knot.test.registry;

import com.daqem.knot.Knot;
import com.daqem.knot.registry.Registry;
import com.daqem.knot.registry.RegistryEntry;
import com.daqem.knot.registry.creativetab.KnotItemProperties;
import com.daqem.knot.test.Test;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface TestItems {
    Registry<Item> ITEMS = Knot.REGISTRAR.createRegistry(BuiltInRegistries.ITEM, Test.MOD_ID);

    RegistryEntry<Item> TEST_ITEM = ITEMS.register("test_item",
            key -> new Item(KnotItemProperties.setTab(new Item.Properties().setId(key), TestCreativeTabs.TEST_TAB.getKey()))
    );

    RegistryEntry<Item> TEST_BLOCK_ITEM = ITEMS.register("test_block",
            key -> new BlockItem(TestBlocks.TEST_BLOCK.get(), new Item.Properties().setId(key))
    );

    // A food item that gives your custom effect when eaten
    RegistryEntry<Item> TEST_FOOD = ITEMS.register("test_food", key ->
            new Item(new Item.Properties()
                    .setId(key)
                    .food(
                            new FoodProperties.Builder().nutrition(4).saturationModifier(0.3f).build(),
                            Consumables.defaultFood()
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(
                                            List.of(new MobEffectInstance(
                                                    // 1.21.2+ requires Holders for effects
                                                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(TestMobEffects.TEST_EFFECT.get()),
                                                    200, // Duration in ticks (10 seconds)
                                                    0    // Amplifier (Level 1)
                                            ))
                                    )).build()
                    )
            )
    );

    // A custom item that plays your sound when right-clicked
    RegistryEntry<Item> TEST_HORN = ITEMS.register("test_horn", key ->
            new Item(new Item.Properties().setId(key)) {
                @Override
                public @NotNull InteractionResult use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
                    if (!level.isClientSide()) {
                        // Play the custom sound
                        level.playSound(
                                null,
                                player.blockPosition(),
                                TestSoundEvents.TEST_SOUND.get(),
                                SoundSource.PLAYERS,
                                1.0f, // Volume
                                1.0f  // Pitch
                        );
                    }
                    return InteractionResult.SUCCESS;
                }
            }
    );

    // Places a row of three dirt blocks through BlockItem.place in one use, as builder's wands do. Knot must fire
    // BlockEvent.PLACE_BLOCK once per block on both loaders.
    RegistryEntry<Item> TEST_ROW_PLACER = ITEMS.register("test_row_placer", key ->
            new Item(new Item.Properties().setId(key)) {
                @Override
                public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
                    Player player = context.getPlayer();
                    if (player == null || !(Items.DIRT instanceof BlockItem dirt)) {
                        return InteractionResult.PASS;
                    }
                    boolean placed = false;
                    for (int i = 0; i < 3; i++) {
                        BlockPos target = context.getClickedPos().relative(Direction.EAST, i);
                        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target), context.getClickedFace(), target, false);
                        BlockPlaceContext placeContext = new BlockPlaceContext(player, context.getHand(), new ItemStack(Items.DIRT), hit);
                        placed |= dirt.place(placeContext).consumesAction();
                    }
                    return placed ? InteractionResult.SUCCESS : InteractionResult.PASS;
                }
            }
    );

    static void register() {
        ITEMS.register();
        Knot.FUEL_REGISTRY.register(400, () -> TEST_ITEM.get());
    }
}