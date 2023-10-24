package com.inttra.mercury.alias.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Date;

/**
 * Named left-to-right directed association of owner entity to referenced entity.
 * E.g. Participant #1 has an Alias for Location #3
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocationAlias {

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
    private OwnerEntityType ownerType;

    @Min(1)
    private int ownerId;

    /**
     * Name of association "owner to referenced entity"
     */
    @Size(min = 1, max = 35)
    @NotEmpty
    private String alias;

    @Min(1)
    private int refId;

    /**
     * Flag for primary alias among other aliases to referenced entity
     */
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
    private boolean defaultLocation;

    /**
     * Name of the locationName
     */
    private String locationName;

    private String description;
}
