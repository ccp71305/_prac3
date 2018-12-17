package com.inttra.mercury.aw.uploads.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Preconditions;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantSpecific;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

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

    public UploadStatus(
            String fileName,
            String dataApplication,
            String type,
            String uploadTrackingId,
            LocalDateTime uploadDate,
            int globalParticipantId,
            String uploadedBy,
            StatusType uploadStatusType,
            Integer version,
            List<String> errors) {
        Preconditions.checkArgument(StringUtils.isNotBlank(fileName), "fileName cannot be blank");
        Preconditions.checkArgument(StringUtils.isNotBlank(dataApplication), "dataApplication cannot be blank");
        Preconditions.checkArgument(StringUtils.isNotBlank(type), "type cannot be blank");
        Preconditions.checkArgument(StringUtils.isNotBlank(uploadTrackingId), "uploadTrackingId cannot be blank");
        Preconditions.checkNotNull(uploadDate, "uploadDate cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(uploadedBy), "uploadedBy cannot be blank");
        Preconditions.checkNotNull(uploadStatusType, "uploadStatusType cannot be null");
        Preconditions.checkNotNull(errors, "errors cannot be null");

        this.fileName = fileName;
        this.version = version;
        this.dataApplication = dataApplication;
        this.type = type;
        this.uploadTrackingId = uploadTrackingId;
        this.uploadDate = uploadDate;
        this.lastUpdateDateTime = uploadDate;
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

    public void markFailed(List<String> errors) {
        this.statusType = StatusType.FAILED;
        this.errors = errors;
    }

    public void markTimeout() {
        this.statusType = StatusType.TIMEOUT;
    }

    public void registerStatusCheck(LocalDateTime lastUpdateDateTime) {
        this.lastUpdateDateTime = lastUpdateDateTime;
    }
}
