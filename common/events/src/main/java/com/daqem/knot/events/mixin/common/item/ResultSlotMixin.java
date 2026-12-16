package com.daqem.knot.events.mixin.common.item;

import com.daqem.knot.events.common.item.ItemEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.RecipeHolder;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {

    @Shadow
    @Final
    private Player player;

    @Inject(method = "checkTakeAchievements", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/RecipeHolder;awardUsedRecipes(Lnet/minecraft/world/entity/player/Player;Ljava/util/List;)V"))
    public void knot$onRecipeCrafted(ItemStack carried, CallbackInfo ci) {
        if (this.player instanceof ServerPlayer serverPlayer) {
            if (((Slot) (Object) this).container instanceof RecipeHolder recipeHolder) {
                Recipe<?> recipe = recipeHolder.getRecipeUsed();
                if (recipe != null) {
                    ItemEvent.CRAFT_ITEM.invoker().onCraftItem(serverPlayer, recipe, carried);
                }
            }
        }
    }
}
