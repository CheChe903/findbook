package com.example.findbook.service;

import com.example.findbook.config.Data4LibraryProperties;
import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.BookSummary;
import com.example.findbook.dto.LibraryDistanceSummary;
import com.example.findbook.dto.LibrarySummary;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.dto.StationLocation;
import com.example.findbook.exception.NotFoundException;
import com.example.findbook.integration.Data4LibraryClient;
import com.example.findbook.integration.Data4LibraryMapper;
import com.example.findbook.integration.xml.BookDetailResponseXml;
import com.example.findbook.integration.xml.BookInfoXml;
import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.example.findbook.integration.xml.LibrarySearchResponseXml;
import com.example.findbook.integration.xml.LibraryXml;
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
    private static final double DEFAULT_RADIUS_KM = 5.0;

    private final Data4LibraryClient client;
    private final Data4LibraryProperties data4LibraryProperties;
    private final Data4LibraryMapper mapper = new Data4LibraryMapper();

    public BookService(Data4LibraryClient client,
                       Data4LibraryProperties data4LibraryProperties) {
        this.client = client;
        this.data4LibraryProperties = data4LibraryProperties;
    }

    public BookSearchResponse searchBooks(String keyword, int pageNo, int pageSize) {
        String normalizedKeyword = normalizeKeyword(keyword);
        BookSearchResponseXml response = client.searchBooks(normalizedKeyword, pageNo, pageSize);
        List<BookSummary> books = response.getDocs().stream()
                .map(mapper::toBookSummary)
                .filter(Objects::nonNull)
                .toList();
        return new BookSearchResponse(keyword, pageNo, pageSize, response.getNumFound(), books);
    }

    public NearestLibraryResponse findNearestLibrary(String isbn13, StationLocation station, Double radiusKm) {
        double effectiveRadius = normalizeRadius(radiusKm);
        BookSummary book = getBookSummary(isbn13);
        List<LibraryXml> libraryList = fetchLibraries(isbn13);
        List<LibraryDistance> distances = calculateDistances(libraryList, station);
        List<LibraryDistance> filtered = filterByRadius(distances, effectiveRadius);
        LibraryDistance nearest = filtered.get(0);
        LibrarySummary library = nearest.library();
        List<LibraryDistanceSummary> librarySummaries = toSummaries(filtered);
        return new NearestLibraryResponse(
                station.name(),
                station.latitude(),
                station.longitude(),
                book,
                library,
                nearest.distanceKm(),
                filtered.size(),
                libraryList.size(),
                librarySummaries
        );
    }

    private List<LibraryXml> fetchLibraries(String isbn13) {
        LibrarySearchResponseXml libraries = client.searchLibrariesByBook(
                isbn13,
                data4LibraryProperties.region(),
                LIBRARY_PAGE_NO,
                LIBRARY_PAGE_SIZE
        );
        List<LibraryXml> libraryList = Optional.ofNullable(libraries.getLibs()).orElse(List.of());
        if (libraryList.isEmpty()) {
            throw new NotFoundException("가까운 도서관을 찾을 수 없습니다.");
        }
        return libraryList;
    }

    private List<LibraryDistance> calculateDistances(List<LibraryXml> libraryList, StationLocation station) {
        return libraryList.stream()
                .map(mapper::toLibrarySummary)
                .flatMap(Optional::stream)
                .map(library -> toLibraryDistance(library, station))
                .sorted(Comparator.comparingDouble(LibraryDistance::distanceKm))
                .toList();
    }

    private List<LibraryDistance> filterByRadius(List<LibraryDistance> distances, double radiusKm) {
        List<LibraryDistance> filtered = distances.stream()
                .filter(distance -> distance.distanceKm() <= radiusKm)
                .toList();
        if (filtered.isEmpty()) {
            throw new NotFoundException(String.format("반경 %.0fkm 내 도서관을 찾을 수 없습니다.", radiusKm));
        }
        return filtered;
    }

    private List<LibraryDistanceSummary> toSummaries(List<LibraryDistance> filtered) {
        return filtered.stream()
                .map(distance -> new LibraryDistanceSummary(distance.library(), distance.distanceKm()))
                .toList();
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

    private LibraryDistance toLibraryDistance(LibrarySummary library, StationLocation station) {
        double distance = DistanceCalculator.haversine(
                station.latitude(),
                station.longitude(),
                library.latitude(),
                library.longitude()
        );
        return new LibraryDistance(library, distance);
    }

    private record LibraryDistance(LibrarySummary library, double distanceKm) {
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return "";
        }
        String normalized = keyword.replaceAll("\\s+", "");
        return normalized.isBlank() ? keyword : normalized;
    }

    private double normalizeRadius(Double radiusKm) {
        if (radiusKm == null || radiusKm.isNaN() || radiusKm <= 0) {
            return DEFAULT_RADIUS_KM;
        }
        return radiusKm;
    }
}
