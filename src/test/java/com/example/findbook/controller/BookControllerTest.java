package com.example.findbook.controller;

import com.example.findbook.config.Data4LibraryProperties;
import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.BookSummary;
import com.example.findbook.exception.ApiExceptionHandler;
import com.example.findbook.integration.Data4LibraryClient;
import com.example.findbook.integration.xml.BookDetailResponseXml;
import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.example.findbook.integration.xml.LibrarySearchResponseXml;
import com.example.findbook.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BookControllerTest {
    private MockMvc buildMockMvc() {
        BookService bookService = new StubBookService();
        BookController controller = new BookController(bookService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        return MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    void missing_keyword_returns_bad_request() throws Exception {
        // given
        MockMvc sut = buildMockMvc();

        // when
        var result = sut.perform(get("/api/v1/books/search"));

        // then
        result.andExpect(status().isBadRequest());
    }

    @Test
    void search_returns_results() throws Exception {
        // given
        MockMvc sut = buildMockMvc();

        // when
        var result = sut.perform(get("/api/v1/books/search")
                .param("keyword", "역사"));

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.books[0].isbn13").value("9788934972464"));
    }

    static class StubBookService extends BookService {
        StubBookService() {
            super(new FakeClient(), new Data4LibraryProperties("http://data4library.kr/api", "test", "11"));
        }

        @Override
        public BookSearchResponse searchBooks(String keyword, int pageNo, int pageSize) {
            BookSummary book = new BookSummary(
                    "9788934972464",
                    "사피엔스",
                    "유발 하라리",
                    "김영사",
                    "2015",
                    null,
                    null
            );
            return new BookSearchResponse(keyword, pageNo, pageSize, 1, List.of(book));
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
