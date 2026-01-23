package com.example.findbook.integration;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;

@JacksonXmlRootElement(localName = "response")
public class BookSearchResponseXml {
    @JacksonXmlProperty(localName = "numFound")
    private int numFound;

    @JacksonXmlElementWrapper(localName = "docs")
    @JacksonXmlProperty(localName = "doc")
    private List<BookDocXml> docs = new ArrayList<>();

    @JacksonXmlProperty(localName = "error")
    private String error;

    public int getNumFound() {
        return numFound;
    }

    public void setNumFound(int numFound) {
        this.numFound = numFound;
    }

    public List<BookDocXml> getDocs() {
        return docs;
    }

    public void setDocs(List<BookDocXml> docs) {
        this.docs = docs;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
