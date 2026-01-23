package com.example.findbook.integration.naver;

import com.fasterxml.jackson.annotation.JsonProperty;

public record NaverLocalItem(
        String title,
        String link,
        String category,
        String description,
        String telephone,
        String address,
        @JsonProperty("roadAddress") String roadAddress,
        String mapx,
        String mapy
) {
}
