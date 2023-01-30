package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Named left-to-right directed association of owner entity to referenced entity.
 * E.g. Participant #1 has an Alias for Location #3
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Alias {
    /**
     * Unique key for alias
     */
    private int id;

    /**
     * Owner entity represented by type & id
     */
    private OwnerEntityType ownerType;

    private int ownerId;

    /**
     * Name of association "owner to referenced entity"
     */
    private String alias;

    /**
     * Referenced entity represented by type & id
     */
    private ReferencedEntityType refType;

    private int refId;

    /**
     * Flag for primary alias among other aliases to referenced entity
     */
    private boolean prime;

    /**
     * Flag for active alias
     */
    private boolean active;


    /**
     * Audit Fields
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    private String lastModifiedBy;

    private boolean defaultCompany;

    /**
     * Flag for defaultLocation
     */
    private boolean defaultLocation;

    /**
     * Name of the locationName
     */
    private String locationName;
}

