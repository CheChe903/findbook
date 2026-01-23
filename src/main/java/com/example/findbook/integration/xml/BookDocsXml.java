package com.example.findbook.integration.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.ArrayList;
import java.util.List;

public class BookDocsXml {
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "doc")
    private List<BookDocXml> docs = new ArrayList<>();

    public BookDocsXml() {
    }

    public BookDocsXml(List<BookDocXml> docs) {
        this.docs = docs == null ? new ArrayList<>() : new ArrayList<>(docs);
    }

    public List<BookDocXml> getDocs() {
        return docs;
    }

    public void setDocs(List<BookDocXml> docs) {
        this.docs = docs;
    }
}
