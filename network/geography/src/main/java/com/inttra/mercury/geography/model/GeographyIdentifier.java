package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Objects;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties({"parentId"})
public class GeographyIdentifier<T extends Enum<T>> {

    @JsonIgnore
    private int parentId;

    private int id;

    @JsonInclude
    @NotBlank
    @NotEmpty
    private T type;

    @NotBlank
    @NotEmpty
    private String value;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @NotBlank
    @NotEmpty
    private Date effectiveFromUtc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @NotBlank
    @NotEmpty
    private Date effectiveUntilUtc;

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

    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) return false;
        if (this == obj) return true;
        GeographyIdentifier identifier = (GeographyIdentifier) obj;
        return this.getType() == identifier.getType() && Strings.nullToEmpty(this.value).equalsIgnoreCase(identifier.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getType(), Strings.nullToEmpty(this.value));
    }

}
