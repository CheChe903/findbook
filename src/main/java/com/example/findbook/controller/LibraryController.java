package com.example.findbook.controller;

import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.service.BookService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/libraries")
@Validated
public class LibraryController {
    private final BookService bookService;

    public LibraryController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/nearest")
    public NearestLibraryResponse nearest(@RequestParam @NotBlank String isbn13) {
        return bookService.findNearestLibrary(isbn13);
    }
}
