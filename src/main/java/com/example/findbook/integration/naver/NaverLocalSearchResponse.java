package com.example.findbook.integration.naver;

import java.util.List;

public record NaverLocalSearchResponse(
        int total,
        int start,
        int display,
        List<NaverLocalItem> items
) {
}
