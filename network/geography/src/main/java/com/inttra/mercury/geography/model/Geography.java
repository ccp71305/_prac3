package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.search.Searchable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    private int locationId;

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


