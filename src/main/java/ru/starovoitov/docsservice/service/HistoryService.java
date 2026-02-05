package ru.starovoitov.docsservice.service;

import org.springframework.stereotype.Service;
import ru.starovoitov.docsservice.dto.response.HistoryDto;
import ru.starovoitov.docsservice.enums.DocumentStatus;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;
import ru.starovoitov.docsservice.model.document.HistoryEntity;
import ru.starovoitov.docsservice.repository.document.DocumentRepository;
import ru.starovoitov.docsservice.repository.document.HistoryRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class HistoryService {
    private final HistoryRepository historyRepository;
    private final DocumentRepository documentRepository;

    public HistoryService(HistoryRepository historyRepository, DocumentRepository documentRepository) {
        this.historyRepository = historyRepository;
        this.documentRepository = documentRepository;
    }

    public void addHistoryRecord(Long documentId, String performedBy, DocumentStatus action) {
        addHistoryRecord(documentId,performedBy, action, null);
    }
    public void addHistoryRecord(Long documentId, String performedBy, DocumentStatus action, String comment) {
        HistoryEntity newHistory = new HistoryEntity();
        DocumentsEntity document = documentRepository.findById(documentId).get();
        newHistory.setDocument(document);
        newHistory.setNewAction(action.toString());
        newHistory.setOldAction(document.getStatus());
        if (comment != null && comment.isEmpty()) {
            newHistory.setComment("Перевод статуса с " + document.getStatus() + " на " + action + " выполнен " + performedBy);
        } else {
            newHistory.setComment(comment);
        }
        newHistory.setActionDate(LocalDateTime.now());
        newHistory.setPerformedBy(performedBy);
        historyRepository.save(newHistory);
    }

    public List<HistoryDto> getHistoryByDocumentId(Long documentId) {
        DocumentsEntity docOpt = documentRepository.getReferenceById(documentId);
        List<HistoryEntity> historyEntityList = historyRepository.findByDocumentOrderByPerformedByDesc(docOpt);

        List<HistoryDto> historyDtoList = new ArrayList<>();
        for (HistoryEntity historyEntity : historyEntityList) {
            HistoryDto historyDto = new HistoryDto();
            historyDto.setId(historyEntity.getId());
            historyDto.setActionDate(historyEntity.getActionDate());
            historyDto.setPerformedBy(historyEntity.getPerformedBy());
            historyDto.setOldAction(historyEntity.getOldAction());
            historyDto.setNewAction(historyEntity.getNewAction());
            historyDto.setComment(historyEntity.getComment());
            historyDtoList.add(historyDto);
        }
        return historyDtoList;
    }

}
