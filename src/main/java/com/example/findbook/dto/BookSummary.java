package com.example.findbook.dto;

public record BookSummary(
        String isbn13,
        String title,
        String authors,
        String publisher,
        String publicationYear,
        String imageUrl,
        String detailUrl
) {
}
