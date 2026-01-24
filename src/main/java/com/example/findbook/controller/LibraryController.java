package com.example.findbook.controller;

import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.dto.StationLocation;
import com.example.findbook.service.BookService;
import com.example.findbook.service.StationSearchService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/libraries")
@Validated
public class LibraryController {
    private final BookService bookService;
    private final StationSearchService stationSearchService;

    public LibraryController(BookService bookService,
                             StationSearchService stationSearchService) {
        this.bookService = bookService;
        this.stationSearchService = stationSearchService;
    }

    @GetMapping("/nearest")
    public ResponseEntity<NearestLibraryResponse> nearest(@RequestParam @NotBlank String isbn13,
                                                          @RequestParam @NotBlank String station,
                                                          @RequestParam(required = false) Double radiusKm) {
        StationLocation stationLocation = stationSearchService.resolve(station);
        return ResponseEntity.ok(bookService.findNearestLibrary(isbn13, stationLocation, radiusKm));
    }
}
