package com.example.findbook.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({Data4LibraryProperties.class, NaverProperties.class})
public class AppConfig {
}
