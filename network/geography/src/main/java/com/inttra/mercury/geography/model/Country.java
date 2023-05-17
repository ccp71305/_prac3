package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.geography.excel.Column;
import com.inttra.mercury.geography.excel.GroupHeader;
import com.inttra.mercury.geography.excel.GroupHeaders;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.search.Searchable;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Size;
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
    @Column(index = 0, header = "CountryId", columnWidth = 25)
    private int id;

    /**
     * standardName - Standard Name of the Country
     */
    @Size(max = 256)
    @NotBlank
    @NotEmpty
    @Column(index = 1, header = "StandardName", columnWidth = 25)
    private String standardName;

    private String latitude;

    private String longitude;

    private List<GeographyIdentifier<CountryIdentifierType>> identifiers;

    private List<Aka> aka;

    @NotBlank
    @NotEmpty
    @Column(index = 2, header = "Status", columnWidth = 25)
    protected String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Date statusDateUtc;

    @Size(max = 35)
    protected String statusBy;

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

    private Long version;

    @Column(index = 7, header = "Identifiers", columnWidth = 25)
    protected String countryIdentifiers;

    @Column(index = 8, header = "AlternameNames", columnWidth = 25)
    private String alternameNames;

    @Column(index = 9, header = "Action", columnWidth = 25)
    private String countryAction = "Export";

    @JsonIgnore
    public String getSearchString() {
        String result = "|" + this.standardName;
        String resultString = result + "|" + WHITE_SPACE_CHARS.matcher(result).replaceAll("|");

        if (this.aka != null && this.aka.size() > 0) {
            StringBuilder akaString = new StringBuilder();
            this.getAka().forEach(aka -> akaString.append("|" + aka.getValue()));
            resultString = resultString + "|" + WHITE_SPACE_CHARS.matcher(akaString.toString()).replaceAll("|");
        }

        if (this.identifiers != null && this.identifiers.size() > 0) {
            StringBuilder identifierString = new StringBuilder();
            this.getIdentifiers().forEach(identifier -> identifierString.append("|" + identifier.getValue()));
            resultString = resultString + "|" + WHITE_SPACE_CHARS.matcher(identifierString.toString()).replaceAll("|");
        }

        resultString = BRACES_CHARS.matcher(resultString).replaceAll("");
        return resultString.toUpperCase();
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
}
