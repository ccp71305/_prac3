package com.inttra.mercury.users.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ESUserContact {
    private String firstName;
    private String surName;
    private String middleName;
    private String primaryPhone;
    private String mobilePhone;
    private String fax;
    private String emailAddress;
}

