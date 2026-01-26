package com.inttra.mercury.eblproviders.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Model class representing an Electronic Bill of Lading (eBL) Provider.
 * This class maps to the EBLProvider database table and contains provider
 * information
 * such as name, code, active status, and audit timestamps.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EBLProvider extends ComparableObject<EBLProvider> {

    /**
     * Unique identifier for the eBL provider
     */
    private Long id;

    /**
     * Display name of the eBL provider (e.g., "WaveBL", "IQAX")
     */
    @NotBlank(message = "EBL provider name cannot be blank")
    @Size(max = 128, message = "EBL provider name cannot exceed 128 characters")
    @CompareField(displayName = "eBL Provider Name")
    private String name;

    /**
     * Unique code identifier for the eBL provider (e.g., "WL", "IQ")
     */
    @NotBlank(message = "EBL provider code cannot be blank")
    @Size(max = 64, message = "EBL provider code cannot exceed 64 characters")
    @CompareField(displayName = "eBL Provider Code")
    private String code;

    /**
     * DCSA code for the eBL provider (nullable, new field)
     */
    @NotBlank(message = "EBL provider DCSA code cannot be blank")
    @Size(max = 64, message = "DCSA code cannot exceed 64 characters")
    @CompareField(displayName = "DCSA Code")
    private String dcsaCode;

    /**
     * Indicates if this eBL provider is currently active
     */
    @CompareField(displayName = "Active")
    private Boolean active;

    /**
     * Timestamp when the record was created
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private Date created;

    /**
     * User who created the record (nullable)
     */
    @Size(max = 128, message = "CreatedBy cannot exceed 128 characters")
    private String createdBy;

    /**
     * Timestamp when the record was last modified
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private Date lastModified;

    /**
     * User who last modified the record (nullable)
     */
    @Size(max = 128, message = "UpdatedBy cannot exceed 128 characters")
    private String updatedBy;

    @Override
    public String toString() {
        return String.format("id: %s, name: %s, code: %s, dcsaCode: %s, active: %s, createdBy: %s, updatedBy: %s",
                this.id == null ? "" : this.id.toString(),
                this.name == null ? "" : this.name,
                this.code == null ? "" : this.code,
                this.dcsaCode == null ? "" : this.dcsaCode,
                this.active == null ? "" : this.active.toString(),
                this.createdBy == null ? "" : this.createdBy,
                this.updatedBy == null ? "" : this.updatedBy);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, EBLProvider objectToCompare)
            throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, this, objectToCompare);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, null, this);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, this, null);
    }

    public List<AuditTrail> getAuditTrails(InttraPrincipal inttraPrincipal, EBLProvider previousObject,
            EBLProvider newObject) {
        List<Field> diffList = compare(previousObject, newObject, EBLProvider.class);
        String entityId = String.valueOf(previousObject != null ? previousObject.getId() : newObject.getId());
        if (!diffList.isEmpty()) {
            return Collections.singletonList(AuditTrail.builder()
                    .type(EBLProvider.class)
                    .displayName("EBL Provider")
                    .entityId(entityId)
                    .attributeName("EBL Provider")
                    .previousValue(previousObject == null ? "" : previousObject.toString())
                    .newValue(newObject == null ? "" : newObject.toString())
                    .createdById(String.valueOf(inttraPrincipal.getId()))
                    .createdByName(inttraPrincipal.getName())
                    .createdDate(new Date())
                    .previousEntity(previousObject == null ? new EBLProvider() : previousObject)
                    .build());
        } else {
            return Collections.emptyList();
        }
    }

}