package ru.starovoitov.docsservice.specification;

import org.springframework.data.jpa.domain.Specification;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;

import java.time.LocalDate;

public class DocumentSpecifications {

    public static Specification<DocumentsEntity> hasStatus(String status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<DocumentsEntity> hasAuthor(String author) {
        return (root, query, cb) -> author == null ? null : cb.equal(root.get("author"), author);
    }

    public static Specification<DocumentsEntity> dateCreatedBetween(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null && end == null) {
                return null;
            }
            if (start != null && end != null) {
                return cb.between(root.get("createdAt"), start, end);
            }
            if (start != null) {
                return cb.greaterThanOrEqualTo(root.get("createdAt"), start);
            }
            if (end != null) {
                return cb.lessThanOrEqualTo(root.get("createdAt"), end);
            }
            return null;
        };
    }
}
