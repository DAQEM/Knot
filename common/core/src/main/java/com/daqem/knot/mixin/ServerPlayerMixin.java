package com.daqem.knot.mixin;

import com.daqem.knot.permissions.PlayerPermissionSet;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Applied late, so the player is still attached when other mods change the returned permissions.
 */
@Mixin(value = ServerPlayer.class, priority = 1500)
public abstract class ServerPlayerMixin {

    @ModifyReturnValue(method = "permissions()Lnet/minecraft/server/permissions/PermissionSet;", at = @At("RETURN"))
    private PermissionSet knot$attachPlayer(PermissionSet original) {
        if (original instanceof LevelBasedPermissionSet levelBased) {
            return new PlayerPermissionSet((ServerPlayer) (Object) this, levelBased);
        }
        return original;
    }
}
