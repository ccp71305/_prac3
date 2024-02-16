package com.inttra.mercury.oceanschedules.client.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * This class defines the identifiers that can be used with a Geography class
 * Each identifier can have a type. Currently the type of identifier is limited to a UNLocation code
 * Possible geography identifier types should be defined in LocationIdentifierType enum
 *
 * @param <T> - Defines the type of identifier. Preferably defined in LocationIdentifierType.
 */
@Data
public class GeographyIdentifier<T extends Enum<T>> implements Serializable {

    private int id;

    private T type;

    private String value;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date effectiveFromUtc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date effectiveUntilUtc;

    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date statusDateUtc;

    @Size(max = 35)
    private String statusBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

}
