package com.inttra.mercury.networkparticipant.model.company;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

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

    @NotNull(message = "Company role is required.")
    private CompanyRole companyRole;

    private String governmentId;

    @Size(max = 35, message = "SCAC Code cannot exceed 35 characters")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "SCAC Code must be alphanumeric")
    private String scacCode;

    @NotEmpty(message = "Address Address1 is required.")
    @Size(max = 40, message = "addresss1 cannot exceed 40 characters")
    private String address1;

    @Size(max = 40, message = "addresss2 cannot exceed 40 characters")
    private String address2;

    @Size(max = 40, message = "addresss3 cannot exceed 40 characters")
    private String address3;

    @NotEmpty(message = "Address - City is required.")
    private String city;

    @Size(max = 70, message = "stateOrProvince cannot exceed 70 characters")
    private String stateOrProvince;

    @NotEmpty(message = "Address Country is required.")
    @Size(max = 70, message = "country cannot exceed 70 characters")
    private String country;

    private String postalCode;

    @NotEmpty(message = "Contact - Email is required.")
    private String emailAddress;

    @NotEmpty(message = "Contact - FirstName is required.")
    @Size(max = 80, message = "FirstName cannot exceed 80 characters")
    private String firstName;

    @NotEmpty(message = "Contact - LastName is required.")
    @Size(max = 80, message = "LastName cannot exceed 80 characters")
    private String lastName;

    @NotEmpty(message = "Contact - Phone is required.")
    private String telephoneNumber;

    private String mobileNumber;

    private String faxNumber;

    private String position;

    private String preferredLanguage;

}

