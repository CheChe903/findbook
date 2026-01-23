package com.example.findbook.service;

import com.example.findbook.config.Data4LibraryProperties;
import com.example.findbook.config.StationProperties;
import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.BookSummary;
import com.example.findbook.dto.LibrarySummary;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.exception.NotFoundException;
import com.example.findbook.integration.Data4LibraryClient;
import com.example.findbook.integration.Data4LibraryMapper;
import com.example.findbook.integration.xml.BookDetailResponseXml;
import com.example.findbook.integration.xml.BookInfoXml;
import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.example.findbook.integration.xml.LibrarySearchResponseXml;
import com.example.findbook.util.DistanceCalculator;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

@Service
public class BookService {
    private static final int LIBRARY_PAGE_NO = 1;
    private static final int LIBRARY_PAGE_SIZE = 200;

    private final Data4LibraryClient client;
    private final StationProperties stationProperties;
    private final Data4LibraryProperties data4LibraryProperties;
    private final Data4LibraryMapper mapper = new Data4LibraryMapper();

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
                .map(mapper::toBookSummary)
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
                .map(mapper::toLibrarySummary)
                .flatMap(Optional::stream)
                .map(this::toLibraryDistance)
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
        BookSummary summary = mapper.toBookSummary(bookInfo);
        if (summary == null) {
            throw new NotFoundException("도서 정보를 찾을 수 없습니다.");
        }
        return summary;
    }

    private LibraryDistance toLibraryDistance(LibrarySummary library) {
        double distance = DistanceCalculator.haversine(
                stationProperties.latitude(),
                stationProperties.longitude(),
                library.latitude(),
                library.longitude()
        );
        return new LibraryDistance(library, distance);
    }

    private record LibraryDistance(LibrarySummary library, double distanceKm) {
    }
}
