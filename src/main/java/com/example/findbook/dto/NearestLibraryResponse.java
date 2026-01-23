package com.example.findbook.dto;

public record NearestLibraryResponse(
        String stationName,
        double stationLatitude,
        double stationLongitude,
        BookSummary book,
        LibrarySummary library,
        double distanceKm,
        int librariesCount,
        int totalLibrariesCount,
        java.util.List<LibraryDistanceSummary> libraries
) {
}
