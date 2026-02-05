package ru.starovoitov.docsservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.starovoitov.docsservice.dto.request.DocumentRecord;
import ru.starovoitov.docsservice.dto.request.DocumentSearchFilter;
import ru.starovoitov.docsservice.dto.request.DocumentSubmitOrApproveRecord;
import ru.starovoitov.docsservice.dto.request.IdsRequest;
import ru.starovoitov.docsservice.dto.response.*;
import ru.starovoitov.docsservice.enums.DocumentStatus;
import ru.starovoitov.docsservice.exception.ConflictException;
import ru.starovoitov.docsservice.exception.ResourceNotFoundException;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;
import ru.starovoitov.docsservice.repository.document.DocumentRepository;
import ru.starovoitov.docsservice.specification.DocumentSpecifications;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final HistoryService historyService;
    private final RegistryService registryService;

    private final ConcurrentHashMap<Long, Object> locks = new ConcurrentHashMap<>();

    public DocumentService(DocumentRepository documentRepository, HistoryService historyService, RegistryService registryService) {
        this.documentRepository = documentRepository;
        this.historyService = historyService;
        this.registryService = registryService;
    }

    public DocumentsEntity createDocument(DocumentRecord record) {
        DocumentsEntity doc = new DocumentsEntity();
        doc.setNumber(UUID.randomUUID().toString());
        doc.setAuthor(record.author());
        doc.setTitle(record.title());
        doc.setStatus(DocumentStatus.DRAFT.toString());
        LocalDateTime now = LocalDateTime.now();
        doc.setCreatedAt(now);
        doc.setUpdatedAt(now);
        documentRepository.save(doc);
        return doc;
    }


    public DocumentWithHistoryDto getDocumentWithHistory(Long id) {
        DocumentsEntity docOpt = documentRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Документ не найден с id: " + id));
        DocumentDto document = mappingToDocumentDto(docOpt);
        List<HistoryDto> history = historyService.getHistoryByDocumentId(id);
        return new DocumentWithHistoryDto(document, history);
    }

    public List<DocumentDto> getDocumentBatch(IdsRequest id, Pageable pageable) {
        Page<DocumentsEntity> documentsPage = documentRepository.findAllByIdIn(id.getIds(), pageable);
        return documentsPage.stream()
                .map(this::mappingToDocumentDto)
                .collect(Collectors.toList());
    }

    private DocumentDto mappingToDocumentDto(DocumentsEntity doc) {
        DocumentDto documentDto = new DocumentDto();
        documentDto.setId(doc.getId());
        documentDto.setAuthor(doc.getAuthor());
        documentDto.setNumber(doc.getNumber());
        documentDto.setStatus(doc.getStatus());
        documentDto.setTitle(doc.getTitle());
        documentDto.setCreatedAt(doc.getCreatedAt());
        documentDto.setUpdatedAt(doc.getUpdatedAt());
        return documentDto;
    }

    public boolean submitDocument(DocumentSubmitOrApproveRecord record) {
        DocumentsEntity doc = documentRepository
                .findById(record.id())
                .orElseThrow(() -> new ResourceNotFoundException("Документ не найден с id: " + record.id()));

        if (!doc.getStatus().equals(DocumentStatus.DRAFT.toString())) {
            throw new ConflictException("Недопустимый переход из " + doc.getStatus() + " в " + DocumentStatus.SUBMITTED);
        }

        historyService.addHistoryRecord(doc.getId(), record.userName(), DocumentStatus.SUBMITTED);
        doc.setStatus(DocumentStatus.SUBMITTED.toString());
        doc.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(doc);
        return true;
    }

    public boolean approveDocument(DocumentSubmitOrApproveRecord record) {
        Optional<DocumentsEntity> docOpt = documentRepository
                .findById(record.id());
//                .orElseThrow(() -> new ResourceNotFoundException("Документ не найден с id: " + record.id()));
        if (docOpt.isEmpty()) {
            return false;
        }
        DocumentsEntity doc = docOpt.get();
        if (!doc.getStatus().equals(DocumentStatus.SUBMITTED.toString())) {
//            throw new ConflictException("Недопустимый переход из " + doc.getStatus() + " в " + DocumentStatus.APPROVED);
            return false;
        }

        boolean registered = registryService.registerApproval(doc.getId());
        if (!registered) return false;

        historyService.addHistoryRecord(doc.getId(), record.userName(), DocumentStatus.APPROVED);
        doc.setStatus(DocumentStatus.APPROVED.toString());
        doc.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(doc);
        return true;
    }

    public List<DocumentsEntity> getDocumentByFilter(DocumentSearchFilter filter) {
        Specification<DocumentsEntity> spec = Specification
                .where(DocumentSpecifications.hasStatus(filter.getStatus()))
                .and(DocumentSpecifications.hasAuthor(filter.getAuthor()))
                .and(DocumentSpecifications.dateCreatedBetween(filter.getStartDate(), filter.getEndDate()));

        return documentRepository.findAll(spec);
    }

    public ApprovalTestDto testConcurrentApproval(Long documentId, int threads, int attempts) {
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Boolean>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        for (int i = 0; i < threads; i++) {
            futures.add(executor.submit(() -> tryApproveDocument(documentId, attempts)));
        }

        for (Future<Boolean> future : futures) {
            try {
                boolean result = future.get();
                if (result) {
                    successCount.incrementAndGet();
                } else {
                    conflictCount.incrementAndGet();
                }
            } catch (Exception e) {
                errorCount.incrementAndGet();
            }
        }

        Optional<DocumentsEntity> docOpt = documentRepository.findById(documentId);
        String status = docOpt.map(DocumentsEntity::getStatus).orElse("UNKNOWN");

        AnalysisResult analysis = new AnalysisResult();
        analysis.setSuccess(successCount.get());
        analysis.setConflicts(conflictCount.get());
        analysis.setErrors(errorCount.get());
        analysis.setFinalStatus(status);

        return new ApprovalTestDto(analysis);
    }

    private boolean tryApproveDocument(Long documentId, int attempts) {
        for (int i = 0; i < attempts; i++) {
            Object lock = locks.computeIfAbsent(documentId, k -> new Object());
            Optional<DocumentsEntity> optionalDoc = documentRepository.findById(documentId);
            if (optionalDoc.isEmpty()) {
                return false;
            }

            DocumentsEntity doc = optionalDoc.get();
            synchronized (lock) {
                if (!"SUBMITTED".equals(doc.getStatus())) {
                    locks.remove(documentId);
                    return false;
                }

                boolean registered = registryService.registerApproval(doc.getId());
                if (!registered) {
                    locks.remove(documentId);
                    return false;
                }

                try {
                    historyService.addHistoryRecord(doc.getId(), Thread.currentThread().getName(), DocumentStatus.APPROVED);
                    doc.setStatus(DocumentStatus.APPROVED.toString());
                    doc.setUpdatedAt(LocalDateTime.now());
                    documentRepository.save(doc);
                    locks.remove(documentId);
                    return true;
                } catch (Exception e) {
                    locks.remove(documentId);
                    return false;
                }

            }
        }
        return false;
    }
}
