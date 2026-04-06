package com.inttra.mercury.booking.model.Common.Artifacts;

import jakarta.validation.constraints.Size;


import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Country {
	
	public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value = "ISO type")
    private CountryCodeType countryCodeType;

    @ApiModelProperty(value = "Must be valid ISO country code")
    private String countryCodeValue;

    @Size(max = 70, message = ERROR_999990)
    private String countryName;
}
