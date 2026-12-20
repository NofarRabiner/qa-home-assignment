package com.saucedemo.config;

import java.time.Duration;

/**
 * Central place for run-time configuration.
 * Every value can be overridden from the command line with -D, e.g.:
 * <pre>mvn test -Dheadless=true -Dbrowser=edge -DtimeoutSeconds=15</pre>
 */
public final class Config {

    private Config() {
    }

    public static String baseUrl() {
        return System.getProperty("baseUrl", "https://www.saucedemo.com");
    }

    public static String browser() {
        return System.getProperty("browser", "chrome").trim().toLowerCase();
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty("headless", "false"));
    }

    public static Duration timeout() {
        return Duration.ofSeconds(Long.getLong("timeoutSeconds", 10L));
    }
}
