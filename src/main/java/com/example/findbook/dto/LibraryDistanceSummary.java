package com.example.findbook.dto;

public record LibraryDistanceSummary(
        LibrarySummary library,
        double distanceKm
) {
}
