package com.simitclient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

public final class SimitSettings {
    private static final Map<SimitModule, Boolean> ENABLED = new EnumMap<>(SimitModule.class);
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("simitclient.properties");

    private SimitSettings() {}

    public static void load() {
        for (SimitModule module : SimitModule.values()) {
            ENABLED.put(module, module.defaultEnabled());
        }

        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);
            for (SimitModule module : SimitModule.values()) {
                String value = properties.getProperty(module.name());
                if (value != null) {
                    ENABLED.put(module, Boolean.parseBoolean(value));
                }
            }
        } catch (IOException exception) {
            SimitClient.LOGGER.error("Simit Client ayarları okunamadı.", exception);
        }
    }

    public static boolean isEnabled(SimitModule module) {
        return ENABLED.getOrDefault(module, module.defaultEnabled());
    }

    public static void toggle(SimitModule module) {
        ENABLED.put(module, !isEnabled(module));
        save();
    }

    public static void setEnabled(SimitModule module, boolean enabled) {
        ENABLED.put(module, enabled);
        save();
    }

    private static void save() {
        Properties properties = new Properties();
        for (SimitModule module : SimitModule.values()) {
            properties.setProperty(module.name(), Boolean.toString(isEnabled(module)));
        }

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (OutputStream output = Files.newOutputStream(CONFIG_PATH)) {
                properties.store(output, "Simit Client settings");
            }
        } catch (IOException exception) {
            SimitClient.LOGGER.error("Simit Client ayarları kaydedilemedi.", exception);
        }
    }
}
