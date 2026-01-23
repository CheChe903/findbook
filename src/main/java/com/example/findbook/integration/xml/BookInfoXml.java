package com.example.findbook.integration.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

public class BookInfoXml {
    @JacksonXmlProperty(localName = "bookname")
    private String bookName;

    @JacksonXmlProperty(localName = "authors")
    private String authors;

    @JacksonXmlProperty(localName = "publisher")
    private String publisher;

    @JacksonXmlProperty(localName = "publication_year")
    private String publicationYear;

    @JacksonXmlProperty(localName = "isbn13")
    private String isbn13;

    @JacksonXmlProperty(localName = "bookImageURL")
    private String bookImageUrl;

    @JacksonXmlProperty(localName = "bookDtlUrl")
    private String bookDetailUrl;

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getAuthors() {
        return authors;
    }

    public void setAuthors(String authors) {
        this.authors = authors;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(String publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getIsbn13() {
        return isbn13;
    }

    public void setIsbn13(String isbn13) {
        this.isbn13 = isbn13;
    }

    public String getBookImageUrl() {
        return bookImageUrl;
    }

    public void setBookImageUrl(String bookImageUrl) {
        this.bookImageUrl = bookImageUrl;
    }

    public String getBookDetailUrl() {
        return bookDetailUrl;
    }

    public void setBookDetailUrl(String bookDetailUrl) {
        this.bookDetailUrl = bookDetailUrl;
    }
}
