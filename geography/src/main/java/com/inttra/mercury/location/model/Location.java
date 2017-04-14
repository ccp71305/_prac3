package com.inttra.mercury.location.model;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;


/**
 * Represents a Location in a Subdivision of a Country
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Location {

    /**
     * id - Unique Identifier of the Location
     */
    private String id;

    @Size(max = 256)
    private String standardName;

    private Double latitude;

    private Double longitude;

    private List<Identifier<LocationIdentifierType>> identifiers;

    private List<Aka> aka;

    private List<LocationFunction> functions;

    private String countryReference;

    private String subdivisionReference;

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

    private Long version;

}
