package com.example.findbook.dto;

public record LibrarySummary(
        String libCode,
        String name,
        String address,
        String tel,
        double latitude,
        double longitude,
        String homepage,
        String operatingTime,
        String closed
) {
}
