package com.inttra.mercury.aliases.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

/**
 * Named left-to-right directed association of owner entity to referenced entity.
 * E.g. Participant #1 has an Alias for Location #3
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Alias {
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
    @Size(min=1, max = 35)
    @NotEmpty
    private String alias;

    /**
     * Referenced entity represented by type & id
     */
    @NotNull
    private ReferencedEntityType refType;

    @Min(1)
    private int refId;

    /**
     * Flag for primary alias among other aliases to referenced entity
     */
    private boolean primary;

    /**
     * Flag for active alias
     */
    private boolean active;


    /**
     * Audit Fields
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;
}
