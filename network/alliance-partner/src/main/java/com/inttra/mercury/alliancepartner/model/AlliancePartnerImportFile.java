package com.inttra.mercury.alliancepartner.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.compress.utils.FileNameUtils;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AlliancePartnerImportFile {

    private static final long MAX_UPLOAD_FILE_SIZE_BYTES = 20 * 1024 * 1024L;
    private static final String ALLOWED_EXTENSION = "xlsx";

    private Integer fileId;
    private AlliancePartnerEntityType entityType;
    private String fileName;
    private String fileDisplayName;
    private String fileS3Path;
    private String importUser;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date importDate;

    private AlliancePartnerImportFileStatus status;

    public void validate(long fileSizeInBytes) {
        if (fileSizeInBytes > MAX_UPLOAD_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File size must be less than 20MB");
        }
        if (!ALLOWED_EXTENSION.equalsIgnoreCase(FileNameUtils.getExtension(fileName))) {
            throw new IllegalArgumentException("Invalid file extension. Only .xlsx files are allowed");
        }
    }
}
