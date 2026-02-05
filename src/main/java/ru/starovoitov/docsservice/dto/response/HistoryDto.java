package ru.starovoitov.docsservice.dto.response;

import java.time.LocalDateTime;

public class HistoryDto {
    private long id;
    private String performedBy;
    private LocalDateTime actionDate;
    private String oldAction;
    private String newAction;
    private String comment;


    public HistoryDto() {}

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


}
