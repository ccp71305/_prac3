package com.inttra.mercury.watermill.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.ContractEnum;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.watermill.booking.util.ContractDeserializer;
import lombok.Data;

import jakarta.validation.Valid;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WatermillBookingDetail{

    @JsonProperty
    @Valid
    private BookingState state;
    @JsonProperty
    @Valid
    private EnrichedAttributes enrichedAttributes;
    @JsonProperty
    @Valid
    @JsonDeserialize(using = ContractDeserializer.class)
    private Contract payload;
    @JsonProperty
    @Valid
    private ContractEnum payloadType;


}
