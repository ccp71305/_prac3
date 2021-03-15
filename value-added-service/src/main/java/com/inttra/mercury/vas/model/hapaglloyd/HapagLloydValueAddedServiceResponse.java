package com.inttra.mercury.vas.model.hapaglloyd;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Is a dedicated item of the value added services set. Each value added service represents an instance of a dedicated value added service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Is a dedicated item of the value added services set. Each value added service represents an instance of a dedicated value added service.")
public class HapagLloydValueAddedServiceResponse {
    List<HapagLloydValueAddedService> valueAddedServices;
}

