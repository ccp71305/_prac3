package com.inttra.mercury.country.model;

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
 * Represents Country Data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Country {

    /**
     * id - Unique Identifier of the Country
     */
    private String id;

    /**
     * standardName - Standard Name of the Country
     */
    @Size(max = 256)
    private String standardName;

    private Double latitude;

    private Double longitude;

    private List<Identifier<CountryIdentifierType>> identifiers;

    private List<Aka> aka;

    protected String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Date statusDateUtc;

    @Size(max = 35)
    protected String statusBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Date createdDateUtc;

    @Size(max = 35)
    protected String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Date lastModifiedDateUtc;

    @Size(max = 35)
    protected String lastModifiedBy;

    private Long version;

}
