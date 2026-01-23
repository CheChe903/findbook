package com.example.findbook.integration;

public interface Data4LibraryClient {
    BookSearchResponseXml searchBooks(String keyword, int pageNo, int pageSize);

    BookDetailResponseXml getBookDetail(String isbn13);

    LibrarySearchResponseXml searchLibrariesByBook(String isbn13, String region, int pageNo, int pageSize);
}
