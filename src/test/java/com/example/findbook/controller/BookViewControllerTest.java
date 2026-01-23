package com.example.findbook.controller;

import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.BookSummary;
import com.example.findbook.dto.LibrarySummary;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.dto.StationLocation;
import com.example.findbook.service.BookService;
import com.example.findbook.service.StationSearchService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(BookViewController.class)
class BookViewControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private StationSearchService stationSearchService;

    @Test
    void rendersIndex() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("stationName"));
    }

    @Test
    void rendersSearchResults() throws Exception {
        BookSummary book = new BookSummary("9788934972464", "사피엔스", "유발 하라리", "김영사", "2015", null, null);
        BookSearchResponse response = new BookSearchResponse("역사", 1, 10, 1, List.of(book));
        Mockito.when(bookService.searchBooks(anyString(), anyInt(), anyInt())).thenReturn(response);
        Mockito.when(stationSearchService.resolve(anyString()))
                .thenReturn(new StationLocation("암사역", 37.55, 127.12));

        mockMvc.perform(get("/search")
                        .param("keyword", "역사")
                        .param("station", "암사"))
                .andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(model().attributeExists("books"));
    }

    @Test
    void rendersNearestLibrary() throws Exception {
        BookSummary book = new BookSummary("9788934972464", "사피엔스", "유발 하라리", "김영사", "2015", null, null);
        LibrarySummary library = new LibrarySummary("111", "Near Library", "서울시", "", 37.55, 127.12, null, null, null);
        NearestLibraryResponse response = new NearestLibraryResponse("암사역", 37.55, 127.12, book, library, 0.0, 1, 2, List.of());
        Mockito.when(stationSearchService.resolve(anyString()))
                .thenReturn(new StationLocation("암사역", 37.55, 127.12));
        Mockito.when(bookService.findNearestLibrary(anyString(), any(StationLocation.class), any()))
                .thenReturn(response);

        mockMvc.perform(get("/nearest")
                        .param("isbn13", "9788934972464")
                        .param("station", "암사")
                        .param("radiusKm", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("nearest"))
                .andExpect(model().attributeExists("response"));
    }

}
