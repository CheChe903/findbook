package com.example.findbook.integration;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;

@JacksonXmlRootElement(localName = "response")
public class LibrarySearchResponseXml {
    @JacksonXmlProperty(localName = "libs")
    private LibraryListXml libs;

    @JacksonXmlProperty(localName = "error")
    private String error;

    public List<LibraryXml> getLibs() {
        return libs == null ? List.of() : libs.getLibs();
    }

    public void setLibs(LibraryListXml libs) {
        this.libs = libs;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
