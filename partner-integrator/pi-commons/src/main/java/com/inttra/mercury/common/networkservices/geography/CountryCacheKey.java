package com.inttra.mercury.common.networkservices.geography;

import com.inttra.mercury.common.networkservices.geography.model.CountryCodeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter
@ToString
public class CountryCacheKey {

    private CountryCodeType countryCodeType;

    private String countryCodeValue;

    private Integer countryId;
}
