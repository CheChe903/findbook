package com.example.findbook.integration;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;

@JacksonXmlRootElement(localName = "response")
public class LibrarySearchResponseXml {
    @JacksonXmlElementWrapper(localName = "libs")
    @JacksonXmlProperty(localName = "lib")
    private List<LibraryXml> libs = new ArrayList<>();

    @JacksonXmlProperty(localName = "error")
    private String error;

    public List<LibraryXml> getLibs() {
        return libs;
    }

    public void setLibs(List<LibraryXml> libs) {
        this.libs = libs;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
