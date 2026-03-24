package com.yourcompany.framework.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton ConfigReader that loads all configuration from {@code config.properties}.
 *
 * <p>System properties always take precedence over file-based properties, so values
 * can be overridden at runtime, e.g. {@code mvn test -Dbrowser=firefox -Dheadless=false}.
 *
 * <p>Usage:
 * <pre>
 *     String browser = ConfigReader.getInstance().getBrowser();
 * </pre>
 */
public class ConfigReader {

    private static final Logger log = LoggerFactory.getLogger(ConfigReader.class);
    private static final String CONFIG_FILE = "config.properties";

    /** Lazily initialised singleton instance. */
    private static volatile ConfigReader instance;

    private final Properties properties;

    // ── Constructor ────────────────────────────────────────────────────────

    private ConfigReader() {
        properties = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new RuntimeException(
                    "Configuration file not found on classpath: " + CONFIG_FILE);
            }
            properties.load(is);
            log.info("Configuration loaded from '{}'", CONFIG_FILE);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration: " + e.getMessage(), e);
        }
    }

    // ── Singleton accessor ─────────────────────────────────────────────────

    /**
     * Returns the singleton {@link ConfigReader} instance.
     * Thread-safe via double-checked locking.
     *
     * @return the global ConfigReader
     */
    public static ConfigReader getInstance() {
        if (instance == null) {
            synchronized (ConfigReader.class) {
                if (instance == null) {
                    instance = new ConfigReader();
                }
            }
        }
        return instance;
    }

    // ── Generic property access ────────────────────────────────────────────

    /**
     * Returns the value for {@code key}. System properties shadow file properties.
     *
     * @param key the property key
     * @return the resolved value, or {@code null} if not found
     */
    public String getProperty(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }
        String fileValue = properties.getProperty(key);
        return fileValue != null ? fileValue.trim() : null;
    }

    /**
     * Returns the value for {@code key}, falling back to {@code defaultValue}.
     *
     * @param key          the property key
     * @param defaultValue value to return when key is absent or blank
     * @return resolved value or default
     */
    public String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }

    // ── Typed convenience accessors ────────────────────────────────────────

    /**
     * Returns the target browser name: {@code chromium}, {@code firefox}, or {@code webkit}.
     *
     * @return browser name (default: {@code chromium})
     */
    public String getBrowser() {
        return getProperty("browser", "chromium");
    }

    /**
     * Returns {@code true} if the browser should run in headless mode.
     *
     * @return headless flag (default: {@code true})
     */
    public boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("headless", "true"));
    }

    /**
     * Returns the application base URL used by tests.
     *
     * @return base URL string (default: {@code https://example.com})
     */
    public String getBaseUrl() {
        return getProperty("baseUrl", "https://example.com");
    }

    /**
     * Returns the default element-wait timeout in milliseconds.
     *
     * @return timeout in ms (default: {@code 30000})
     */
    public int getTimeout() {
        return Integer.parseInt(getProperty("timeout", "30000"));
    }

    /**
     * Returns the slow-motion delay between Playwright actions in milliseconds.
     * Useful for debugging — set to 0 in CI.
     *
     * @return slow-mo delay in ms (default: {@code 0})
     */
    public int getSlowMo() {
        return Integer.parseInt(getProperty("slowMo", "0"));
    }
}
