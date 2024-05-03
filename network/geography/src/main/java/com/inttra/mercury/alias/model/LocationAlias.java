package com.inttra.mercury.alias.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Named left-to-right directed association of owner entity to referenced entity.
 * E.g. Participant #1 has an Alias for Location #3
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class LocationAlias extends ComparableObject<LocationAlias> {

    public LocationAlias(OwnerEntityType ownerType, int ownerId, int refId, String alias, boolean prime, boolean active, boolean defaultLocation, String locationName) {
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.refId = refId;
        this.alias = alias;
        this.prime = prime;
        this.active = active;
        this.defaultLocation = defaultLocation;
        this.locationName = locationName;
    }

    /**
     * Unique key for alias
     */
    private int id;

    /**
     * Owner entity represented by type & id
     */
    @NotNull
    @CompareField(displayName = "Owner Type")
    private OwnerEntityType ownerType;

    @Min(1)
    private int ownerId;

    /**
     * Name of association "owner to referenced entity"
     */
    @Size(min = 1, max = 35)
    @NotEmpty
    @CompareField(displayName = "Alias")
    private String alias;

    @Min(1)
    private int refId;

    /**
     * Flag for primary alias among other aliases to referenced entity
     */
    @CompareField(displayName = "Default - O/B")
    private boolean prime;

    /**
     * Flag for active alias
     */
    private boolean active;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

    /**
     * Flag for defaultLocation
     */
    @CompareField(displayName = "Default  - Location")
    private boolean defaultLocation;

    /**
     * Name of the locationName
     */
    @CompareField(displayName = "Location Name")
    private String locationName;

    @CompareField(displayName = "Description")
    private String description;


    @Override
    public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, LocationAlias objectToCompare) throws IllegalAccessException {
        return getAuditTrails(inttraPrincipal, this, objectToCompare);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) throws IllegalAccessException {
        return getAuditTrails(inttraPrincipal, null, this);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) throws IllegalArgumentException {
        return getAuditTrails(inttraPrincipal, this, null);
    }

    @Override
    @JsonIgnore
    public String toString() {
        return String.format("Alias Value: %s, Def O/B: %s, Def Location: %s, Location Name: %s, Description: %s", Strings.nullToEmpty(this.alias), this.prime, this.defaultLocation, this.locationName == null ? "" : this.locationName,this.description);
    }
    private List<AuditTrail> getAuditTrails(InttraPrincipal inttraPrincipal, LocationAlias previousObject, LocationAlias newObject) {
        List<Field> diffList = compare(previousObject, newObject, LocationAlias.class);
        String entityId = String.valueOf(previousObject != null ? previousObject.getOwnerId() : newObject.getOwnerId());
        if(!diffList.isEmpty()) {
            return Collections.singletonList(AuditTrail.builder()
                    .type(LocationAlias.class)
                    .displayName("Location Alias")
                    .entityId(entityId)
                    .attributeName("Location Alias")
                    .previousValue(previousObject == null ? "" : previousObject.toString())
                    .newValue(newObject == null ? "" : newObject.toString())
                    .createdById(String.valueOf(inttraPrincipal.getId()))
                    .createdByName(inttraPrincipal.getName())
                    .createdDate(new Date())
                    .previousEntity(previousObject)
                    .build());
        }
        else {
            return Collections.emptyList();
        }
    }
    }
