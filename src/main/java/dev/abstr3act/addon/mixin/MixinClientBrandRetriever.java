package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.modules.Compassion.ClientSpoof;
import net.minecraft.client.ClientBrandRetriever;
import meteordevelopment.meteorclient.systems.Systems;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientBrandRetriever.class})
public class MixinClientBrandRetriever {
    @Inject(
        method = {"getClientModName"},
        at = {@At("HEAD")},
        cancellable = true,
        remap = false
    )
    private static void getClientModNameHook(CallbackInfoReturnable<String> cir) {
        Modules modules = Systems.get(Modules.class);
        if (modules == null) return;

        ClientSpoof clientSpoof = modules.get(ClientSpoof.class);
        if (clientSpoof != null && clientSpoof.isActive()) {
            cir.setReturnValue(clientSpoof.getClientName());
        }
    }
}
