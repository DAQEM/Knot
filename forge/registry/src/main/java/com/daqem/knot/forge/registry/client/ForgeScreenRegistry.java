package com.daqem.knot.forge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.ScreenBinder;
import com.daqem.knot.registry.client.ScreenRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeScreenRegistry implements ScreenRegistry {
    private static final Map<Supplier<? extends MenuType<?>>, ScreenBinder<?, ?>> BINDINGS = new HashMap<>();

    @Override
    public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<@NotNull T>> void bind(
            Supplier<? extends MenuType<? extends @NotNull T>> menuType,
            ScreenBinder<T, U> screenBinder) {
        BINDINGS.put(menuType, screenBinder);
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onClientSetup(FMLClientSetupEvent event) {
        // This event fires for several mods at the same time, while the map of the game isn't thread safe
        event.enqueueWork(() -> {
            BINDINGS.forEach((type, binder) ->
                    MenuScreens.register((MenuType) type.get(), binder::create));
            BINDINGS.clear();
        });
    }
}