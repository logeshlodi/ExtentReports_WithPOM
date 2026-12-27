package io.github.logeshlodi.extentreports.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Properties;

/**
 * One place to read settings, so tests never hard-code a browser, a timeout or a URL.
 *
 * <p>Lookup order (first match wins):
 * <ol>
 *   <li>JVM system property, e.g. {@code -Dbrowser=firefox}</li>
 *   <li>Environment variable, upper case with dots as underscores, e.g. {@code BROWSER=firefox}</li>
 *   <li>{@code src/test/resources/config.properties}</li>
 * </ol>
 * Why: the same build runs on a laptop, in CI and on a Grid without code changes, and
 * secrets can come from the environment instead of a committed file.
 */
public final class Config {

    private static final Properties SETTINGS_FILE = load();

    private Config() {
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        }
        if (isBlank(value)) {
            value = SETTINGS_FILE.getProperty(key);
        }
        return isBlank(value) ? "" : value.trim();
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value.isEmpty() ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        return value.isEmpty() ? defaultValue : Integer.parseInt(value);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value.isEmpty() ? defaultValue : Boolean.parseBoolean(value);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream settingsStream = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (settingsStream != null) {
                properties.load(settingsStream);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read config.properties", e);
        }
        return properties;
    }
}
