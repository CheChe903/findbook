package com.example.findbook.service;

import com.example.findbook.config.Data4LibraryProperties;
import com.example.findbook.config.StationProperties;
import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.BookSummary;
import com.example.findbook.dto.LibrarySummary;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.exception.NotFoundException;
import com.example.findbook.integration.BookDetailResponseXml;
import com.example.findbook.integration.BookDocXml;
import com.example.findbook.integration.BookInfoXml;
import com.example.findbook.integration.BookSearchResponseXml;
import com.example.findbook.integration.Data4LibraryClient;
import com.example.findbook.integration.LibrarySearchResponseXml;
import com.example.findbook.integration.LibraryXml;
import com.example.findbook.util.DistanceCalculator;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class BookService {
    private static final int LIBRARY_PAGE_NO = 1;
    private static final int LIBRARY_PAGE_SIZE = 200;

    private final Data4LibraryClient client;
    private final StationProperties stationProperties;
    private final Data4LibraryProperties data4LibraryProperties;

    public BookService(Data4LibraryClient client,
                       StationProperties stationProperties,
                       Data4LibraryProperties data4LibraryProperties) {
        this.client = client;
        this.stationProperties = stationProperties;
        this.data4LibraryProperties = data4LibraryProperties;
    }

    public BookSearchResponse searchBooks(String keyword, int pageNo, int pageSize) {
        BookSearchResponseXml response = client.searchBooks(keyword, pageNo, pageSize);
        List<BookSummary> books = response.getDocs().stream()
                .map(this::toBookSummary)
                .filter(Objects::nonNull)
                .toList();
        return new BookSearchResponse(keyword, pageNo, pageSize, response.getNumFound(), books);
    }

    public NearestLibraryResponse findNearestLibrary(String isbn13) {
        BookSummary book = getBookSummary(isbn13);
        LibrarySearchResponseXml libraries = client.searchLibrariesByBook(
                isbn13,
                data4LibraryProperties.region(),
                LIBRARY_PAGE_NO,
                LIBRARY_PAGE_SIZE
        );

        Optional<LibraryDistance> nearest = libraries.getLibs().stream()
                .map(this::toLibraryDistance)
                .flatMap(Optional::stream)
                .min(Comparator.comparingDouble(LibraryDistance::distanceKm));

        if (nearest.isEmpty()) {
            throw new NotFoundException("가까운 도서관을 찾을 수 없습니다.");
        }

        LibrarySummary library = nearest.get().library();
        return new NearestLibraryResponse(
                stationProperties.name(),
                stationProperties.latitude(),
                stationProperties.longitude(),
                book,
                library,
                nearest.get().distanceKm()
        );
    }

    private BookSummary getBookSummary(String isbn13) {
        BookDetailResponseXml detailResponse = client.getBookDetail(isbn13);
        BookInfoXml bookInfo = detailResponse.getDetail() != null ? detailResponse.getDetail().getBook() : null;
        if (bookInfo == null) {
            throw new NotFoundException("도서 정보를 찾을 수 없습니다.");
        }
        return new BookSummary(
                bookInfo.getIsbn13(),
                bookInfo.getBookName(),
                bookInfo.getAuthors(),
                bookInfo.getPublisher(),
                bookInfo.getPublicationYear(),
                bookInfo.getBookImageUrl(),
                bookInfo.getBookDetailUrl()
        );
    }

    private BookSummary toBookSummary(BookDocXml doc) {
        if (doc.getIsbn13() == null || doc.getIsbn13().isBlank()) {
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

    private Optional<LibraryDistance> toLibraryDistance(LibraryXml libraryXml) {
        Double lat = parseDouble(libraryXml.getLatitude());
        Double lon = parseDouble(libraryXml.getLongitude());
        if (lat == null || lon == null) {
            return Optional.empty();
        }

        double distance = DistanceCalculator.haversine(
                stationProperties.latitude(),
                stationProperties.longitude(),
                lat,
                lon
        );

        LibrarySummary summary = new LibrarySummary(
                libraryXml.getLibCode(),
                libraryXml.getLibName(),
                libraryXml.getAddress(),
                libraryXml.getTel(),
                lat,
                lon,
                libraryXml.getHomepage(),
                libraryXml.getOperatingTime(),
                libraryXml.getClosed()
        );

        return Optional.of(new LibraryDistance(summary, distance));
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

    private record LibraryDistance(LibrarySummary library, double distanceKm) {
    }
}
