package com.inttra.mercury.vas.model.cma;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CmaValueAddedServiceResponse {
    @JsonProperty("cargoPricedVas")
    private List<CargoPricedVas> cargoPricedVasList;

    @JsonProperty("blPricedVas")
    private List<PricedVas> blPricedVasList;
}
