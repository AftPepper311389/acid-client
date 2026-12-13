package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.utils.ModuleLocalization;
import meteordevelopment.meteorclient.settings.Setting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Setting.class, remap = false)
public abstract class SettingLocalizationMixin {
    @Shadow @Final public String name;
    @Shadow @Final @Mutable public String title;
    @Shadow @Final @Mutable public String description;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void acid$localizeSetting(CallbackInfo ci) {
        title = ModuleLocalization.settingTitle(name, title);
        description = ModuleLocalization.settingDescription(name, description);
    }
}
