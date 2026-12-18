package com.mediacollectiontracker.provider.mal;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mal")
public record MalApiProperties(
        String clientId,
        Duration connectTimeout,
        Duration readTimeout) {

    public MalApiProperties {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalStateException(
                    "MAL client ID is missing. Set the MAL_CLIENT_ID environment variable.");
        }
        connectTimeout = requirePositive(connectTimeout, "connectTimeout");
        readTimeout = requirePositive(readTimeout, "readTimeout");
    }

    private static Duration requirePositive(Duration value, String propertyName) {
        if (value == null || value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException("mal." + propertyName + " must be a positive duration.");
        }
        return value;
    }
}
