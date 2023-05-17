package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.geography.excel.Column;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.search.Searchable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Geography implements Searchable {

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private static final Pattern WHITE_SPACE_CHARS = Pattern.compile("\\s");

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private static final Pattern BRACES_CHARS = Pattern.compile("[()]");

    @Column(index = 0, header = "LocationId", columnWidth = 25)
    private int locationId;

    @Column(index = 1, header = "StandardName", columnWidth = 25)
    private String locationName;

    private String subdivisionCode;

    private String subdivisionName;

    private int countryId;

    private Continent continent;

    private String countryCode;

    private String countryName;

    private String unLocode;

    private List<GeographyIdentifier<LocationIdentifierType>> identifiers;

    private List<LocationIdentifierAssociation> identifierAssociations;

    private List<Aka> aka;

    private List<LocationFunction> functions;

    private List<Geography> portsOfEquivalence;
    
    private Boolean customLocation;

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

    @JsonIgnore
    public String getSearchString() {
        String result = "|" + this.unLocode + "|" + this.locationName + "|" + this.countryName + "|" + this.subdivisionName;
        String resultString = result + "|" + WHITE_SPACE_CHARS.matcher(result).replaceAll("|");
        resultString = BRACES_CHARS.matcher(resultString).replaceAll("");

        if (this.aka != null && this.aka.size() > 0) {
            StringBuilder akaString = new StringBuilder();
            this.getAka().forEach(aka -> akaString.append("|" + aka.getValue()));
            resultString = resultString + akaString.toString();
        }

        return resultString.toUpperCase();
    }

}


