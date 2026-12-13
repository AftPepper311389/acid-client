package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.utils.ModuleLocalization;
import dev.abstr3act.addon.utils.ModuleLocalizationAccess;
import meteordevelopment.meteorclient.systems.modules.Module;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Module.class, remap = false)
public abstract class ModuleLocalizationMixin implements ModuleLocalizationAccess {
    @Shadow @Final public String name;
    @Shadow @Final @Mutable public String title;
    @Shadow @Final @Mutable public String description;
    @Unique private String acid$originalTitle;
    @Unique private String acid$originalDescription;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void acid$localizeModule(CallbackInfo ci) {
        acid$originalTitle = title;
        acid$originalDescription = description;
        acid$refreshLocalization();
    }

    @Override
    public void acid$refreshLocalization() {
        title = ModuleLocalization.moduleTitle(name, acid$originalTitle);
        description = ModuleLocalization.moduleDescription(name, acid$originalDescription);
    }
}
