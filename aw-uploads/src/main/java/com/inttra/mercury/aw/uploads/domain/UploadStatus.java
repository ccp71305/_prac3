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

    private Integer amountOfItems;
    private Integer amountOfSuccessfulItems;
    private Integer amountOfFailedItems;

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
            List<String> errors,
            Integer amountOfItems,
            Integer amountOfSuccessfulItems,
            Integer amountOfFailedItems) {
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
        this.amountOfItems = amountOfItems;
        this.amountOfSuccessfulItems = amountOfSuccessfulItems;
        this.amountOfFailedItems = amountOfFailedItems;
    }

    private UploadStatus() {
    }

    public void updateStatus(int amountOfItems, int amountOfSuccessfulItems,
                             int amountOfFailedItems, List<String> errors) {
        this.amountOfItems = amountOfItems;
        this.amountOfSuccessfulItems = amountOfSuccessfulItems;
        this.amountOfFailedItems = amountOfFailedItems;
        this.errors = errors;
        this.statusType = deriveStatusType(amountOfItems, amountOfSuccessfulItems, amountOfFailedItems);
    }

    private StatusType deriveStatusType(int amountOfItems, int amountOfSuccessfulItems, int amountOfFailedItems) {
        if (amountOfItems == amountOfSuccessfulItems) {
            return StatusType.SUCCESSFUL;
        } else if (amountOfFailedItems + amountOfSuccessfulItems >= amountOfItems) {
            return StatusType.FAILED;
        } else {
            return StatusType.PROCESSING;
        }
    }

    public void fillInErrors(TxErrorCollector txErrorCollector) {
        List<String> errors = txErrorCollector.collectErrorsFor(this);
        if (this.errors != null) {
            this.errors.addAll(errors);
        } else {
            this.errors = errors;
        }
    }

    public void markAsFailed(List<String> errors) {
        this.statusType = StatusType.FAILED;
        this.errors = checkNotNull(errors, "errors");
    }

    public void markAsTimedOut() {
        this.statusType = StatusType.TIMEOUT;
    }

    public void registerStatusCheckOccurred(LocalDateTime lastUpdateDateTime) {
        this.lastUpdateDateTime = checkNotNull(lastUpdateDateTime, "lastUpdateDateTime cannot be null");
    }
}
