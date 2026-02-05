package ru.starovoitov.docsservice.repository.registry;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.starovoitov.docsservice.model.registry.ApprovalsRegistryEntity;

import java.util.Optional;

@Repository
public interface ApprovalRegistryRepository extends JpaRepository<ApprovalsRegistryEntity, Long> {
//    @Query("SELECT a FROM ApprovalRegistryEntity a WHERE a.documentsByDocumentId.id = :docId")
//    List<ApprovalRegistryEntity> findByDocumentId(@Param("docId") Long docId);
    Optional<ApprovalsRegistryEntity> findByDocumentId(Long documentId);
}
