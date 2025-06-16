package com.inttra.mercury.webbl.model;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.webbl.util.DocumentStatusSerializer;
import lombok.Getter;

@JsonSerialize(using = DocumentStatusSerializer.class)
public enum DocumentStatus {
    NEW(1, DocumentStatusType.DRAFT),
    PENDING(2, DocumentStatusType.DRAFT),
    REVISED(3, DocumentStatusType.DRAFT),
    APPROVED(4, DocumentStatusType.DRAFT),
    FINAL(5, DocumentStatusType.FINAL),
    ARCHIVED(6, DocumentStatusType.FINAL),
    EXPIRED(7, DocumentStatusType.NA),
    RECALLED(8, DocumentStatusType.NA);

    @Getter
    private final int type;
    private final DocumentStatusType documentStatusType;

    DocumentStatus(int i, DocumentStatusType documentStatusType) {
        this.type = i;
        this.documentStatusType = documentStatusType;
    }

    public static DocumentStatus getByType(int type) {
        for (DocumentStatus documentStatus : DocumentStatus.values()) {
            if (documentStatus.getType() == type) {
                return documentStatus;
            }
        }
        return null;
    }

    public static DocumentStatus getByDocumentStatusType(String type) {
        if (type != null) {
            for (DocumentStatus documentStatus : DocumentStatus.values()) {
                if (documentStatus.documentStatusType.name().equals(type)) {
                    return documentStatus;
                }
            }
        }

        return null;
    }
}
