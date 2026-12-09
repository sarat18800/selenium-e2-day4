package com.company.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Properties files. Loads config/{env}.properties (default qa).
 * System properties (-Dkey=value) always override file values, which keeps CI flexible.
 */
public final class ConfigReader {
    private static final Properties P = new Properties();

    static {
        String env = System.getProperty("env", "qa");
        String file = "config/" + env + ".properties";
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException("Config file not found on classpath: " + file);
            }
            P.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Cannot load " + file, e);
        }
    }

    private ConfigReader() {}

    public static String get(String key) {
        return System.getProperty(key, P.getProperty(key));
    }

    public static String get(String key, String defaultValue) {
        String v = get(key);
        return v == null ? defaultValue : v;
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key).trim());
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key, "false").trim());
    }
}
