package com.inttra.mercury.networkparticipant.model.company;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;
import org.joda.time.DateTime;

import javax.validation.constraints.NotNull;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompanyCreationRequest {

    @NotEmpty(message = "CompanyName is required.")
    private String companyName;

    @NotEmpty(message = "Inttra company Id is required.")
    private String inttraCompanyId;

    private String governmentId;

    @NotEmpty(message = "Address Group - Address1 is required.")
    private String address1;

    private String address2;

    private String address3;

    @NotEmpty(message = "Address Group - City is required.")
    private String city;

    private String stateOrProvince;

    @NotEmpty(message = "Address Group - Country is required.")
    private String country;

    private String postalCode;

    @NotEmpty(message = "Contact Group - Email is required.")
    private String emailAddress;

    @NotEmpty(message = "Contact Group - FirstName is required.")
    private String firstName;

    @NotEmpty(message = "Contact Group - LastName is required.")
    private String lastName;

    @NotEmpty(message = "Contact Group - Phone is required.")
    private String telephoneNumber;

    @NotNull(message = "Date Or Time is required.")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private DateTime dateOrTime;

    private String carrier;

}

