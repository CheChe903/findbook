package com.example.findbook.controller;

import com.example.findbook.config.Data4LibraryProperties;
import com.example.findbook.config.StationProperties;
import com.example.findbook.dto.BookSummary;
import com.example.findbook.dto.LibrarySummary;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.exception.ApiExceptionHandler;
import com.example.findbook.integration.Data4LibraryClient;
import com.example.findbook.integration.xml.BookDetailResponseXml;
import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.example.findbook.integration.xml.LibrarySearchResponseXml;
import com.example.findbook.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LibraryControllerTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        BookService bookService = new StubBookService();
        LibraryController controller = new LibraryController(bookService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    void returnsBadRequestWhenIsbnMissing() throws Exception {
        mockMvc.perform(get("/api/libraries/nearest"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNearestLibrary() throws Exception {
        mockMvc.perform(get("/api/libraries/nearest")
                        .param("isbn13", "9788934972464"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.library.name").value("Near Library"));
    }

    static class StubBookService extends BookService {
        StubBookService() {
            super(new FakeClient(), new StationProperties("암사역", 37.55, 127.12),
                    new Data4LibraryProperties("http://data4library.kr/api", "test", "11"));
        }

        @Override
        public NearestLibraryResponse findNearestLibrary(String isbn13) {
            BookSummary book = new BookSummary(isbn13, "사피엔스", "유발 하라리", "김영사", "2015", null, null);
            LibrarySummary library = new LibrarySummary("111", "Near Library", "서울시", "", 37.55, 127.12, null, null, null);
            return new NearestLibraryResponse("암사역", 37.55, 127.12, book, library, 0.0);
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
