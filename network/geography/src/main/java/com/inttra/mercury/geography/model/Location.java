package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.model.Aka;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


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
    private int id;

    @Size(max = 256)
    @NotEmpty
    private String standardName;

    private String latitude;

    private String longitude;

    private List<GeographyIdentifier<LocationIdentifierType>> identifiers;

    private List<Aka> aka;

    private List<LocationFunction> functions;

    private int countryReference;

    private Integer subdivisionReference;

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


    public static LocationBuilder buildWithGeographyStagingDetail(GeographyStagingDetail detail) {
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = detail.getIdentifiers().stream()
                                                                                    .map(stgIdentifier -> stgIdentifier.getLocationIdentifier((GeographyType.Location)))
                                                                                    .filter(Optional::isPresent)
                                                                                    .map(Optional::get)
                                                                                    .collect(Collectors.toList());
        List<Aka> aka = detail.getAlternateNames().stream()
                                                    .map(str -> Aka.builder().value(str).build())
                                                    .collect(Collectors.toList());
        List<LocationFunction> functions = detail.getFunctionCodes().stream()
                                                .map(code -> LocationFunction.builder()
                                                        .locationReferenceId(detail.getLocationId())
                                                        .functionCode(code.getCode()).build())
                                                .collect(Collectors.toList());
        return Location.builder()
                .id(detail.getLocationId())
                .countryReference(detail.getCountryId())
                .subdivisionReference(detail.getSubdivisionId())
                .standardName(detail.getStandardName())
                .status(detail.getStatus())
                .identifiers(identifiers)
                .aka(aka)
                .functions(functions)
                .createdBy(detail.getCreatedBy())
                .createdDateUtc(detail.getCreatedDate())
                .lastModifiedBy(detail.getLastModifiedBy())
                .lastModifiedDateUtc(detail.getLastModifiedDate());
    }
}
