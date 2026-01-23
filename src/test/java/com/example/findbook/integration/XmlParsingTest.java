package com.example.findbook.integration;

import com.example.findbook.integration.xml.BookSearchResponseXml;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class XmlParsingTest {
    @Test
    void parsesBookSearchDocs() throws Exception {
        String xml = new String(
                XmlParsingTest.class.getResourceAsStream("/book-search-macbook.xml").readAllBytes(),
                StandardCharsets.UTF_8
        );
        XmlMapper mapper = new XmlMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        BookSearchResponseXml response = mapper.readValue(xml, BookSearchResponseXml.class);

        assertThat(response.getNumFound()).isEqualTo(6);
        assertThat(response.getDocs()).hasSize(3);
        assertThat(response.getDocs().get(0).getIsbn13()).isEqualTo("9791165348274");
    }
}
