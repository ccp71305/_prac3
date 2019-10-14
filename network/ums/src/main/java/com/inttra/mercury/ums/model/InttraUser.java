package com.inttra.mercury.ums.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.Valid;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
public class InttraUser {

    @Valid
    @NonNull
    private String firstName;

    @Valid
    @NonNull
    private String surName;

    @Valid
    @NonNull
    private String emailAddress;

    @Valid
    @NonNull
    private String loginName;

    @Valid
    @NonNull
    private Integer companyId;

    @Valid
    @NonNull
    private List<Integer> linkedCompanies;

    @Valid
    @NonNull
    private List<String> roles;

    private String preferredLanguage = "en";
}
