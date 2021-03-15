package com.inttra.mercury.vas.model.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.constants.Scope;
import com.inttra.mercury.vas.model.hapaglloyd.constants.UnitOfPrice;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Is a dedicated item of the value added services set. Each value added service represents an instance of a dedicated value added service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Is a dedicated item of the value added services set. Each value added service represents an instance of a dedicated value added service.")
public class HapagLloydValueAddedService {
    private String typeCode;

    private String typeName;

    private String teaser;

    private String typeLongDescription;

    private Scope scope;

    private UnitOfPrice unitOfPrice;

    private BigDecimal unitPriceAmount;

    private String unitPriceCurrency;

    private Long referenceId;

    private String validUntil;

    private String termsAndConditions;

    private String advertising;

    private BigDecimal version;

    private String imageApiUrl;

    private Boolean alreadyBooked;
}

