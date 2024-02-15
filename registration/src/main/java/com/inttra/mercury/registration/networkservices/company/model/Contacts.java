package com.inttra.mercury.registration.networkservices.company.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Contacts {

    @Valid
    @NotNull
    private String name;

    private List<String> phoneNumbers;

    private List<String> mobileNumbers;

    private List<String> faxNumbers;

    private List<String> emailAddresses;
}
