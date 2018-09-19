package com.inttra.mercury.booking.networkservices.geography;

import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter
public class CountryCacheKey {

    private CountryCodeType countryCodeType;

    private String countryCodeValue;

    private Integer countryId;
}
