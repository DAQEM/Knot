package com.daqem.knot;

import com.daqem.knot.permissions.PermissionNodeCheck;
import com.daqem.knot.registry.Registry;
import com.daqem.knot.registry.pack.GlobalPackPaths;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.permissions.PermissionCheck;

public final class KnotMod {

    public static final String MOD_ID = "knot";
    public static final Knot API = new Knot(MOD_ID);

    public static void init() {
        GlobalPackPaths.init();
        PlayerChangeTracker.init();
        Knot.TRANSPORT.init();
        Knot.Events.Tick.SERVER_POST.register(server -> Knot.TRANSPORT.serverTick());
        Knot.Events.Player.PLAYER_QUIT.register(Knot.TRANSPORT::disconnected);
        Knot.Events.Server.LIFECYCLE_STOPPED.register(server -> Knot.TRANSPORT.serverStopped());
        com.daqem.knot.translation.ServerTranslations.init();
        registerPermissionChecks();
    }

    /**
     * Command reports serialize requirements, which fails for checks of an unregistered type.
     */
    private static void registerPermissionChecks() {
        Registry<MapCodec<? extends PermissionCheck>> registry = API.createRegistry(BuiltInRegistries.PERMISSION_CHECK_TYPE);
        registry.register("permission_node", () -> PermissionNodeCheck.MAP_CODEC);
        registry.register();
    }
}