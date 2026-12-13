package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.utils.ModuleLocalization;
import meteordevelopment.meteorclient.systems.modules.Category;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Category.class, remap = false)
public abstract class CategoryLocalizationMixin {
    @Shadow @Final @Mutable public String name;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void acid$localizeCategory(CallbackInfo ci) {
        name = ModuleLocalization.categoryTitle(name);
    }
}
