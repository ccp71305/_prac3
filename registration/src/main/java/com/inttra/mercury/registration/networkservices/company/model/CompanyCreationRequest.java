package com.inttra.mercury.registration.networkservices.company.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.registration.model.CompanyRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompanyCreationRequest {

    private String registrationId;

    private String companyName;

    private String inttraCompanyId;

    private CompanyRole companyRole;

    private String governmentId;

    private String scacCode;

    private String address1;

    private String address2;

    private String address3;

    private String city;

    private String stateOrProvince;

    private String country;

    private String postalCode;

    private String emailAddress;

    private String firstName;

    private String lastName;

    private String telephoneNumber;

    private String mobileNumber;

    private String faxNumber;

    private String position;

    private String preferredLanguage;
}
