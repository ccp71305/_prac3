package com.inttra.mercury.vas.model.inttra;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.vas.model.inttra.constants.Haulage;
import com.inttra.mercury.vas.model.inttra.constants.Locale;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ValueAddedServiceRequest {
    private String scacCode;
    private String placeOfReceipt;
    private String portOfLoad;
    private String portOfDischarge;
    private String placeOfDelivery;
    private MovementType movementType;
    private Haulage haulage;
    private List<Container> containers;

    @JsonFormat(pattern="yyyy-MM-dd")
    private String departureDate;

    @JsonIgnore
    private Locale locale;
}
