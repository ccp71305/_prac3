package com.inttra.mercury.shippinginstruction.model.product.billOfLading;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SIDetailForBillOfLading {
    private long searchId;
    private String originalSiId;
    private String siId;
    private String shipmentId;
    private boolean webTransaction;
    private List<Reference> references;
    private List<Location> locations;
}
