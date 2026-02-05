package ru.starovoitov.docsservice.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DocumentRecord(
        @NotBlank(message = "Автор не может быть пустым")
        String author,
        @NotBlank(message = "Название не может быть пустым")
        String title
) {
}
