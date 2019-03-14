package com.inttra.mercury.aw.uploads.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.aw.uploads.application.status.TxErrorCollector;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantSpecific;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public final class UploadStatus implements TenantSpecific {
    private String fileName;
    private String dataApplication;
    private String type;
    private String uploadTrackingId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private LocalDateTime uploadDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private LocalDateTime lastUpdateDateTime;
    private int globalParticipantId;
    private String uploadedBy;

    @JsonIgnore
    private Integer version;
    private StatusType statusType;
    private List<String> errors;

    // TODO amountOfItems (double check if we don't already have it)
    // TODO amountOfSuccessfulItems
    // TODO amountOfFailedItems

    public UploadStatus(
            String fileName,
            String dataApplication,
            String type,
            String uploadTrackingId,
            LocalDateTime uploadDate,
            LocalDateTime lastUpdateDateTime,
            int globalParticipantId,
            String uploadedBy,
            StatusType uploadStatusType,
            Integer version,
            List<String> errors) {
        checkArgument(StringUtils.isNotBlank(fileName), "fileName cannot be blank");
        checkArgument(StringUtils.isNotBlank(dataApplication), "dataApplication cannot be blank");
        checkArgument(StringUtils.isNotBlank(type), "type cannot be blank");
        checkArgument(StringUtils.isNotBlank(uploadTrackingId), "uploadTrackingId cannot be blank");
        checkNotNull(uploadDate, "uploadDate cannot be null");
        checkArgument(StringUtils.isNotBlank(uploadedBy), "uploadedBy cannot be blank");
        checkNotNull(uploadStatusType, "uploadStatusType cannot be null");
        checkNotNull(errors, "errors cannot be null");

        this.fileName = fileName;
        this.version = version;
        this.dataApplication = dataApplication;
        this.type = type;
        this.uploadTrackingId = uploadTrackingId;
        this.uploadDate = uploadDate;
        this.lastUpdateDateTime = lastUpdateDateTime;
        this.globalParticipantId = globalParticipantId;
        this.uploadedBy = uploadedBy;
        this.statusType = uploadStatusType;
        this.errors = errors;
    }

    private UploadStatus() {
    }

    public void markSuccessful() {
        this.statusType = StatusType.SUCCESSFUL;
    }

    public void markFailed(TxErrorCollector txErrorCollector) {
        this.errors = txErrorCollector.collectErrorsFor(this);
        this.statusType = StatusType.FAILED;
    }

    public void markFailed(List<String> errors) {
        this.errors = checkNotNull(errors, "errors cannot be null");
        this.statusType = StatusType.FAILED;
    }

    public void markTimeout() {
        this.statusType = StatusType.TIMEOUT;
    }

    public void registerStatusCheckOccurred(LocalDateTime lastUpdateDateTime) {
        this.lastUpdateDateTime = checkNotNull(lastUpdateDateTime, "lastUpdateDateTime cannot be null");
    }
}
