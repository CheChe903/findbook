package com.example.findbook.controller;

import com.example.findbook.config.StationProperties;
import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookViewController {
    private final BookService bookService;
    private final StationProperties stationProperties;

    public BookViewController(BookService bookService, StationProperties stationProperties) {
        this.bookService = bookService;
        this.stationProperties = stationProperties;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("stationName", stationProperties.name());
        return "index";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            Model model
    ) {
        model.addAttribute("stationName", stationProperties.name());
        if (keyword == null || keyword.isBlank()) {
            model.addAttribute("errorMessage", "검색어를 입력해주세요.");
            return "index";
        }

        try {
            BookSearchResponse response = bookService.searchBooks(keyword, pageNo, pageSize);
            model.addAttribute("response", response);
            model.addAttribute("books", response.books());
            return "results";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "index";
        }
    }

    @GetMapping("/nearest")
    public String nearest(@RequestParam(required = false) String isbn13, Model model) {
        model.addAttribute("stationName", stationProperties.name());
        if (isbn13 == null || isbn13.isBlank()) {
            model.addAttribute("errorMessage", "ISBN13을 입력해주세요.");
            return "nearest";
        }

        try {
            NearestLibraryResponse response = bookService.findNearestLibrary(isbn13);
            model.addAttribute("response", response);
            return "nearest";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "nearest";
        }
    }
}
