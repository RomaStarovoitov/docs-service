package ru.starovoitov.docsservice.model.document;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "history", schema = "public", catalog = "documents_db")
public class HistoryEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id", nullable = false)
    private long id;
    @Basic
    @Column(name = "performed_by", nullable = true, length = 100)
    private String performedBy;
    @Basic
    @Column(name = "action_date", nullable = true)
    private LocalDateTime actionDate;
    @Basic
    @Column(name = "old_action", nullable = true, length = 10)
    private String oldAction;
    @Basic
    @Column(name = "new_action", nullable = true, length = 10)
    private String newAction;
    @Basic
    @Column(name = "comment", nullable = true, length = -1)
    private String comment;
    @ManyToOne
    @JoinColumn(name = "document_id", referencedColumnName = "id")
    private DocumentsEntity document;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getActionDate() {
        return actionDate;
    }

    public void setActionDate(LocalDateTime actionDate) {
        this.actionDate = actionDate;
    }

    public String getOldAction() {
        return oldAction;
    }

    public void setOldAction(String oldAction) {
        this.oldAction = oldAction;
    }

    public String getNewAction() {
        return newAction;
    }

    public void setNewAction(String newAction) {
        this.newAction = newAction;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        HistoryEntity that = (HistoryEntity) object;
        return id == that.id && Objects.equals(performedBy, that.performedBy) && Objects.equals(actionDate, that.actionDate) && Objects.equals(oldAction, that.oldAction) && Objects.equals(newAction, that.newAction) && Objects.equals(comment, that.comment);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, performedBy, actionDate, oldAction, newAction, comment);
    }

    public DocumentsEntity getDocument() {
        return document;
    }

    public void setDocument(DocumentsEntity document) {
        this.document = document;
    }
}
