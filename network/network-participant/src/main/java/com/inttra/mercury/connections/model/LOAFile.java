package com.inttra.mercury.connections.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LOAFile extends FieldIdentifier<LOAFile> {
    private int id;

    @JsonIgnore
    private byte[] file;

    private String fileName;

    private String loaStatus; // Only meant for Display purposes.

    private Double fileSize; // in KB

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    @JsonProperty(value = "fileSize")
    private Double getFileSize() {
        if(file != null) {
            return file.length / 1024D;
        }
        return fileSize;
    }

    @Override
    protected String getFieldName() {
        return "loa";
    }

    @Override
    protected String getDisplayName() {
        return "LOA Details";
    }

    @Override
    protected boolean hasSameIdentifier(LOAFile fieldToCompare) {
        if(fieldToCompare != null && fieldToCompare.id > 0) {
            return this.id == fieldToCompare.getId();
        }
        return false;
    }

    public String getLoaStatus() {
        return (this.id > 0) ? "UPLOADED" : "NOT REQUIRED";
    }

    @Override
    @JsonIgnore
    public String toString() {
        return String.format("LOA FileName: %s, Filesize: %s", Strings.nullToEmpty(this.fileName), this.getFileSize());
    }
}
