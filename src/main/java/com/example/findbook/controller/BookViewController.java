package com.example.findbook.controller;

import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.dto.StationLocation;
import com.example.findbook.service.BookService;
import com.example.findbook.service.StationSearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookViewController {
    private static final double DEFAULT_RADIUS_KM = 5.0;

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
                          Model model) {
        if (isbn13 == null || isbn13.isBlank()) {
            return renderNearestError(model, isbn13, station, radiusKm, "ISBN13을 입력해주세요.");
        }
        if (station == null || station.isBlank()) {
            return renderNearestError(model, isbn13, station, radiusKm, "역 이름을 입력해주세요.");
        }

        try {
            StationLocation stationLocation = stationSearchService.resolve(station);
            NearestLibraryResponse response = bookService.findNearestLibrary(isbn13, stationLocation, radiusKm);
            model.addAttribute("response", response);
            model.addAttribute("stationName", stationLocation.name());
            model.addAttribute("radiusKm", radiusKm == null ? DEFAULT_RADIUS_KM : radiusKm);
            model.addAttribute("isbn13", isbn13);
            model.addAttribute("stationInput", station);
            return "nearest";
        } catch (RuntimeException ex) {
            return renderNearestError(model, isbn13, station, radiusKm, ex.getMessage());
        }
    }

    private String renderIndexError(Model model, String station, String message) {
        model.addAttribute("stationName", station == null ? "" : station);
        model.addAttribute("errorMessage", message);
        return "index";
    }

    private String renderNearestError(Model model, String isbn13, String station, Double radiusKm, String message) {
        model.addAttribute("stationName", station == null ? "" : station);
        model.addAttribute("radiusKm", radiusKm == null ? DEFAULT_RADIUS_KM : radiusKm);
        model.addAttribute("errorMessage", message);
        model.addAttribute("isbn13", isbn13);
        model.addAttribute("stationInput", station);
        return "nearest";
    }
}
