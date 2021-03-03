package com.inttra.mercury.user.persistence.mercury.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.auth.model.Address;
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

    Address address;

    String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    Date lastModifiedDateUtc;

    public UserCompany(Integer id, Integer userId, Integer inttraCompanyId, Integer networkParticipantId, Integer legacyUserId,
                       String companyName, Boolean preferred, Address address, String lastModifiedBy, Date lastModifiedDateUtc) {
        this.id = id;
        this.userId = userId;
        this.inttraCompanyId = inttraCompanyId;
        this.networkParticipantId = networkParticipantId;
        this.companyName = companyName;
        this.preferred = preferred;
        this.address = address;
        this.lastModifiedBy = lastModifiedBy;
        this.lastModifiedDateUtc = lastModifiedDateUtc;
    }
}
