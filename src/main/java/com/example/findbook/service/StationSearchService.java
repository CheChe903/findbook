package com.example.findbook.service;

import com.example.findbook.dto.StationLocation;
import com.example.findbook.exception.NotFoundException;
import com.example.findbook.integration.naver.NaverLocalItem;
import com.example.findbook.integration.naver.NaverLocalSearchClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class StationSearchService {
    private static final Duration CACHE_TTL = Duration.ofHours(24);

    private final NaverLocalSearchClient client;
    private final Map<String, CachedStation> cache = new ConcurrentHashMap<>();

    public StationSearchService(NaverLocalSearchClient client) {
        this.client = client;
    }

    public StationLocation resolve(String input) {
        String normalized = normalizeStationName(input);
        StationLocation cached = getCached(normalized);
        if (cached != null) {
            return cached;
        }

        StationLocation location = fetchStation(normalized);
        putCache(normalized, location);
        return location;
    }

    private StationLocation fetchStation(String normalized) {
        String query = normalized + " 지하철역";
        return client.searchStation(query)
                .map(this::toStationLocation)
                .orElseThrow(() -> new NotFoundException("역 정보를 찾을 수 없습니다."));
    }

    private StationLocation getCached(String normalized) {
        CachedStation cached = cache.get(normalized);
        long now = System.currentTimeMillis();
        if (cached != null && cached.expiresAt() > now) {
            return cached.location();
        }
        return null;
    }

    private void putCache(String normalized, StationLocation location) {
        long now = System.currentTimeMillis();
        cache.put(normalized, new CachedStation(location, now + CACHE_TTL.toMillis()));
    }

    private StationLocation toStationLocation(NaverLocalItem item) {
        String name = stripHtml(Optional.ofNullable(item.title()).orElse("")).replaceAll("\\s+", "");
        double longitude = parseDouble(item.mapx());
        double latitude = parseDouble(item.mapy());
        if (Double.isNaN(latitude) || Double.isNaN(longitude)) {
            throw new NotFoundException("역 좌표 정보를 찾을 수 없습니다.");
        }
        return new StationLocation(name, latitude, longitude);
    }

    private String normalizeStationName(String input) {
        if (input == null) {
            return "";
        }
        String normalized = input.replaceAll("\\s+", "");
        if (!normalized.endsWith("역")) {
            normalized = normalized + "역";
        }
        return normalized;
    }

    private String stripHtml(String text) {
        return text.replaceAll("<[^>]*>", "");
    }

    private double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return Double.NaN;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }

    private record CachedStation(StationLocation location, long expiresAt) {
    }
}
