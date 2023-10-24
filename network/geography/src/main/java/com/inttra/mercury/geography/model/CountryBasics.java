package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CountryBasics {
    @Positive
    private int id;

    @NotBlank
    private String name;

    @Length(min = 2, max = 2)
    @NotBlank
    private String isoAlpha2Code;

    private boolean selected = false; // defaulted to false
}
