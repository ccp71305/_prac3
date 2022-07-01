package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CurrencyCode {

    private int id;

    @NotEmpty
    private String provider;

    @Positive
    private int countryId;

    @NotEmpty
    private String name;

    @NotEmpty
    private String alphaCode;

    @NotEmpty
    private String numericCode;

}
