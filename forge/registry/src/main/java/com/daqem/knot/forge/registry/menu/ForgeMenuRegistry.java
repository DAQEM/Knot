package com.daqem.knot.forge.registry.menu;

import com.daqem.knot.registry.menu.MenuConstructor;
import com.daqem.knot.registry.menu.MenuRegistry;
import com.daqem.knot.registry.menu.SimpleMenuConstructor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class ForgeMenuRegistry implements MenuRegistry {

    @Override
    public <T extends AbstractContainerMenu> MenuType<@NotNull T> createSimple(SimpleMenuConstructor<T> constructor) {
        return new MenuType<>(constructor::create, FeatureFlags.DEFAULT_FLAGS);
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<@NotNull T> create(MenuConstructor<T> constructor) {
        return IForgeMenuType.create(constructor::create);
    }

    @Override
    public void open(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraDataWriter) {
        NetworkHooks.openScreen(player, provider, extraDataWriter);
    }
}
