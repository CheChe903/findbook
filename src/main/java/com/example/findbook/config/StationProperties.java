package com.example.findbook.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.station")
public record StationProperties(
        String name,
        double latitude,
        double longitude
) {
}
