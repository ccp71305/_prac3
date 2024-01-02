package com.inttra.mercury.manage.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.excel.impl.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocationDetail {

    @Column(index = 0, header = "LocationId", columnWidth = 15)
    private String locationId;

    @Column(index = 1, header = "StandardName", columnWidth = 40)
    private String standardName;

    @Column(index = 2, header = "CountryReferenceId", columnWidth = 20)
    private String countryReferenceId;

    @Column(index = 3, header = "SubdivisionReferenceId", columnWidth = 20)
    private String subdivisionReferenceId;

    @Column(index = 4, header = "Status", columnWidth = 10)
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 5, header = "CreatedDate", columnWidth = 24)
    private Date createdDate;

    @Column(index = 6, header = "CreatedBy", columnWidth = 15)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 7, header = "LastModifiedDate", columnWidth = 24)
    private Date lastModifiedDate;

    @Size(max = 35)
    @Column(index = 8, header = "LastModifiedBy", columnWidth = 15)
    private String lastModifiedBy;

    @Column(index = 9, header = "Identifiers", columnWidth = 50)
    private String identifiers;

    @Column(index = 10, header = "AlternateNames", columnWidth = 20)
    private String alternateNames;

    @Column(index = 11, header = "FunctionCodes", columnWidth = 50)
    private String functionCodes;

    @NotNull
    @Column(index = 12, header = "Action", columnWidth = 10)
    private GeographyActionType action;


    @Column(index = 13, header = "ImportStatus", columnWidth = 15)
    private GeographyImportStatus importStatus;

    @Column(index = 14, header = "ImportStatusReason", columnWidth = 15)
    private String importStatusReason;

    @Size(max = 512)
    @Column(index = 15, header = "Comment1", columnWidth = 15)
    private String comment1;

    @Size(max = 512)
    @Column(index = 16, header = "Comment2", columnWidth = 15)
    private String comment2;

    @Size(max = 512)
    @Column(index = 17, header = "Comment3", columnWidth = 15)
    private String comment3;

    @Size(max = 512)
    @Column(index = 18, header = "Comment4", columnWidth = 15)
    private String comment4;

    @Size(max = 512)
    @Column(index = 19, header = "Comment5", columnWidth = 15)
    private String comment5;
}
