package com.example.findbook.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "external.data4library")
public record Data4LibraryProperties(
        String baseUrl,
        String authKey,
        String region
) {
}
