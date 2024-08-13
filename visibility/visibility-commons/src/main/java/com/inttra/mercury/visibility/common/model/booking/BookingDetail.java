package com.inttra.mercury.visibility.common.model.booking;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.ContractEnum;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.ContractDeserializer;
import jakarta.validation.Valid;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingDetail {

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
    @JsonProperty
    @Valid
    private Boolean coreBooking;
}
