package ru.starovoitov.docsservice.dto.response;

import java.time.LocalDateTime;

public class DocumentDto {
    private Long id;              // Уникальный идентификатор
    private String number;        // Номер документа
    private String author;        // Автор документа
    private String title;         // Название документа
    private String status;        // Статус (например, "активен", "черновик" и т.д.)
    private LocalDateTime createdAt;   // Дата и время создания
    private LocalDateTime updatedAt;   // Дата и время последнего обновления

    // Конструкторы
    public DocumentDto() {
    }

    public DocumentDto(Long id, String number, String author, String title, String status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.number = number;
        this.author = author;
        this.title = title;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
