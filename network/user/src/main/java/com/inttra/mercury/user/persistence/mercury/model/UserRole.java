package com.inttra.mercury.user.persistence.mercury.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@Builder
@NoArgsConstructor
public class UserRole {

    int userId;

    Integer inttraCompanyId;

    String role;

    String name;

    String description;

    String module;

    String category;

    String type;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    Date effectiveStartDateUtc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    Date effectiveEndDateUtc;

    String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    Date lastModifiedDateUtc;

    public UserRole(int userId, Integer inttraCompanyId, String role, String name, String description, String module, String category, String type, Date effectiveStartDateUtc, Date effectiveEndDateUtc, String lastModifiedBy, Date lastModifiedDateUtc) {
        this.userId = userId;
        this.inttraCompanyId = inttraCompanyId;
        this.role = role;
        this.name = name;
        this.description = description;
        this.module = module;
        this.category = category;
        this.type = type;
        this.effectiveStartDateUtc = effectiveStartDateUtc;
        this.effectiveEndDateUtc = effectiveEndDateUtc;
        this.lastModifiedBy = lastModifiedBy;
        this.lastModifiedDateUtc = lastModifiedDateUtc;
    }

}
