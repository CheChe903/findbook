package com.example.findbook.integration;

import com.example.findbook.dto.BookSummary;
import com.example.findbook.dto.LibrarySummary;
import com.example.findbook.integration.xml.BookDocXml;
import com.example.findbook.integration.xml.BookInfoXml;
import com.example.findbook.integration.xml.LibraryXml;

import java.util.Optional;

public class Data4LibraryMapper {
    public BookSummary toBookSummary(BookDocXml doc) {
        if (doc == null || doc.getIsbn13() == null || doc.getIsbn13().isBlank()) {
            return null;
        }
        return new BookSummary(
                doc.getIsbn13(),
                doc.getBookName(),
                doc.getAuthors(),
                doc.getPublisher(),
                doc.getPublicationYear(),
                doc.getBookImageUrl(),
                doc.getBookDetailUrl()
        );
    }

    public BookSummary toBookSummary(BookInfoXml info) {
        if (info == null || info.getIsbn13() == null || info.getIsbn13().isBlank()) {
            return null;
        }
        return new BookSummary(
                info.getIsbn13(),
                info.getBookName(),
                info.getAuthors(),
                info.getPublisher(),
                info.getPublicationYear(),
                info.getBookImageUrl(),
                info.getBookDetailUrl()
        );
    }

    public Optional<LibrarySummary> toLibrarySummary(LibraryXml libraryXml) {
        if (libraryXml == null) {
            return Optional.empty();
        }
        Double lat = parseDouble(libraryXml.getLatitude());
        Double lon = parseDouble(libraryXml.getLongitude());
        if (lat == null || lon == null) {
            return Optional.empty();
        }
        return Optional.of(new LibrarySummary(
                libraryXml.getLibCode(),
                libraryXml.getLibName(),
                libraryXml.getAddress(),
                libraryXml.getTel(),
                lat,
                lon,
                libraryXml.getHomepage(),
                libraryXml.getOperatingTime(),
                libraryXml.getClosed()
        ));
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
