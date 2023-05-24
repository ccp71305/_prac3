package com.inttra.mercury.manage.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.geography.model.GeographyActionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubdivisionDetail {

    @Column(index = 0, header = "SubdivisionId", columnWidth = 15)
    private int id;

    @Size(max = 256)
    @Column(index = 1, header = "StandardName", columnWidth = 40)
    private String standardName;

    @Column(index = 2, header = "CountryReferenceId", columnWidth = 20)
    private int countryReferenceId;

    @Column(index = 3, header = "Status", columnWidth = 10)
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 4, header = "CreatedDate", columnWidth = 24)
    private Date createdDate;

    @Size(max = 35)
    @Column(index = 5, header = "CreatedBy", columnWidth = 15)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 6, header = "LastModifiedDate", columnWidth = 24)
    private Date lastModifiedDate;

    @Size(max = 35)
    @Column(index = 7, header = "LastModifiedBy", columnWidth = 15)
    private String lastModifiedBy;

    @Column(index = 8, header = "Identifiers", columnWidth = 50)
    protected String identifiers;

    @Column(index = 9, header = "AlternameNames", columnWidth = 20)
    private String alternameNames;

    @NotNull
    @Column(index = 10, header = "Action", columnWidth = 10)
    protected String action = String.valueOf(GeographyActionType.EXPORT);
}
