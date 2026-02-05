package ru.starovoitov.docsservice.repository.document;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;
import ru.starovoitov.docsservice.model.document.HistoryEntity;

import java.util.List;

@Repository
public interface HistoryRepository extends JpaRepository<HistoryEntity, Long> {
    List<HistoryEntity> findByDocumentOrderByPerformedByDesc(DocumentsEntity document);
}
