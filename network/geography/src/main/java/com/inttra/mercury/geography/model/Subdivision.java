package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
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

    private int id;

    @Size(max = 256)
    @NotEmpty
    private String standardName;

    private String latitude;

    private String longitude;

    private List<GeographyIdentifier<SubdivisionIdentifierType>> identifiers;

    private List<Aka> aka;

    private int countryReference;

    @NotEmpty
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
