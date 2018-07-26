package com.inttra.mercury.users.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
@NoArgsConstructor
public class UserCompany {
    Integer id;

    Integer userId;

    Integer inttraCompanyId;

    Integer networkParticipantId;

    Integer legacyUserId;

    String companyName;

    Boolean preferred;

    String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    Date lastModifiedDateUtc;

    public UserCompany(Integer id, Integer userId, Integer inttraCompanyId, Integer networkParticipantId, Integer legacyUserId,
                       String companyName, Boolean preferred, String lastModifiedBy, Date lastModifiedDateUtc) {
        this.id = id;
        this.userId = userId;
        this.inttraCompanyId = inttraCompanyId;
        this.networkParticipantId = networkParticipantId;
        this.companyName = companyName;
        this.preferred = preferred;
        this.lastModifiedBy = lastModifiedBy;
        this.lastModifiedDateUtc = lastModifiedDateUtc;
    }
}
