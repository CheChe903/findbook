package com.example.findbook.integration;

import com.example.findbook.integration.xml.BookDetailResponseXml;
import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.example.findbook.integration.xml.LibrarySearchResponseXml;

public interface Data4LibraryClient {
    BookSearchResponseXml searchBooks(String keyword, int pageNo, int pageSize);

    BookDetailResponseXml getBookDetail(String isbn13);

    LibrarySearchResponseXml searchLibrariesByBook(String isbn13, String region, int pageNo, int pageSize);
}
