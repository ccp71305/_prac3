package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.geography.excel.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocationDetail {

    @Column(index = 0, header = "LocationId", columnWidth = 25)
    private int locationId;

    @Column(index = 1, header = "StandardName", columnWidth = 25)
    private String locationName;

    @Column(index = 2, header = "CountryReferenceId", columnWidth = 25)
    protected int countryReference;

    @Column(index = 3, header = "SubdivisionReferenceId", columnWidth = 25)
    protected int subdivisionReference;

    @Column(index = 4, header = "StatusCode", columnWidth = 25)
    protected String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 5, header = "CreatedDate", columnWidth = 25)
    protected Date createdDateUtc;

    @Column(index = 6, header = "CreatedBy", columnWidth = 25)
    protected String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 7, header = "LastModifiedDate", columnWidth = 25)
    protected Date lastModifiedDateUtc;

    @Size(max = 35)
    @Column(index = 8, header = "LastModifiedBy", columnWidth = 25)
    protected String lastModifiedBy;

    @Column(index = 9, header = "Identifiers", columnWidth = 25)
    protected String locationIdentifiers;

    @Column(index = 10, header = "AlternameNames", columnWidth = 25)
    protected String alternameNames;

    @Column(index = 11, header = "Action", columnWidth = 25)
    protected String locationAction = "Export";

}
