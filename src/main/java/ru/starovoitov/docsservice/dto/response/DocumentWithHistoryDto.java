package ru.starovoitov.docsservice.dto.response;

import java.util.List;

public class DocumentWithHistoryDto {
    private DocumentDto document;
    private List<HistoryDto> history;

    public DocumentWithHistoryDto(DocumentDto document, List<HistoryDto> history) {
        this.document = document;
        this.history = history;
    }

    public DocumentDto getDocument() {
        return document;
    }

    public void setDocument(DocumentDto document) {
        this.document = document;
    }

    public List<HistoryDto> getHistory() {
        return history;
    }

    public void setHistory(List<HistoryDto> history) {
        this.history = history;
    }
}
