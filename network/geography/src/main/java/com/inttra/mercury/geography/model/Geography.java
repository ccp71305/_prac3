package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class Geography {

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private static final Pattern p = Pattern.compile("\\s");

    private int locationId;

    private String locationName;

    private String subdivisionName;

    private String countryName;

    private String unLocode;

    private List<GeographyIdentifier<LocationIdentifierType>> identifiers;

    public String searchString() {
        String result = "|" + this.unLocode + "|" + this.locationName + "|" + this.countryName + "|" + this.subdivisionName;
        String resultString = result + "|" + p.matcher(result).replaceAll("|");
        return resultString;
    }

}


