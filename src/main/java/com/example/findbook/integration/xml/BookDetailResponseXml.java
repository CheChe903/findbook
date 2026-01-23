package com.example.findbook.integration.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "response")
public class BookDetailResponseXml {
    @JacksonXmlProperty(localName = "detail")
    private BookDetailXml detail;

    @JacksonXmlProperty(localName = "error")
    private String error;

    public BookDetailXml getDetail() {
        return detail;
    }

    public void setDetail(BookDetailXml detail) {
        this.detail = detail;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
