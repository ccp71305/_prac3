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
public class CountryDetail {

    @Column(index = 0, header = "CountryId", columnWidth = 15)
    private String countryId;

    @Size(max = 256)
    @Column(index = 1, header = "StandardName", columnWidth = 40)
    private String standardName;

    @Column(index = 2, header = "Status", columnWidth = 10)
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 3, header = "CreatedDate", columnWidth = 24)
    private Date createdDate;

    @Size(max = 35)
    @Column(index = 4, header = "CreatedBy", columnWidth = 15)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 5, header = "LastModifiedDate", columnWidth = 24)
    private Date lastModifiedDate;

    @Size(max = 35)
    @Column(index = 6, header = "LastModifiedBy", columnWidth = 15)
    private String lastModifiedBy;

    @Column(index = 7, header = "Identifiers", columnWidth = 50)
    private String identifiers;

    @Column(index = 8, header = "AlternateNames", columnWidth = 20)
    private String alternateNames;

    @NotNull
    @Column(index = 9, header = "Action", columnWidth = 10)
    private GeographyActionType action;

    @Column(index = 10, header = "ImportStatus", columnWidth = 15)
    private GeographyImportStatus importStatus;

    @Column(index = 11, header = "ImportStatusReason", columnWidth = 15)
    private String importStatusReason;

    @Size(max = 512)
    @Column(index = 12, header = "Comment1", columnWidth = 15)
    private String comment1;

    @Size(max = 512)
    @Column(index = 13, header = "Comment2", columnWidth = 15)
    private String comment2;

    @Size(max = 512)
    @Column(index = 14, header = "Comment3", columnWidth = 15)
    private String comment3;

    @Size(max = 512)
    @Column(index = 15, header = "Comment4", columnWidth = 15)
    private String comment4;

    @Size(max = 512)
    @Column(index = 16, header = "Comment5", columnWidth = 15)
    private String comment5;
}
