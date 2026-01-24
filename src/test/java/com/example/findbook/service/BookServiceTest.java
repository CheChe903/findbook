package com.example.findbook.service;

import com.example.findbook.config.Data4LibraryProperties;
import com.example.findbook.dto.BookSearchResponse;
import com.example.findbook.dto.NearestLibraryResponse;
import com.example.findbook.dto.StationLocation;
import com.example.findbook.integration.Data4LibraryClient;
import com.example.findbook.integration.xml.BookDetailResponseXml;
import com.example.findbook.integration.xml.BookDetailXml;
import com.example.findbook.integration.xml.BookDocsXml;
import com.example.findbook.integration.xml.BookDocXml;
import com.example.findbook.integration.xml.BookInfoXml;
import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.example.findbook.integration.xml.LibrarySearchResponseXml;
import com.example.findbook.integration.xml.LibraryListXml;
import com.example.findbook.integration.xml.LibraryXml;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookServiceTest {
    private final Data4LibraryProperties apiProps = new Data4LibraryProperties("http://data4library.kr/api", "test", "11");

    @Test
    void nearest_library_is_selected_from_filtered_results() {
        // given
        Data4LibraryClient client = new FakeData4LibraryClient();
        BookService sut = new BookService(client, apiProps);

        // when
        NearestLibraryResponse result = sut.findNearestLibrary(
                "9788934972464",
                new StationLocation("암사역", 37.55017888309653, 127.12756000306506),
                5.0
        );

        // then
        assertThat(result.library().name()).isEqualTo("Near Library");
        assertThat(result.distanceKm()).isEqualTo(0.0);
        assertThat(result.librariesCount()).isEqualTo(1);
        assertThat(result.totalLibrariesCount()).isEqualTo(2);
        assertThat(result.libraries()).hasSize(1);
    }

    @Test
    void search_maps_book_results() {
        // given
        Data4LibraryClient client = new FakeData4LibraryClient();
        BookService sut = new BookService(client, apiProps);

        // when
        BookSearchResponse result = sut.searchBooks("역사", 1, 2);

        // then
        assertThat(result.books()).hasSize(1);
        assertThat(result.books().get(0).isbn13()).isEqualTo("9788934972464");
    }

    private static class FakeData4LibraryClient implements Data4LibraryClient {
        @Override
        public BookSearchResponseXml searchBooks(String keyword, int pageNo, int pageSize) {
            BookSearchResponseXml response = new BookSearchResponseXml();
            response.setNumFound(1);
            BookDocXml doc = new BookDocXml();
            doc.setIsbn13("9788934972464");
            doc.setBookName("사피엔스");
            doc.setAuthors("유발 하라리");
            doc.setPublisher("김영사");
            doc.setPublicationYear("2015");
            response.setDocs(new BookDocsXml(List.of(doc)));
            return response;
        }

        @Override
        public BookDetailResponseXml getBookDetail(String isbn13) {
            BookInfoXml info = new BookInfoXml();
            info.setIsbn13(isbn13);
            info.setBookName("사피엔스");
            info.setAuthors("유발 하라리");
            info.setPublisher("김영사");
            info.setPublicationYear("2015");

            BookDetailXml detail = new BookDetailXml();
            detail.setBook(info);

            BookDetailResponseXml response = new BookDetailResponseXml();
            response.setDetail(detail);
            return response;
        }

        @Override
        public LibrarySearchResponseXml searchLibrariesByBook(String isbn13, String region, int pageNo, int pageSize) {
            LibraryXml near = new LibraryXml();
            near.setLibCode("111");
            near.setLibName("Near Library");
            near.setLatitude("37.55017888309653");
            near.setLongitude("127.12756000306506");
            near.setAddress("서울시");

            LibraryXml far = new LibraryXml();
            far.setLibCode("222");
            far.setLibName("Far Library");
            far.setLatitude("37.700000");
            far.setLongitude("127.000000");
            far.setAddress("서울시");

            LibrarySearchResponseXml response = new LibrarySearchResponseXml();
            response.setLibs(new LibraryListXml(List.of(near, far)));
            return response;
        }
    }
}
