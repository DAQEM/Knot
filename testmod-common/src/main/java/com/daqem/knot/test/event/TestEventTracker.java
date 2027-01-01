package com.daqem.knot.test.event;

import com.daqem.knot.Knot;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.test.registry.TestItems;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class TestEventTracker {

    private static final Map<String, AtomicInteger> COUNTS = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> FLAGS = new ConcurrentHashMap<>();
    private static final Map<String, String> META = new ConcurrentHashMap<>();

    private TestEventTracker() {
    }

    public static void inc(String key) {
        COUNTS.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
    }

    public static int get(String key) {
        AtomicInteger val = COUNTS.get(key);
        return val != null ? val.get() : 0;
    }

    public static void setFlag(String key, boolean value) {
        FLAGS.put(key, value);
    }

    public static boolean flag(String key) {
        return Boolean.TRUE.equals(FLAGS.get(key));
    }

    public static void setMeta(String key, String value) {
        META.put(key, value);
    }

    public static String getMeta(String key) {
        return META.getOrDefault(key, "");
    }

    public static void resetTransient() {
        FLAGS.clear();
        META.clear();
        for (String key : COUNTS.keySet()) {
            // Preserve one-time startup lifecycle counters across per-case resets
            if (key.startsWith("lifecycle_") || key.equals("server_level_load") || key.equals("chunk_load") || key.equals("loot_modify_pig")) {
                continue;
            }
            COUNTS.get(key).set(0);
        }
    }

    public static void register() {
        // Lifecycle & Chunks & Ticks
        Knot.Events.Server.LIFECYCLE_BEFORE_START.register(s -> inc("lifecycle_before_start"));
        Knot.Events.Server.LIFECYCLE_STARTING.register(s -> inc("lifecycle_starting"));
        Knot.Events.Server.LIFECYCLE_STARTED.register(s -> inc("lifecycle_started"));
        Knot.Events.Server.LIFECYCLE_STOPPING.register(s -> inc("lifecycle_stopping"));
        Knot.Events.Server.LIFECYCLE_STOPPED.register(s -> inc("lifecycle_stopped"));
        Knot.Events.Server.LevelLifecycle.SERVER_LEVEL_LOAD.register(l -> inc("server_level_load"));
        Knot.Events.Server.LevelLifecycle.SERVER_LEVEL_SAVE.register(l -> inc("server_level_save"));
        Knot.Events.Server.CHUNK_LOAD.register((level, chunk, isNew) -> inc("chunk_load"));
        Knot.Events.Server.CHUNK_SAVE_DATA.register((chunk, level, data) -> inc("chunk_save_data"));
        Knot.Events.Server.CHUNK_LOAD_DATA.register((chunk, level, data) -> inc("chunk_load_data"));

        Knot.Events.Server.Tick.DEDICATED_SERVER_PRE.register(s -> inc("dedicated_server_tick_pre"));
        Knot.Events.Server.Tick.DEDICATED_SERVER_POST.register(s -> inc("dedicated_server_tick_post"));
        Knot.Events.Server.Tick.SERVER_LEVEL_PRE.register(l -> inc("server_level_tick_pre"));
        Knot.Events.Server.Tick.SERVER_LEVEL_POST.register(l -> inc("server_level_tick_post"));
        Knot.Events.Server.Tick.SERVER_PLAYER_PRE.register(p -> inc("server_player_tick_pre"));
        Knot.Events.Server.Tick.SERVER_PLAYER_POST.register(p -> inc("server_player_tick_post"));

        Knot.Events.Tick.SERVER_PRE.register(s -> inc("tick_server_pre"));
        Knot.Events.Tick.SERVER_POST.register(s -> inc("tick_server_post"));
        Knot.Events.Tick.LEVEL_PRE.register(l -> inc("tick_level_pre"));
        Knot.Events.Tick.LEVEL_POST.register(l -> inc("tick_level_post"));
        Knot.Events.Tick.PLAYER_PRE.register(p -> inc("tick_player_pre"));
        Knot.Events.Tick.PLAYER_POST.register(p -> inc("tick_player_post"));

        // Block events
        Knot.Events.Block.BREAK_BLOCK.register((level, pos, state, player) -> {
            inc("break_block");
            return flag("cancel_break_block") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Block.PLACE_BLOCK.register((level, pos, state, placer) -> {
            inc("place_block");
            return flag("cancel_place_block") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Block.PLACE_BLOCK_POST.register((level, pos, state, placer) -> inc("place_block_post"));
        Knot.Events.Block.RIGHT_CLICK_BLOCK.register((stack, level, player, hand, state, pos) -> {
            if (!level.isClientSide()) {
                inc("right_click_block");
            }
            return EventResult.PASS;
        });
        Knot.Events.Block.LEFT_CLICK_BLOCK.register((player, hand, pos, face) -> {
            if (!player.level().isClientSide()) {
                inc("left_click_block");
            }
            return EventResult.PASS;
        });
        Knot.Events.Block.GET_DESTROY_SPEED.register((player, state, pos, stack, speed) -> {
            inc("get_destroy_speed");
            if (flag("boost_destroy_speed")) {
                speed.setValue(speed.floatValue() * 4.0F);
            }
            if (flag("cancel_destroy_speed")) {
                return EventResult.INTERRUPT_FALSE;
            }
            return EventResult.PASS;
        });
        Knot.Events.Block.TILL_SOIL.register((level, pos, resultingState, player, hoe) -> {
            if (!level.isClientSide()) {
                inc("till_soil");
            }
        });
        Knot.Events.Block.FARMLAND_TRAMPLE.register((level, pos, state, fallDistance, entity) -> {
            if (!level.isClientSide()) {
                inc("farmland_trample");
            }
            return flag("cancel_farmland_trample") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Block.FALLING_LAND.register((level, pos, fallState, landState, entity) -> {
            if (!level.isClientSide()) {
                inc("falling_land");
            }
        });

        // Player events
        Knot.Events.Player.STRIP_LOG.register((player, hand, stack, pos, state, level) -> {
            if (!level.isClientSide()) {
                inc("strip_log");
            }
            return flag("cancel_strip_log") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Player.ADD_EFFECT.register((player, effect, source) -> {
            inc("add_effect");
            return flag("cancel_add_effect") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Player.EAT.register((player, stack) -> {
            if (!player.level().isClientSide()) {
                inc("eat");
            }
            return EventResult.PASS;
        });
        Knot.Events.Player.JUMP.register(player -> {
            if (!player.level().isClientSide()) {
                inc("jump");
            }
        });
        Knot.Events.Player.LAND_ON_GROUND.register((player, fallDistance) -> {
            if (!player.level().isClientSide()) {
                inc("land_on_ground");
            }
            return EventResult.PASS;
        });
        Knot.Events.Player.BLOCK_WITH_SHIELD.register((player, source, amount) -> {
            if (!player.level().isClientSide()) {
                inc("block_with_shield");
                setMeta("shield_amount", String.valueOf(amount));
            }
        });
        Knot.Events.Player.ENTITY_HURT_PLAYER.register((player, source, damage) -> {
            inc("entity_hurt_player");
            return flag("cancel_player_hurt") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Player.PLAYER_HURT_PLAYER.register((attacker, defender, source, damage) -> {
            inc("player_hurt_player");
            return flag("cancel_player_hurt") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Player.CHANGE_DIMENSION.register((player, from, to) -> {
            inc("change_dimension");
            setMeta("dim_change", from.identifier() + "->" + to.identifier());
        });
        Knot.Events.Player.PLAYER_JOIN.register(player -> inc("player_join"));
        Knot.Events.Player.PLAYER_QUIT.register(player -> inc("player_quit"));
        Knot.Events.Server.DATA_SYNC.register((player, joined) -> {
            inc(joined ? "data_sync_join" : "data_sync_reload");
            // The player must already be able to receive payloads.
            if (player.connection == null) inc("data_sync_no_connection");
        });
        Knot.Events.Player.PLAYER_RESPAWN.register((player, conqueredEnd) -> inc("player_respawn"));
        Knot.Events.Player.PLAYER_CLONE.register((oldPlayer, newPlayer, wasDeath) -> {
            inc("player_clone");
            setMeta("clone_was_death", String.valueOf(wasDeath));
        });

        // Item events
        Knot.Events.Item.DROP_ITEM.register((player, itemEntity) -> {
            if (!player.level().isClientSide()) {
                inc("drop_item");
            }
            return flag("cancel_drop_item") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Item.PICKUP_ITEM.register((player, itemEntity) -> {
            if (!player.level().isClientSide()) {
                inc("pickup_item");
            }
        });
        Knot.Events.Item.USE_ITEM.register((level, player, hand, stack) -> {
            if (!level.isClientSide()) {
                inc("use_item");
            }
            return EventResult.PASS;
        });
        Knot.Events.Item.THROW_ITEM.register((player, projectile) -> inc("throw_item"));
        Knot.Events.Item.HURT_ITEM.register((player, stack, damage) -> {
            inc("hurt_item");
            if (flag("double_item_damage")) {
                damage.setValue(damage.intValue() * 2);
            }
            return flag("cancel_hurt_item") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Item.ITEM_BREAK.register((player, brokenItem) -> inc("item_break"));

        // Entity events
        Knot.Events.Entity.PLAYER_DEATH.register((player, source) -> {
            inc("player_death");
            if (flag("cancel_player_death")) {
                player.setHealth(1.0F);
                return EventResult.INTERRUPT_FALSE;
            }
            return EventResult.PASS;
        });
        Knot.Events.Entity.PLAYER_HURT_ENTITY.register((player, entity, source, damage) -> {
            inc("player_hurt_entity");
            return EventResult.PASS;
        });
        Knot.Events.Entity.PLAYER_KILL_ENTITY.register((player, entity, source) -> {
            inc("player_kill_entity");
            return EventResult.PASS;
        });
        Knot.Events.Entity.INTERACT_WITH_ENTITY.register((player, entity, hand) -> {
            if (!player.level().isClientSide()) {
                inc("interact_with_entity");
            }
            return EventResult.PASS;
        });
        Knot.Events.Entity.ADD.register((entity, level) -> {
            if (!level.isClientSide()) {
                inc("entity_add");
            }
            return EventResult.PASS;
        });

        // Movement events
        Knot.Events.Movement.START_WALK.register(p -> inc("start_walk"));
        Knot.Events.Movement.WALK.register((p, dist) -> inc("walk"));
        Knot.Events.Movement.STOP_WALK.register(p -> inc("stop_walk"));
        Knot.Events.Movement.START_CROUCH.register(p -> inc("start_crouch"));
        Knot.Events.Movement.CROUCH.register((p, dist) -> inc("crouch"));
        Knot.Events.Movement.STOP_CROUCH.register(p -> inc("stop_crouch"));
        Knot.Events.Movement.START_SPRINT.register(p -> inc("start_sprint"));
        Knot.Events.Movement.SPRINT.register((p, dist) -> inc("sprint"));
        Knot.Events.Movement.STOP_SPRINT.register(p -> inc("stop_sprint"));

        // Server explosion, chat, command perform, advancement, loot
        Knot.Events.Server.EXPLOSION_PRE.register((level, explosion) -> {
            inc("explosion_pre");
            return flag("cancel_explosion") ? EventResult.INTERRUPT_FALSE : EventResult.PASS;
        });
        Knot.Events.Server.EXPLOSION_DETONATE.register((level, explosion, affectedEntities) -> {
            inc("explosion_detonate");
            setMeta("explosion_entities", String.valueOf(affectedEntities.size()));
        });
        Knot.Events.Server.CHAT_DECORATE.register((player, message) -> {
            inc("chat_decorate");
        });
        Knot.Events.Server.CHAT_RECEIVED.register((player, message) -> {
            inc("chat_received");
            String text = message.getString();
            setMeta("last_chat", text);
            if (text.contains("[KNOT_CANCEL_CHAT]")) {
                return EventResult.INTERRUPT_FALSE;
            }
            return EventResult.PASS;
        });
        Knot.Events.Server.COMMAND_PERFORM.register((source, commandString, resultsRef, exceptionRef) -> {
            inc("command_perform");
            String input = commandString;
            if (input.contains("knot_test blocked_cmd")) {
                inc("command_blocked");
                return EventResult.INTERRUPT_FALSE;
            }
            return EventResult.PASS;
        });
        Knot.Events.Advancement.ADVANCEMENT.register((player, holder) -> {
            inc("advancement");
            setMeta("last_advancement", holder.id().toString());
        });
        Knot.Events.Loot.MODIFY_LOOT_TABLE.register((key, context, builtin) -> {
            if (key.identifier().equals(Identifier.withDefaultNamespace("entities/pig"))) {
                inc("loot_modify_pig");
                context.addPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(TestItems.TEST_ITEM.get())));
            }
        });
    }
}
