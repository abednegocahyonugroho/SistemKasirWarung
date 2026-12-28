package config;

import java.time.Duration;

public final class ApiConfig {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080/api/barang";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);

    private ApiConfig() {
    }

    public static String getBarangBaseUrl() {
        String value = System.getProperty("API_BASE_URL");
        if (value == null || value.isBlank()) {
            value = System.getenv("API_BASE_URL");
        }
        if (value == null || value.isBlank()) {
            value = DEFAULT_BASE_URL;
        }
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    public static Duration getRequestTimeout() {
        return DEFAULT_TIMEOUT;
    }
}
