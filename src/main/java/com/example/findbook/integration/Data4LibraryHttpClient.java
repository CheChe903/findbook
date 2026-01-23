package com.example.findbook.integration;

import com.example.findbook.config.Data4LibraryProperties;
import com.example.findbook.exception.ExternalServiceException;
import com.example.findbook.integration.xml.BookDetailResponseXml;
import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.example.findbook.integration.xml.LibrarySearchResponseXml;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
public class Data4LibraryHttpClient implements Data4LibraryClient {
    private final RestTemplate restTemplate;
    private final XmlMapper xmlMapper;
    private final Data4LibraryProperties properties;

    public Data4LibraryHttpClient(RestTemplateBuilder restTemplateBuilder, Data4LibraryProperties properties) {
        this.restTemplate = restTemplateBuilder.build();
        this.properties = properties;
        this.xmlMapper = new XmlMapper();
        this.xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public BookSearchResponseXml searchBooks(String keyword, int pageNo, int pageSize) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("title", keyword);
        params.add("pageNo", String.valueOf(pageNo));
        params.add("pageSize", String.valueOf(pageSize));
        byte[] xml = get("/srchBooks", params);
        BookSearchResponseXml response = read(xml, BookSearchResponseXml.class);
        if (response.getError() != null && !response.getError().isBlank()) {
            throw new ExternalServiceException(response.getError());
        }
        return response;
    }

    public BookDetailResponseXml getBookDetail(String isbn13) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("isbn13", isbn13);
        params.add("loaninfoYN", "Y");
        byte[] xml = get("/srchDtlList", params);
        BookDetailResponseXml response = read(xml, BookDetailResponseXml.class);
        if (response.getError() != null && !response.getError().isBlank()) {
            throw new ExternalServiceException(response.getError());
        }
        return response;
    }

    public LibrarySearchResponseXml searchLibrariesByBook(String isbn13, String region, int pageNo, int pageSize) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("isbn", isbn13);
        params.add("region", region);
        params.add("pageNo", String.valueOf(pageNo));
        params.add("pageSize", String.valueOf(pageSize));
        byte[] xml = get("/libSrchByBook", params);
        LibrarySearchResponseXml response = read(xml, LibrarySearchResponseXml.class);
        if (response.getError() != null && !response.getError().isBlank()) {
            throw new ExternalServiceException(response.getError());
        }
        return response;
    }

    private byte[] get(String path, MultiValueMap<String, String> params) {
        if (properties.authKey() == null || properties.authKey().isBlank()) {
            throw new ExternalServiceException("data4library API 키가 설정되지 않았습니다.");
        }
        MultiValueMap<String, String> allParams = new LinkedMultiValueMap<>(params);
        allParams.add("authKey", properties.authKey());
        String url = UriComponentsBuilder
                .fromHttpUrl(properties.baseUrl() + path)
                .queryParams(allParams)
                .build()
                .encode()
                .toUriString();
        try {
            byte[] xml = restTemplate.getForObject(URI.create(url), byte[].class);
            if (xml == null || xml.length == 0) {
                throw new ExternalServiceException("data4library 응답이 비어있습니다.");
            }
            return xml;
        } catch (RestClientException ex) {
            throw new ExternalServiceException("data4library 호출 실패", ex);
        }
    }

    private <T> T read(byte[] xml, Class<T> type) {
        try {
            return xmlMapper.readValue(xml, type);
        } catch (Exception ex) {
            throw new ExternalServiceException("XML 파싱 실패", ex);
        }
    }
}
