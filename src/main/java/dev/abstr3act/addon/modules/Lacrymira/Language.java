package dev.abstr3act.addon.modules.Lacrymira;

import dev.abstr3act.addon.Compassion;
import dev.abstr3act.addon.module.LacrymiraModule;
import dev.abstr3act.addon.utils.ModuleLocalization;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;

public class Language extends LacrymiraModule {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final Setting<LanguageMode> language = this.sgGeneral.add(
        new EnumSetting.Builder<LanguageMode>()
            .name("Language")
            .description("Select the client language.")
            .defaultValue("zh_cn".equals(this.mc.options.language) ? LanguageMode.SimplifiedChinese : LanguageMode.English)
            .onChanged(this::applyLanguage)
            .build()
    );

    public Language() {
        super(Compassion.CLIENT, "Language", "Switch between English and Simplified Chinese.");
    }

    private void applyLanguage(LanguageMode mode) {
        if (mode.code.equals(this.mc.options.language)) return;

        this.mc.options.language = mode.code;
        this.mc.options.write();
        this.mc.reloadResources().thenRun(() -> this.mc.execute(ModuleLocalization::refreshModuleTitles));
    }

    private enum LanguageMode {
        English("en_us"),
        SimplifiedChinese("zh_cn");

        private final String code;

        LanguageMode(String code) {
            this.code = code;
        }
    }
}
