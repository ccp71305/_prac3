package com.inttra.mercury.user.persistence.inttra.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ESDataSecurityDetail {

    private long securityKey;
    private long exchangeId;
    private long companyId;
    private long userGroupId;
    private long userId;
    private String perspective;
}
