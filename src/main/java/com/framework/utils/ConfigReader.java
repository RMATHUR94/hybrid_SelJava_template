package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader — reads key-value pairs from config.properties.
 *
 * Uses static initializer block to load properties ONCE when the
 * class is first loaded, avoiding repeated file I/O.
 *
 * Interview Tip: Static initialization ensures the file is read only
 * once across the entire test suite (Singleton-like behavior).
 */
public class ConfigReader {

    private static final Logger log     = LogManager.getLogger(ConfigReader.class);
    private static final Properties props = new Properties();

    // Path relative to project root
    private static final String CONFIG_PATH =
            "src/test/resources/config/config.properties";

    static {
        try {
            FileInputStream fis = new FileInputStream(CONFIG_PATH);
            props.load(fis);
            fis.close();
            log.info("config.properties loaded successfully from: {}", CONFIG_PATH);
        } catch (IOException e) {
            log.error("FATAL: Could not load config.properties at {}", CONFIG_PATH);
            throw new RuntimeException("config.properties not found! Path: " + CONFIG_PATH, e);
        }
    }

    private ConfigReader() { /* utility class */ }

    /**
     * Returns value for a key.
     * Throws RuntimeException if key not found.
     */
    public static String get(String key) {
        String value = props.getProperty(key);
        if (value == null || value.isEmpty()) {
            throw new RuntimeException("Key '" + key + "' not found in config.properties");
        }
        return value.trim();
    }

    /**
     * Returns URL for given environment (qa, staging, prod).
     * Usage: ConfigReader.getURL("qa") → reads qa.url property
     */
    public static String getURL(String env) {
        return get(env + ".url");
    }

    /**
     * Returns integer value for timeout properties.
     */
    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    /**
     * Returns boolean value.
     */
    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
