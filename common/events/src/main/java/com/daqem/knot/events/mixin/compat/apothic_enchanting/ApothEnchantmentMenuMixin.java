package com.daqem.knot.events.mixin.compat.apothic_enchanting;

import com.daqem.knot.events.compat.apothic_enchanting.ApothicEnchantingCompat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The annotation processor can't remap members of a class that isn't on the classpath, so the Forge names are listed next to the Mojang ones.
 */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu", remap = false)
public class ApothEnchantmentMenuMixin {

    @Inject(method = {"clickMenuButton", "m_6366_"}, at = @At("HEAD"))
    private void knot$captureCost(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        // id is the slot index (0, 1, or 2). The actual level cost is id + 1.
        ApothicEnchantingCompat.getInstance().setCapturedCost(id + 1);
    }

    @Inject(method = {"clickMenuButton", "m_6366_"}, at = @At("RETURN"))
    private void knot$clearCost(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        ApothicEnchantingCompat.getInstance().clearCapturedCost();
    }
}