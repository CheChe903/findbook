package com.example.findbook.controller;

import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.BookSummary;
import com.example.findbook.dto.LibrarySummary;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.dto.StationLocation;
import com.example.findbook.config.Data4LibraryProperties;
import com.example.findbook.integration.Data4LibraryClient;
import com.example.findbook.integration.xml.BookDetailResponseXml;
import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.example.findbook.integration.xml.LibrarySearchResponseXml;
import com.example.findbook.service.BookService;
import com.example.findbook.service.StationSearchService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class BookViewControllerTest {
    private MockMvc buildMockMvc(BookService bookService, StationSearchService stationSearchService) {
        BookViewController sut = new BookViewController(bookService, stationSearchService);
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");
        return MockMvcBuilders.standaloneSetup(sut)
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    void root_renders_index() throws Exception {
        // given
        MockMvc sut = buildMockMvc(new StubBookService(), new FakeStationSearchService());

        // when
        var result = sut.perform(get("/"));

        // then
        result.andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("stationName"));
    }

    @Test
    void search_renders_results_view() throws Exception {
        // given
        MockMvc sut = buildMockMvc(new StubBookService(), new FakeStationSearchService());

        // when
        var result = sut.perform(get("/search")
                .param("keyword", "역사")
                .param("station", "암사"));

        // then
        result.andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(model().attributeExists("books"));
    }

    @Test
    void nearest_renders_detail_view() throws Exception {
        // given
        MockMvc sut = buildMockMvc(new StubBookService(), new FakeStationSearchService());

        // when
        var result = sut.perform(get("/nearest")
                .param("isbn13", "9788934972464")
                .param("station", "암사")
                .param("radiusKm", "5"));

        // then
        result.andExpect(status().isOk())
                .andExpect(view().name("nearest"))
                .andExpect(model().attributeExists("response"));
    }

    static class StubBookService extends BookService {
        StubBookService() {
            super(new FakeClient(), new Data4LibraryProperties("http://data4library.kr/api", "test", "11"));
        }

        @Override
        public BookSearchResponse searchBooks(String keyword, int pageNo, int pageSize) {
            BookSummary book = new BookSummary("9788934972464", "사피엔스", "유발 하라리", "김영사", "2015", null, null);
            return new BookSearchResponse(keyword, pageNo, pageSize, 1, List.of(book));
        }

        @Override
        public NearestLibraryResponse findNearestLibrary(String isbn13, StationLocation station, Double radiusKm) {
            BookSummary book = new BookSummary(isbn13, "사피엔스", "유발 하라리", "김영사", "2015", null, null);
            LibrarySummary library = new LibrarySummary("111", "Near Library", "서울시", "", 37.55, 127.12, null, null, null);
            return new NearestLibraryResponse("암사역", 37.55, 127.12, book, library, 0.0, 1, 2, List.of());
        }
    }

    static class FakeStationSearchService extends StationSearchService {
        FakeStationSearchService() {
            super(null);
        }

        @Override
        public StationLocation resolve(String input) {
            return new StationLocation("암사역", 37.55, 127.12);
        }
    }

    static class FakeClient implements Data4LibraryClient {
        @Override
        public BookSearchResponseXml searchBooks(String keyword, int pageNo, int pageSize) {
            return new BookSearchResponseXml();
        }

        @Override
        public BookDetailResponseXml getBookDetail(String isbn13) {
            return new BookDetailResponseXml();
        }

        @Override
        public LibrarySearchResponseXml searchLibrariesByBook(String isbn13, String region, int pageNo, int pageSize) {
            return new LibrarySearchResponseXml();
        }
    }
}
