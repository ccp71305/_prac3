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
public class CountryDetail {

    @Column(index = 0, header = "CountryId", columnWidth = 15)
    private int id;

    @Size(max = 256)
    @Column(index = 1, header = "StandardName", columnWidth = 40)
    private String standardName;

    @Column(index = 2, header = "Status", columnWidth = 10)
    protected String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 3, header = "CreatedDate", columnWidth = 24)
    protected Date createdDate;

    @Size(max = 35)
    @Column(index = 4, header = "CreatedBy", columnWidth = 15)
    protected String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 5, header = "LastModifiedDate", columnWidth = 24)
    protected Date lastModifiedDate;

    @Size(max = 35)
    @Column(index = 6, header = "LastModifiedBy", columnWidth = 15)
    protected String lastModifiedBy;

    @Column(index = 7, header = "Identifiers", columnWidth = 50)
    protected String identifiers;

    @Column(index = 8, header = "AlternameNames", columnWidth = 20)
    private String alternameNames;

    @NotNull
    @Column(index = 9, header = "Action", columnWidth = 10)
    protected String action = String.valueOf(GeographyActionType.EXPORT);
}
