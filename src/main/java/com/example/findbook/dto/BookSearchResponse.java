package com.example.findbook.dto;

import java.util.List;

public record BookSearchResponse(
        String keyword,
        int pageNo,
        int pageSize,
        int total,
        List<BookSummary> books
) {
}
