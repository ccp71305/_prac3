package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ESContact {
    private String firstName;
    private String surName;
    private String primaryPhone;
    private String mobilePhone;
    private String fax;
    private String emailAddress;
    private String position;
    private String department;
    private String prefLanguage;
}
