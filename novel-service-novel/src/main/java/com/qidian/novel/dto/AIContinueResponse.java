package com.qidian.novel.dto;

public class AIContinueResponse {
    private String generatedText;

    public String getGeneratedText() { return generatedText; }
    public void setGeneratedText(String generatedText) { this.generatedText = generatedText; }

    public static AIContinueResponse of(String text) {
        AIContinueResponse r = new AIContinueResponse();
        r.generatedText = text;
        return r;
    }
}
