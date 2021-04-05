package com.inttra.mercury.user.persistence.inttra.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ESUserContact {
    private long contactId;

    @Builder.Default
    private String inCompanyRoleId = "DOCKMANAGER";
    private long securityKey;
    private String firstName;
    private String surName;
    private String middleName;
    private String primaryPhone;
    private String alternatePhone;
    private String emailAddress;
    private String fax;
    private String mobilePhone;
}
