package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientLanguageEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {

    @Inject(
            method = "loadFrom",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;copyOf(Ljava/util/Map;)Ljava/util/Map;"
            )
    )
    private static void knot$onLoadFrom(ResourceManager resourceManager, List<String> languageStack, boolean defaultRightToLeft, CallbackInfoReturnable<ClientLanguage> cir, @Local Map<String, String> translations) {
        ClientLanguageEvent.LOAD.invoker().onLoad(resourceManager, languageStack, translations);
    }
}
