package com.daqem.knot.events.mixin.server;

import com.daqem.knot.api.Logger;
import com.daqem.knot.events.server.ServerLevelLifecycleEvent;
import com.daqem.knot.events.common.entity.EntityEvent;
import com.daqem.knot.events.server.CancellableExplosion;
import com.daqem.knot.events.common.TickEvent;
import com.daqem.knot.api.world.level.IServerLevel;
import com.daqem.knot.api.world.level.KnotScheduledTask;
import com.daqem.knot.events.server.ServerTickEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin extends Level implements WorldGenLevel, IServerLevel {

    @Unique
    private final Queue<KnotScheduledTask> knot$taskInbox = new ConcurrentLinkedQueue<>();

    @Unique
    private final PriorityQueue<KnotScheduledTask> knot$scheduledTasks = new PriorityQueue<>(Comparator.comparingLong(KnotScheduledTask::executionTime));

    protected ServerLevelMixin(WritableLevelData levelData, ResourceKey<Level> dimension, RegistryAccess registryAccess, Holder<DimensionType> dimensionTypeRegistration, Supplier<ProfilerFiller> profiler, boolean isClientSide, boolean isDebug, long biomeZoomSeed, int maxChainedNeighborUpdates) {
        super(levelData, dimension, registryAccess, dimensionTypeRegistration, profiler, isClientSide, isDebug, biomeZoomSeed, maxChainedNeighborUpdates);
    }

    @Unique
    @Override
    public void knot$schedule(int delayTicks, Runnable action) {
        // We calculate the target time based on current game time + delay
        long targetTime = this.getGameTime() + Math.max(0, delayTicks);
        this.knot$taskInbox.add(new KnotScheduledTask(targetTime, action));
    }

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void knot$preTick(CallbackInfo ci) {
        ServerTickEvent.SERVER_LEVEL_PRE.invoker().tick((ServerLevel) (Object) this);
        TickEvent.LEVEL_PRE.invoker().tick(this);

        // 1. Drain inbox to the schedule (Thread-safe transfer)
        KnotScheduledTask incoming;
        while ((incoming = this.knot$taskInbox.poll()) != null) {
            this.knot$scheduledTasks.add(incoming);
        }

        // 2. Run tasks that are due
        long currentTime = this.getGameTime();

        // While there are tasks, and the next task's time is now or in the past
        while (!this.knot$scheduledTasks.isEmpty() && this.knot$scheduledTasks.peek().executionTime() <= currentTime) {
            KnotScheduledTask task = this.knot$scheduledTasks.poll();
            if (task != null) {
                try {
                    task.action().run();
                } catch (Exception e) {
                    Logger.error("Error executing delayed task in ServerLevel", e);
                }
            }
        }
    }

    @Inject(
            method = "tick",
            at = @At("RETURN")
    )
    private void knot$postTick(CallbackInfo ci) {
        ServerTickEvent.SERVER_LEVEL_POST.invoker().tick((ServerLevel) (Object) this);
        TickEvent.LEVEL_POST.invoker().tick(this);
    }

    @Inject(method = "save", at = @At("HEAD"))
    private void knot$onServerLevelSave(ProgressListener progressListener, boolean flush, boolean noSave, CallbackInfo ci) {
        ServerLevelLifecycleEvent.SERVER_LEVEL_SAVE.invoker().onServerLevelSave((ServerLevel) (Object) this);
    }

    /**
     * An explosion that was canceled before it ran should not be sent to the players either.
     */
    @Inject(
            method = "explode",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Explosion;interactsWithBlocks()Z"),
            cancellable = true
    )
    private void knot$skipCanceledExplosion(CallbackInfoReturnable<Explosion> cir, @Local Explosion explosion) {
        if (((CancellableExplosion) explosion).knot$isCanceled()) {
            cir.setReturnValue(explosion);
        }
    }

    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void knot$onAddEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (EntityEvent.ADD.invoker().onAddEntity(entity, (ServerLevel) (Object) this).cancelsEvent()) {
            cir.setReturnValue(false);
        }
    }
}