package dev.abstr3act.addon.utils;

import net.minecraft.client.resource.language.I18n;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;

import java.util.Locale;

public final class ModuleLocalization {
    private static final String PREFIX = "acid.";

    private ModuleLocalization() {
    }

    public static String moduleTitle(String name, String fallback) {
        return translate("module." + moduleKey(name) + ".name", fallback);
    }

    public static String moduleDescription(String name, String fallback) {
        return translate("module." + moduleKey(name) + ".description", fallback);
    }

    public static String settingTitle(String name, String fallback) {
        return translate("setting." + settingKey(name) + ".name", fallback);
    }

    public static String settingDescription(String name, String fallback) {
        return translate("setting." + settingKey(name) + ".description", fallback);
    }

    public static String categoryTitle(String name) {
        return translate("category." + moduleKey(name), name);
    }

    public static void refreshModuleTitles() {
        for (Module module : Modules.get().getAll()) {
            ((ModuleLocalizationAccess) module).acid$refreshLocalization();
        }
    }

    private static String translate(String path, String fallback) {
        String translationKey = PREFIX + path;
        return I18n.hasTranslation(translationKey) ? I18n.translate(translationKey) : fallback;
    }

    private static String moduleKey(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
    }

    private static String settingKey(String value) {
        return value.trim()
            .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "_")
            .replaceAll("^_|_$", "");
    }
}
