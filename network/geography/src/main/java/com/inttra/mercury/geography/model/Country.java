package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.search.Searchable;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Represents Country Data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Country implements Searchable {

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private static final Pattern WHITE_SPACE_CHARS = Pattern.compile("\\s");

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private static final Pattern BRACES_CHARS = Pattern.compile("[()]");

    /**
     * id - Unique Identifier of the Country
     */
    private int id;

    /**
     * standardName - Standard Name of the Country
     */
    @Size(max = 256)
    @NotBlank
    @NotEmpty
    private String standardName;

    private String latitude;

    private String longitude;

    private List<GeographyIdentifier<CountryIdentifierType>> identifiers;

    private List<Aka> aka;

    @NotBlank
    @NotEmpty
    protected String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Date statusDateUtc;

    @Size(max = 35)
    protected String statusBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Date createdDateUtc;

    @Size(max = 35)
    protected String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Date lastModifiedDateUtc;

    @Size(max = 35)
    protected String lastModifiedBy;

    private Long version;

    @JsonIgnore
    public String getSearchString() {
        StringBuilder resultString = new StringBuilder();
        // Add standardName to the search string
        resultString.append(formatWithWhitespaceVariants(this.standardName));

        // Add aka values
        if (this.aka != null && !this.aka.isEmpty()) {
            for (Aka aka : this.getAka()) {
                resultString.append(formatWithWhitespaceVariants(aka.getValue()));
            }
        }

        // Add identifier values
        if (this.identifiers != null && !this.identifiers.isEmpty()) {
            for (GeographyIdentifier<CountryIdentifierType> identifier : this.getIdentifiers()) {
                resultString.append(formatWithWhitespaceVariants(identifier.getValue()));
            }
        }

        // Remove any braces from the result and convert to upper case for consistency
        return BRACES_CHARS.matcher(resultString).replaceAll("").toUpperCase();
    }

    /**
     * Helper method to format a value with both its original and whitespace-replaced variant (if different).
     */
    private static String formatWithWhitespaceVariants(String value) {
        if (value == null){
            return "";
        }
        String replaced = WHITE_SPACE_CHARS.matcher(value).replaceAll("|");
        return !value.equals(replaced) ? "|" + value + "|" + replaced : "|" + value;
    }

    @JsonIgnore
    public String getISOAlpha2Code() {
        if(identifiers != null) {
            return identifiers.stream().filter(Objects::nonNull)
                    .filter(identifier -> CountryIdentifierType.ISOAlpha2.equals(identifier.getType()))
                    .map(identifier -> identifier.getValue())
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    @JsonIgnore
    public static CountryBuilder builderByName(@Size(max = 256, min = 1) String standardName) {
        return new CountryBuilder().standardName(standardName);
    }

    @JsonIgnore
    public static CountryBuilder builderByIdentifier(@NotNull GeographyIdentifier<CountryIdentifierType> countryIdentifier) {
        return new CountryBuilder().identifiers(Collections.singletonList(countryIdentifier));
    }
}
