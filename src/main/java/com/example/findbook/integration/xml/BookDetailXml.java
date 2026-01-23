package com.example.findbook.integration.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

public class BookDetailXml {
    @JacksonXmlProperty(localName = "book")
    private BookInfoXml book;

    public BookInfoXml getBook() {
        return book;
    }

    public void setBook(BookInfoXml book) {
        this.book = book;
    }
}
