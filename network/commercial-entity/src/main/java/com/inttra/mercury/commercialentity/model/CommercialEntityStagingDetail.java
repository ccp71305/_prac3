package com.inttra.mercury.commercialentity.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Represents one staged Commercial Entity group (identified by CE_Row_ID) from an import file.
 * Backed by the shared EntityPartnerStagingDetails table (entityType = CommercialEntity).
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CommercialEntityStagingDetail {

    /** Auto-generated primary key. */
    private Integer id;

    /** FK to EntityPartnerImportFile.id */
    private Integer fileId;

    private EntityPartnerType entityType;

    /** CE-001, CE-002 … as read from col 0 of the Excel. */
    private String ceRowId;

    /** The assembled CommercialEntity (serialised to JSON for storage). */
    private CommercialEntity commercialEntity;

    /**
     * DB ID of the created/updated CommercialEntity once successfully applied.
     * Null until import succeeds.
     */
    private Integer commercialEntityId;

    private CommercialEntityImportStatus importStatus;

    private String importStatusReason;

    /** Original uploaded file name. */
    private String fileName;

    /** S3 object key of the uploaded file. */
    private String importFileLocation;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;
}





