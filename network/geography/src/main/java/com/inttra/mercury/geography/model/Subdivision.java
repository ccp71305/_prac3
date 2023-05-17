package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.geography.excel.Column;
import com.inttra.mercury.model.Aka;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Represents Subdivision in a Country
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Subdivision {

    @Column(index = 0, header = "SubdivisionId", columnWidth = 25)
    private int id;

    @Size(max = 256)
    @NotEmpty
    @Column(index = 1, header = "StandardName", columnWidth = 25)
    private String standardName;

    private String latitude;

    private String longitude;

    private List<GeographyIdentifier<SubdivisionIdentifierType>> identifiers;

    private List<Aka> aka;

    @Column(index = 2, header = "CountryReferenceId", columnWidth = 25)
    private int countryReference;

    @NotEmpty
    @Column(index = 3, header = "StatusCode", columnWidth = 25)
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date statusDateUtc;

    @Size(max = 35)
    private String statusBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 4, header = "CreatedDate", columnWidth = 25)
    private Date createdDateUtc;

    @Size(max = 35)
    @Column(index = 5, header = "CreatedBy", columnWidth = 25)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Column(index = 6, header = "LastModifiedDate", columnWidth = 25)
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    @Column(index = 7, header = "LastModifiedBy", columnWidth = 25)
    private String lastModifiedBy;

    private Long version;

    @Column(index = 8, header = "Identifiers", columnWidth = 25)
    protected String subdivisionIdentifiers;

    @Column(index = 9, header = "AlternameNames", columnWidth = 25)
    private String alternameNames;

    @Column(index = 10, header = "Action", columnWidth = 25)
    private String subdivisionAction = "Export";

    @JsonIgnore
    public String getISOAlpha2Code() {
        if(identifiers != null) {
            return identifiers.stream().filter(Objects::nonNull)
                    .filter(identifier -> SubdivisionIdentifierType.ISO3166_2.equals(identifier.getType()))
                    .map(identifier -> identifier.getValue())
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

}
