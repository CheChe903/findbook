package com.example.findbook.integration.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.ArrayList;
import java.util.List;

public class LibraryListXml {
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "lib")
    private List<LibraryXml> libs = new ArrayList<>();

    public LibraryListXml() {
    }

    public LibraryListXml(List<LibraryXml> libs) {
        this.libs = libs == null ? new ArrayList<>() : new ArrayList<>(libs);
    }

    public List<LibraryXml> getLibs() {
        return libs;
    }

    public void setLibs(List<LibraryXml> libs) {
        this.libs = libs;
    }
}
