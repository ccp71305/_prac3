package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.geography.excel.Column;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Size;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CountryDetail {

    @Column(index = 0, header = "CountryId", columnWidth = 25)
    private int id;

    @Size(max = 256)
    @NotBlank
    @NotEmpty
    @Column(index = 1, header = "StandardName", columnWidth = 25)
    private String standardName;

    @NotBlank
    @NotEmpty
    @Column(index = 2, header = "Status", columnWidth = 25)
    protected String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 3, header = "CreatedDate", columnWidth = 25)
    protected Date createdDateUtc;

    @Size(max = 35)
    @Column(index = 4, header = "CreatedBy", columnWidth = 25)
    protected String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 5, header = "LastModifiedDate", columnWidth = 25)
    protected Date lastModifiedDateUtc;

    @Size(max = 35)
    @Column(index = 6, header = "LastModifiedBy", columnWidth = 25)
    protected String lastModifiedBy;

    @Column(index = 7, header = "Identifiers", columnWidth = 25)
    protected String countryIdentifiers;

    @Column(index = 8, header = "AlternameNames", columnWidth = 25)
    private String alternameNames;

    @Column(index = 9, header = "Action", columnWidth = 25)
    private String countryAction = "Export";

}
