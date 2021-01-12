package com.inttra.mercury.networkparticipant.model.company;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompanyCreationRequest {

    private String registrationId;

    @NotEmpty(message = "CompanyName is required.")
    private String companyName;

    @NotEmpty(message = "Inttra company Id is required.")
    private String inttraCompanyId;

    @NotEmpty(message = "Company role is required.")
    private String companyRole;

    private String governmentId;

    @NotEmpty(message = "Address Address1 is required.")
    private String address1;

    private String address2;

    private String address3;

    @NotEmpty(message = "Address - City is required.")
    private String city;

    private String stateOrProvince;

    @NotEmpty(message = "Address Country is required.")
    private String country;

    private String postalCode;

    @NotEmpty(message = "Contact - Email is required.")
    private String emailAddress;

    @NotEmpty(message = "Contact - FirstName is required.")
    private String firstName;

    @NotEmpty(message = "Contact - LastName is required.")
    private String lastName;

    @NotEmpty(message = "Contact - Phone is required.")
    private String telephoneNumber;

    @NotEmpty(message = "Approver is required.")
    private String approverLoginName;

}

