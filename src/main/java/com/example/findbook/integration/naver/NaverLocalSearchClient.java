package com.example.findbook.integration.naver;

import com.example.findbook.config.NaverProperties;
import com.example.findbook.exception.ExternalServiceException;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@Component
public class NaverLocalSearchClient {
    private final RestTemplate restTemplate;
    private final NaverProperties properties;

    public NaverLocalSearchClient(RestTemplateBuilder restTemplateBuilder, NaverProperties properties) {
        this.restTemplate = restTemplateBuilder.build();
        this.properties = properties;
    }

    public Optional<NaverLocalItem> searchStation(String query) {
        validateKeys();
        String url = buildUrl(query);
        HttpHeaders headers = buildHeaders();

        try {
            NaverLocalSearchResponse response = restTemplate.exchange(
                    URI.create(url),
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    NaverLocalSearchResponse.class
            ).getBody();
            if (response == null || response.items() == null || response.items().isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(response.items().get(0));
        } catch (RestClientException ex) {
            throw new ExternalServiceException("네이버 로컬 검색 호출 실패", ex);
        }
    }

    private void validateKeys() {
        if (properties.clientId() == null || properties.clientId().isBlank()
                || properties.clientSecret() == null || properties.clientSecret().isBlank()) {
            throw new ExternalServiceException("네이버 API 키가 설정되지 않았습니다.");
        }
    }

    private String buildUrl(String query) {
        return UriComponentsBuilder
                .fromHttpUrl(properties.baseUrl() + "/v1/search/local.json")
                .queryParam("query", query)
                .queryParam("display", 1)
                .queryParam("start", 1)
                .queryParam("sort", "random")
                .build()
                .encode()
                .toUriString();
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(MediaType.parseMediaTypes("application/json"));
        headers.add("X-Naver-Client-Id", properties.clientId());
        headers.add("X-Naver-Client-Secret", properties.clientSecret());
        return headers;
    }
}
