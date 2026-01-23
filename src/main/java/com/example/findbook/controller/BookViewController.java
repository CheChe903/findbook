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
        model.addAttribute("stationName", "");
        if (keyword == null || keyword.isBlank()) {
            model.addAttribute("errorMessage", "검색어를 입력해주세요.");
            return "index";
        }
        if (station == null || station.isBlank()) {
            model.addAttribute("errorMessage", "역 이름을 입력해주세요.");
            return "index";
        }

        try {
            StationLocation stationLocation = stationSearchService.resolve(station);
            BookSearchResponse response = bookService.searchBooks(keyword, pageNo, pageSize);
            model.addAttribute("response", response);
            model.addAttribute("books", response.books());
            model.addAttribute("stationName", stationLocation.name());
            return "results";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "index";
        }
    }

    @GetMapping("/nearest")
    public String nearest(@RequestParam(required = false) String isbn13,
                          @RequestParam(required = false) String station,
                          @RequestParam(required = false) Double radiusKm,
                          Model model) {
        model.addAttribute("stationName", "");
        if (isbn13 == null || isbn13.isBlank()) {
            model.addAttribute("errorMessage", "ISBN13을 입력해주세요.");
            return "nearest";
        }
        if (station == null || station.isBlank()) {
            model.addAttribute("errorMessage", "역 이름을 입력해주세요.");
            return "nearest";
        }

        try {
            StationLocation stationLocation = stationSearchService.resolve(station);
            NearestLibraryResponse response = bookService.findNearestLibrary(isbn13, stationLocation, radiusKm);
            model.addAttribute("response", response);
            model.addAttribute("stationName", stationLocation.name());
            model.addAttribute("radiusKm", radiusKm == null ? 5 : radiusKm);
            return "nearest";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "nearest";
        }
    }
}
