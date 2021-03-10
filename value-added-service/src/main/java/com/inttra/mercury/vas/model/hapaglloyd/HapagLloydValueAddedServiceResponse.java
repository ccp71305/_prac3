package com.inttra.mercury.vas.model.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.constants.Scope;
import com.inttra.mercury.vas.model.hapaglloyd.constants.UnitOfPrice;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.joda.time.DateTime;

import java.math.BigDecimal;

/**
 * Is a dedicated item of the value added services set. Each value added service represents an instance of a dedicated value added service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Is a dedicated item of the value added services set. Each value added service represents an instance of a dedicated value added service.")
public class HapagLloydValueAddedServiceResponse {
    private String typeCode;

    private String typeName;

    private String teaser;

    private String typeLongDescription;

    private Scope scope;

    private UnitOfPrice unitOfPrice;

    private BigDecimal unitPriceAmount;

    private String unitPriceCurrency;

    private Integer referenceId;

    private DateTime validUntil;

    private String termsAndConditions;

    private String advertising;

    private BigDecimal version;

    private String image;

    private Boolean alreadyBooked;
}

