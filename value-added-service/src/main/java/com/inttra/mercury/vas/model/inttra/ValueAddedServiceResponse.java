package com.inttra.mercury.vas.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValueAddedServiceResponse {
    private String id;
    private List<PricedOffer> pricedOffers;
    private List<ContainerPricedOffer> containerPricedOffers;
}
