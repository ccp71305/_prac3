package com.inttra.mercury.vas.model.cma;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CargoPricedVas extends PricedVas {
    private String equipmentSizeType;
    private String equipmentIsoCode;
    private String equipmentGroupIsoCode;
}
