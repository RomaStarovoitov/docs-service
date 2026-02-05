package ru.starovoitov.docsservice.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.starovoitov.docsservice.dto.request.DocumentRecord;
import ru.starovoitov.docsservice.dto.request.DocumentSearchFilter;
import ru.starovoitov.docsservice.dto.request.DocumentSubmitOrApproveRecord;
import ru.starovoitov.docsservice.dto.request.IdsRequest;
import ru.starovoitov.docsservice.dto.response.ApprovalTestDto;
import ru.starovoitov.docsservice.dto.response.DocumentDto;
import ru.starovoitov.docsservice.dto.response.DocumentSubmitResult;
import ru.starovoitov.docsservice.dto.response.DocumentWithHistoryDto;
import ru.starovoitov.docsservice.exception.ValidationException;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;
import ru.starovoitov.docsservice.service.DocumentService;

import java.util.ArrayList;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;


    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    public ResponseEntity<DocumentsEntity> createDocument(@RequestBody @Valid DocumentRecord request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(documentService.createDocument(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentWithHistoryDto> getDocument(@PathVariable Long id) {
        return ResponseEntity
                .ok(documentService.getDocumentWithHistory(id));
    }

    @GetMapping("/{id}/test-approve")
    public ResponseEntity<ApprovalTestDto> testConcurrentApproval(
            @PathVariable Long id,
            @RequestParam int threads,
            @RequestParam int attempts) {
        ApprovalTestDto result = documentService.testConcurrentApproval(id, threads, attempts);
        return ResponseEntity
                .ok(result);
    }

    @PostMapping("/id-batch")
    public ResponseEntity<List<DocumentDto>> getDocumentBatch(
            @RequestBody IdsRequest request,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir
    ) {
        Pageable pageable = PageRequest.of(page, size,
                sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
        return ResponseEntity
                .ok(documentService.getDocumentBatch(request, pageable));
    }

    @PostMapping("/submit")
    public ResponseEntity<Boolean> submitDocuments(@Valid @RequestBody DocumentSubmitOrApproveRecord request) {
        return ResponseEntity
                .ok(documentService.submitDocument(request));
    }

    @PostMapping("/submit-batch")
    public List<DocumentSubmitResult> submitDocuments(
            @RequestBody IdsRequest request,
            @RequestHeader("initiator") String initiator
    ) {
        if (initiator != null && initiator.isEmpty()) {
            throw new ValidationException("Заголовок инициатора (initiator) должен быть предоставлен и не должен быть пустым.");
        }
        List<Long> ids = request.getIds();
        if (ids.isEmpty() || ids.size() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество ID должно быть от 1 до 1000");
        }

        List<DocumentSubmitResult> results = new ArrayList<>();

        for (Long id : ids) {
            DocumentSubmitOrApproveRecord record = new DocumentSubmitOrApproveRecord(id, initiator);
            boolean res = documentService.submitDocument(record);
            DocumentSubmitResult result = new DocumentSubmitResult(id, res ? "успешно" : "конфликт", "");
            results.add(result);
        }

        return results;
    }

    @PostMapping("/approve")
    public ResponseEntity<Boolean> approveDocuments(@RequestBody @Valid DocumentSubmitOrApproveRecord request) {
        return ResponseEntity
                .ok(documentService.approveDocument(request));
    }

    @PostMapping("/approve-batch")
    public List<DocumentSubmitResult> approveDocuments(
            @RequestBody IdsRequest request,
            @RequestHeader("initiator") String initiator
    ) {
        if (initiator != null && initiator.isEmpty()) {
            throw new ValidationException("Заголовок инициатора (initiator) должен быть предоставлен и не должен быть пустым.");
        }
        List<Long> ids = request.getIds();
        if (ids.isEmpty() || ids.size() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество ID должно быть от 1 до 1000");
        }

        List<DocumentSubmitResult> results = new ArrayList<>();

        for (Long id : ids) {
            DocumentSubmitOrApproveRecord record = new DocumentSubmitOrApproveRecord(id, initiator);
            boolean res = documentService.approveDocument(record);
            DocumentSubmitResult result = new DocumentSubmitResult(id, res ? "успешно" : "конфликт", "");
            results.add(result);
        }
        return results;
    }


    @PostMapping("/search")
    public ResponseEntity<List<DocumentsEntity>> searchDocuments(@RequestBody DocumentSearchFilter filter) {
        return ResponseEntity
                .ok(documentService.getDocumentByFilter(filter));
    }

}
