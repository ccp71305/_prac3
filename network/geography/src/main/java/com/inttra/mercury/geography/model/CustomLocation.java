package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.search.Searchable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Date;
import java.util.regex.Pattern;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomLocation implements Searchable {
    
    @EqualsAndHashCode.Include
    private int id;
    
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private static final Pattern WHITE_SPACE_CHARS = Pattern.compile("\\s");
    
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private static final Pattern BRACES_CHARS = Pattern.compile("[()]");
    
    @NotNull
    @NotEmpty
    @NotBlank
    @Size(max = 35)
    @EqualsAndHashCode.Include
    private String unlocCode;

    @NotNull
    @NotEmpty
    @NotBlank
    @Size(max=35)
    private String standardName;

    private Integer countryReference;
    
    private String countryCode;

    private String countryName;

    private Integer subdivisionReference;

    private String subdivisionName;

    private String status;
    
    @JsonIgnore
    private String searchString;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;
    
    private void initSearchString(){
        String result = "|" + this.unlocCode + "|" + this.standardName + "|" + this.countryName + "|" + this.subdivisionName;
        String resultString = result + "|" + WHITE_SPACE_CHARS.matcher(result).replaceAll("|");
        resultString = BRACES_CHARS.matcher(resultString).replaceAll("");
        this.searchString =  resultString.toUpperCase();
    }
    
    @JsonIgnore
    public String getSearchString() {
        if(searchString == null){
            initSearchString();
        }
        return this.searchString;
    }

}
