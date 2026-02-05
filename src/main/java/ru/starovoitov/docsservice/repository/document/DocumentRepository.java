package ru.starovoitov.docsservice.repository.document;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<DocumentsEntity, Long>, JpaSpecificationExecutor<DocumentsEntity> {

    Page<DocumentsEntity> findAllByIdIn(List<Long> ids, Pageable pageable);

    List<DocumentsEntity> findByStatusOrderByCreatedAtAsc(String status, Pageable pageable);

//    @Lock(LockModeType.PESSIMISTIC_WRITE)
//    @Query("select d from DocumentsEntity d where d.id = :id")
//    Optional<DocumentsEntity> findByIdForUpdate(@Param("id") Long id);

}
