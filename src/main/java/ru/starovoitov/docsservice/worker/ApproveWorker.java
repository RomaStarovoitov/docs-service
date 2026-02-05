package ru.starovoitov.docsservice.worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.starovoitov.docsservice.enums.DocumentStatus;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;
import ru.starovoitov.docsservice.model.registry.ApprovalsRegistryEntity;
import ru.starovoitov.docsservice.repository.document.DocumentRepository;
import ru.starovoitov.docsservice.repository.registry.ApprovalRegistryRepository;
import ru.starovoitov.docsservice.service.HistoryService;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ApproveWorker {

    private static final Logger logger = LoggerFactory.getLogger(ApproveWorker.class);

    @Value("${app.batchSize}")
    private int batchSize;

    private final DocumentRepository documentRepository;
    private final ApprovalRegistryRepository approvalRegistryRepository;
    private final HistoryService historyService;

    public ApproveWorker(DocumentRepository documentRepository, ApprovalRegistryRepository approvalRegistryRepository, HistoryService historyService) {
        this.documentRepository = documentRepository;
        this.approvalRegistryRepository = approvalRegistryRepository;
        this.historyService = historyService;
    }

    @Async
    @Scheduled(fixedDelayString = "${app.approveIntervalMs}")
    public void run() {
        try {
            List<DocumentsEntity> submittedDocs = documentRepository.findByStatusOrderByCreatedAtAsc(
                    DocumentStatus.SUBMITTED.toString(), PageRequest.of(0, batchSize)
            );
            logger.info("Найдено {} документов SUBMITTED для утверждения", submittedDocs.size());

            for (DocumentsEntity doc : submittedDocs) {
                try {
                    ApprovalsRegistryEntity reg = new ApprovalsRegistryEntity();
                    reg.setDocumentId(doc.getId());
                    reg.setStatus(DocumentStatus.APPROVED.toString());
                    reg.setRegisteredAt(LocalDateTime.now());
                    try {
                        approvalRegistryRepository.save(reg);
                        logger.info("Документ id {} утвержден и запись в реестре создана", doc.getId());
                        historyService.addHistoryRecord(doc.getId(), "systemApproveWorker", DocumentStatus.APPROVED);
                        doc.setStatus(DocumentStatus.APPROVED.toString());
                        doc.setUpdatedAt(LocalDateTime.now());
                        documentRepository.save(doc);
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                        logger.error("Ошибка при создании записи в реестре для документа id {}: {}", doc.getId(), e.getMessage());
                    }

                } catch (Exception e) {
                    logger.error("Ошибка при утверждении документа id {}: {}", doc.getId(), e.getMessage());
                }
            }
            logger.info("Обработка SUBMITTED завершена");
        } catch (Exception e) {
            logger.error("Ошибка в ApproveWorker", e);
        }
    }
}
