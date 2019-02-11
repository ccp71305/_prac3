package com.inttra.atlantida.network.country;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class SimpleCountryIdentifier implements CountryIdentifier {
    private Integer id;
    private String value;
    private CountryIdentifierType type;
}

