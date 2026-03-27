package com.mobile.utils.config;

import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * MobileConfigManager — Singleton config loader for mobile framework.
 * Loads local.properties or cloud.properties based on platform.
 */
@Log4j2
public final class MobileConfigManager {

    private static volatile MobileConfigManager instance;
    private final Properties properties = new Properties();

    private MobileConfigManager() {
        String platform    = System.getProperty("platform", "local");
        String configFile  = "config/" + platform + ".properties";

        try (InputStream is = getClass().getClassLoader().getResourceAsStream(configFile)) {
            if (is != null) {
                properties.load(is);
                log.info("Loaded mobile config: {} | platform={}", configFile, platform.toUpperCase());
            } else {
                log.warn("Config file not found: {} — using defaults", configFile);
            }
        } catch (IOException e) {
            log.error("Failed to load mobile config: {}", configFile);
        }
        properties.putAll(System.getProperties());
    }

    public static MobileConfigManager getInstance() {
        if (instance == null) {
            synchronized (MobileConfigManager.class) {
                if (instance == null) instance = new MobileConfigManager();
            }
        }
        return instance;
    }

    public String get(String key) {
        String v = properties.getProperty(key);
        if (v == null || v.isBlank())
            throw new RuntimeException("Mobile config key not found: [" + key + "]");
        return v.trim();
    }

    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }
}
