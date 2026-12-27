package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.server.CancellableExplosion;
import com.daqem.knot.events.server.ServerExplosionEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Explosion.class)
public abstract class ExplosionMixin implements CancellableExplosion {

    @Shadow
    @Final
    private Level level;

    @Shadow
    public abstract List<BlockPos> getToBlow();

    @Unique
    private boolean knot$canceled;

    @Override
    public void knot$cancel() {
        this.knot$canceled = true;
    }

    @Override
    public boolean knot$isCanceled() {
        return this.knot$canceled;
    }

    @ModifyExpressionValue(
            method = "explode",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"
            )
    )
    private List<Entity> knot$onExplosionDetonate(List<Entity> original) {
        if (this.level instanceof ServerLevel) {
            ServerExplosionEvent.DETONATE.invoker().onDetonate(this.level, (Explosion) (Object) this, original);
        }
        return original;
    }

    @Inject(method = "finalizeExplosion(Z)V", at = @At("HEAD"))
    private void knot$onExplosionBlocks(boolean spawnParticles, CallbackInfo ci) {
        if (!this.level.isClientSide()) {
            ServerExplosionEvent.BLOCKS.invoker().onExplosionBlocks(this.level, (Explosion) (Object) this, this.getToBlow());
        }
    }
}
