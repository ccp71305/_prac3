package com.inttra.mercury.vas.model.cma;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.vas.model.cma.constants.Channel;
import com.inttra.mercury.vas.model.cma.constants.HaulageMode;
import com.inttra.mercury.vas.model.cma.constants.Locale;
import com.inttra.mercury.vas.model.cma.constants.MovementType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CmaValueAddedServiceRequest {
    private String shippingCompany;
    private String placeOfReceipt;
    private String portOfLoading;
    private String portOfDischarge;
    private String placeOfDelivery;
    private MovementType importMovementType;
    private HaulageMode importHaulageMode;
    private MovementType exportMovementType;
    private HaulageMode exportHaulageMode;
    private String departureDate;
    private Locale locale;
    private Channel channel;
    private List<Cargo> cargoes;
}
