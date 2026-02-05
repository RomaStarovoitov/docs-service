package ru.starovoitov.docsservice.dto.response;

public record DocumentSubmitResult(
        Long id,
        String result,
        String message) {
}
