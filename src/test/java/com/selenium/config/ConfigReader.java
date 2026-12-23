package com.selenium.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Loads classpath properties; JVM -D properties take precedence. */
public final class ConfigReader {
    private static final String CONFIG_FILE = "/config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private ConfigReader() { }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = ConfigReader.class.getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Configuration file not found: " + CONFIG_FILE);
            }
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public static String get(String key) {
        String override = System.getProperty(key);
        String value = (override != null && !override.isBlank())
                ? override
                : PROPERTIES.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing configuration property: " + key);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        try {
            return Integer.parseInt(get(key));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Configuration property '" + key + "' must be an integer", exception);
        }
    }

    public static boolean getBoolean(String key) {
        String value = get(key);
        if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException(
                    "Configuration property '" + key + "' must be true or false");
        }
        return Boolean.parseBoolean(value);
    }
}
