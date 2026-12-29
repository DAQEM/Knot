package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.common.entity.player.PlayerChanges;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerStatsCounter.class)
abstract class ServerStatsCounterMixin extends StatsCounter {
    @Unique private int knot$previous;

    @Inject(method = "setValue", at = @At("HEAD"))
    private void knot$before(Player player, Stat<?> stat, int count, CallbackInfo ci) {
        knot$previous = PlayerChanges.STAT_CHANGED.hasListeners() ? getValue(stat) : count;
    }

    @Inject(method = "setValue", at = @At("RETURN"))
    private void knot$after(Player player, Stat<?> stat, int count, CallbackInfo ci) {
        if (player instanceof ServerPlayer serverPlayer && knot$previous != count) {
            PlayerChanges.STAT_CHANGED.invoker().changed(serverPlayer, stat, knot$previous, count);
        }
    }
}
