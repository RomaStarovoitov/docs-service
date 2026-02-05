package ru.starovoitov.docsservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DocumentSubmitOrApproveRecord(

        @NotNull(message = "Идентификатор документа не может быть пустым")
        Long id,

        @NotBlank(message = "Имя пользователя не может быть пустым")
        String userName
) {
}
