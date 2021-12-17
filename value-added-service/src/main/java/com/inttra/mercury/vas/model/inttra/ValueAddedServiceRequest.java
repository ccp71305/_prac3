package com.inttra.mercury.vas.model.inttra;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.vas.model.inttra.constants.Haulage;
import com.inttra.mercury.vas.model.inttra.constants.Locale;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import com.inttra.mercury.vas.model.inttra.constants.PartyRole;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
public class ValueAddedServiceRequest {
    private String scacCode;
    private Map<PartyRole, Integer> codedParties;
    private String placeOfReceipt;
    private String portOfLoad;
    private String portOfDischarge;
    private String placeOfDelivery;
    private MovementType movementType;
    private Haulage haulage;
    private List<Container> containers;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String departureDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String latestDeliveryDate;

    private String contractOrTariffNumber;

    private String voyageNumber;

    private String vesselName;

    @JsonIgnore
    private Locale locale;
}
