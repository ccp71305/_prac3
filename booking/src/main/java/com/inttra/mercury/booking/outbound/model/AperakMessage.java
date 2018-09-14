package com.inttra.mercury.booking.outbound.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AperakMessage {

    @JsonProperty
    private BookingState bookingState;

    @JsonProperty
    @Valid
    private Date creationDate;

    @JsonProperty
    private String inttraReference;

    @JsonProperty
    private String shipmentId;

    @Valid
    @JsonProperty
    private List<BRReference> references = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<TransactionParty> parties = new ArrayList<>();

    @JsonProperty
    private List<Error> errors;
}
