package ru.starovoitov.docsservice.worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.starovoitov.docsservice.dto.request.DocumentSubmitOrApproveRecord;
import ru.starovoitov.docsservice.enums.DocumentStatus;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;
import ru.starovoitov.docsservice.repository.document.DocumentRepository;
import ru.starovoitov.docsservice.service.DocumentService;

import java.util.List;

@Component
public class SubmitWorker {

    private static final Logger logger = LoggerFactory.getLogger(SubmitWorker.class);

    @Value("${app.batchSize}")
    private int batchSize;

    private final DocumentRepository documentRepository;
    private final DocumentService documentService;

    public SubmitWorker(DocumentRepository documentRepository, DocumentService documentService) {
        this.documentRepository = documentRepository;
        this.documentService = documentService;
    }

    @Async
    @Scheduled(fixedDelayString = "${app.submitIntervalMs}")
    public void run() {
        try {
            List<DocumentsEntity> drafts = documentRepository.findByStatusOrderByCreatedAtAsc(
                    DocumentStatus.DRAFT.toString(), PageRequest.of(0, batchSize)
            );
            logger.info("Найдено {} документов DRAFT для отправки на согласование", drafts.size());

            for (DocumentsEntity doc : drafts) {
                try {
                    DocumentSubmitOrApproveRecord record = new DocumentSubmitOrApproveRecord(doc.getId(), "systemSubmitWorker");
                    boolean success = documentService.submitDocument(record);
                    if (success) {
                        logger.info("Документ id {} успешно отправлен", doc.getId());
                    } else {
                        logger.warn("Не удалось обновить статус документа id {}", doc.getId());
                    }
                } catch (Exception e) {
                    logger.error("Ошибка при отправке документа id {}: {}", doc.getId(), e.getMessage());
                }
            }
            logger.info("Обработка DRAFT завершена");
        } catch (Exception e) {
            logger.error("Ошибка в SubmitWorker", e);
        }
    }
}
