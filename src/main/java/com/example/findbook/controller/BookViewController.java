package com.example.findbook.controller;

import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.LibraryDistanceSummary;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.dto.StationLocation;
import com.example.findbook.service.BookService;
import com.example.findbook.service.StationSearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class BookViewController {
    private static final double DEFAULT_RADIUS_KM = 5.0;
    private static final int LIBRARY_PAGE_SIZE = 10;

    private final BookService bookService;
    private final StationSearchService stationSearchService;

    public BookViewController(BookService bookService,
                              StationSearchService stationSearchService) {
        this.bookService = bookService;
        this.stationSearchService = stationSearchService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("stationName", "");
        return "index";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String station,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            Model model
    ) {
        if (keyword == null || keyword.isBlank()) {
            return renderIndexError(model, station, "검색어를 입력해주세요.");
        }
        if (station == null || station.isBlank()) {
            return renderIndexError(model, station, "역 이름을 입력해주세요.");
        }

        try {
            StationLocation stationLocation = stationSearchService.resolve(station);
            BookSearchResponse response = bookService.searchBooks(keyword, pageNo, pageSize);
            model.addAttribute("response", response);
            model.addAttribute("books", response.books());
            model.addAttribute("stationName", stationLocation.name());
            model.addAttribute("stationInput", station);
            return "results";
        } catch (RuntimeException ex) {
            return renderIndexError(model, station, ex.getMessage());
        }
    }

    @GetMapping("/nearest")
    public String nearest(@RequestParam(required = false) String isbn13,
                          @RequestParam(required = false) String station,
                          @RequestParam(required = false) Double radiusKm,
                          @RequestParam(defaultValue = "1") int libraryPage,
                          Model model) {
        if (isbn13 == null || isbn13.isBlank()) {
            return renderNearestError(model, isbn13, station, radiusKm, libraryPage, "ISBN13을 입력해주세요.");
        }
        if (station == null || station.isBlank()) {
            return renderNearestError(model, isbn13, station, radiusKm, libraryPage, "역 이름을 입력해주세요.");
        }

        try {
            StationLocation stationLocation = stationSearchService.resolve(station);
            NearestLibraryResponse response = bookService.findNearestLibrary(isbn13, stationLocation, radiusKm);
            List<LibraryDistanceSummary> pagedLibraries = paginateLibraries(response.libraries(), libraryPage);
            model.addAttribute("response", response);
            model.addAttribute("libraries", pagedLibraries);
            model.addAttribute("stationName", stationLocation.name());
            model.addAttribute("radiusKm", radiusKm == null ? DEFAULT_RADIUS_KM : radiusKm);
            model.addAttribute("isbn13", isbn13);
            model.addAttribute("stationInput", station);
            model.addAttribute("libraryPage", libraryPage);
            model.addAttribute("libraryPageSize", LIBRARY_PAGE_SIZE);
            return "nearest";
        } catch (RuntimeException ex) {
            return renderNearestError(model, isbn13, station, radiusKm, libraryPage, ex.getMessage());
        }
    }

    private String renderIndexError(Model model, String station, String message) {
        model.addAttribute("stationName", station == null ? "" : station);
        model.addAttribute("errorMessage", message);
        return "index";
    }

    private String renderNearestError(Model model,
                                      String isbn13,
                                      String station,
                                      Double radiusKm,
                                      int libraryPage,
                                      String message) {
        model.addAttribute("stationName", station == null ? "" : station);
        model.addAttribute("radiusKm", radiusKm == null ? DEFAULT_RADIUS_KM : radiusKm);
        model.addAttribute("errorMessage", message);
        model.addAttribute("isbn13", isbn13);
        model.addAttribute("stationInput", station);
        model.addAttribute("libraryPage", libraryPage);
        model.addAttribute("libraryPageSize", LIBRARY_PAGE_SIZE);
        return "nearest";
    }

    private List<LibraryDistanceSummary> paginateLibraries(List<LibraryDistanceSummary> libraries, int page) {
        if (libraries == null || libraries.isEmpty()) {
            return List.of();
        }
        int total = libraries.size();
        int totalPages = (total + LIBRARY_PAGE_SIZE - 1) / LIBRARY_PAGE_SIZE;
        int safePage = Math.min(Math.max(page, 1), totalPages);
        int fromIndex = (safePage - 1) * LIBRARY_PAGE_SIZE;
        int toIndex = Math.min(fromIndex + LIBRARY_PAGE_SIZE, total);
        return libraries.subList(fromIndex, toIndex);
    }
}
