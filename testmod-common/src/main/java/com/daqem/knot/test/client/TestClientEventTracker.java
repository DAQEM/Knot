package com.daqem.knot.test.client;

import com.daqem.knot.Knot;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.test.client.screen.BoxOfSecretsScreen;
import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class TestClientEventTracker {

    private static final Map<String, AtomicInteger> COUNTS = new ConcurrentHashMap<>();
    private static final AtomicBoolean CANCEL_SCREEN_OPEN = new AtomicBoolean(false);
    private static final AtomicReference<BlockPos> LAST_BOX_POS = new AtomicReference<>(null);
    private static final AtomicReference<String> LAST_SYSTEM_MSG = new AtomicReference<>("");
    private static final AtomicReference<String> LAST_CHAT_RECEIVED = new AtomicReference<>("");

    private TestClientEventTracker() {
    }

    private static void inc(String key) {
        COUNTS.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
    }

    public static int get(String key) {
        AtomicInteger val = COUNTS.get(key);
        return val != null ? val.get() : 0;
    }

    public static void setCancelScreenOpen(boolean cancel) {
        CANCEL_SCREEN_OPEN.set(cancel);
    }

    public static BlockPos getLastBoxPos() {
        return LAST_BOX_POS.get();
    }

    public static String getLastSystemMsg() {
        return LAST_SYSTEM_MSG.get();
    }

    public static String getLastChatReceived() {
        return LAST_CHAT_RECEIVED.get();
    }

    public static void resetUiAndChat() {
        for (String key : new String[]{
                "screen_before_open", "screen_before_init", "screen_after_init",
                "screen_before_render", "screen_after_render", "screen_container_fg",
                "raw_key", "raw_mouse_pre", "raw_mouse_post", "raw_scroll",
                "screen_key_pre", "screen_key_post", "screen_mouse_pre", "screen_mouse_post",
                "screen_scroll_pre", "screen_scroll_post",
                "chat_send", "chat_receive", "chat_system"
        }) {
            COUNTS.computeIfAbsent(key, k -> new AtomicInteger(0)).set(0);
        }
        CANCEL_SCREEN_OPEN.set(false);
        LAST_SYSTEM_MSG.set("");
        LAST_CHAT_RECEIVED.set("");
    }

    public static void register() {
        Knot.Events.Client.LIFECYCLE_STARTED.register(client -> inc("lifecycle_started"));
        Knot.Events.Client.LevelLifecycle.CLIENT_LEVEL_LOAD.register(level -> inc("level_load"));
        Knot.Events.Client.LevelLifecycle.CLIENT_LEVEL_UNLOAD.register(level -> inc("level_unload"));

        Knot.Events.Client.PLAYER_JOIN.register(player -> inc("player_join"));
        Knot.Events.Client.PLAYER_QUIT.register(player -> inc("player_quit"));
        Knot.Events.Client.PLAYER_RESPAWN.register(player -> inc("player_respawn"));

        Knot.Events.Client.Tick.CLIENT_PRE.register(client -> inc("client_tick_pre"));
        Knot.Events.Client.Tick.CLIENT_POST.register(client -> inc("client_tick_post"));
        Knot.Events.Client.Tick.CLIENT_LEVEL_PRE.register(level -> inc("client_level_tick_pre"));
        Knot.Events.Client.Tick.CLIENT_LEVEL_POST.register(level -> inc("client_level_tick_post"));
        Knot.Events.Client.Tick.CLIENT_PLAYER_PRE.register(player -> inc("client_player_tick_pre"));
        Knot.Events.Client.Tick.CLIENT_PLAYER_POST.register(player -> inc("client_player_tick_post"));

        Knot.Events.Client.HUD_RENDER.register((graphics, delta) -> inc("hud_render"));
        Knot.Events.Client.RECIPE_UPDATE.register(recipeManager -> inc("recipe_update"));

        Knot.Events.Client.SCREEN_BEFORE_OPEN.register((current, nextWrapper) -> {
            inc("screen_before_open");
            if (nextWrapper.getValue() instanceof BoxOfSecretsScreen boxScreen) {
                LAST_BOX_POS.set(boxScreen.getMenu().getPos());
            }
            if (CANCEL_SCREEN_OPEN.get() && nextWrapper.getValue() != null) {
                return EventResult.INTERRUPT_FALSE;
            }
            return EventResult.PASS;
        });
        Knot.Events.Client.SCREEN_BEFORE_INIT.register(screen -> {
            inc("screen_before_init");
            if (screen instanceof BoxOfSecretsScreen boxScreen) {
                LAST_BOX_POS.set(boxScreen.getMenu().getPos());
            }
            return EventResult.PASS;
        });
        Knot.Events.Client.SCREEN_AFTER_INIT.register(screen -> inc("screen_after_init"));
        Knot.Events.Client.SCREEN_BEFORE_RENDER.register((screen, g, mx, my, pt) -> {
            inc("screen_before_render");
            return EventResult.PASS;
        });
        Knot.Events.Client.SCREEN_AFTER_RENDER.register((screen, g, mx, my, pt) -> inc("screen_after_render"));
        Knot.Events.Client.SCREEN_RENDER_CONTAINER_FOREGROUND.register((screen, g, mx, my) -> inc("screen_container_fg"));

        Knot.Events.Client.RAW_INPUT_KEY_PRESSED.register((client, key, scan, action, mods) -> {
            inc("raw_key");
            return EventResult.PASS;
        });
        Knot.Events.Client.RAW_INPUT_MOUSE_CLICKED_PRE.register((client, btn, action, mods) -> {
            inc("raw_mouse_pre");
            return EventResult.PASS;
        });
        Knot.Events.Client.RAW_INPUT_MOUSE_CLICKED_POST.register((client, btn, action, mods) -> inc("raw_mouse_post"));
        Knot.Events.Client.RAW_INPUT_MOUSE_SCROLLED.register((client, dx, dy) -> {
            inc("raw_scroll");
            return EventResult.PASS;
        });

        Knot.Events.Client.SCREEN_INPUT_KEY_PRESSED_PRE.register((client, screen, key, scan, mods) -> {
            inc("screen_key_pre");
            return EventResult.PASS;
        });
        Knot.Events.Client.SCREEN_INPUT_KEY_PRESSED_POST.register((client, screen, key, scan, mods) -> inc("screen_key_post"));
        Knot.Events.Client.SCREEN_INPUT_MOUSE_CLICKED_PRE.register((client, screen, mx, my, btn) -> {
            inc("screen_mouse_pre");
            return EventResult.PASS;
        });
        Knot.Events.Client.SCREEN_INPUT_MOUSE_CLICKED_POST.register((client, screen, mx, my, btn) -> inc("screen_mouse_post"));
        Knot.Events.Client.SCREEN_INPUT_MOUSE_SCROLLED_PRE.register((client, screen, mx, my, sx, sy) -> {
            inc("screen_scroll_pre");
            return EventResult.PASS;
        });
        Knot.Events.Client.SCREEN_INPUT_MOUSE_SCROLLED_POST.register((client, screen, mx, my, sx, sy) -> inc("screen_scroll_post"));

        Knot.Events.Client.CHAT_SEND.register(msg -> {
            inc("chat_send");
            return EventResult.PASS;
        });
        Knot.Events.Client.CHAT_RECEIVE.register((type, msg) -> {
            inc("chat_receive");
            if (msg.getValue() != null) {
                LAST_CHAT_RECEIVED.set(msg.getValue().getString());
            }
            return EventResult.PASS;
        });
        Knot.Events.Client.CHAT_SYSTEM_MESSAGE.register(msg -> {
            inc("chat_system");
            if (msg.getValue() != null) {
                LAST_SYSTEM_MSG.set(msg.getValue().getString());
            }
            return EventResult.PASS;
        });
    }
}
