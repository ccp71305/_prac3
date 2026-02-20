package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;

@Data
@NoArgsConstructor
@ApiModel(description = "The payload model for REQUEST and AMEND SO booking.")
public class SOBookingRequestContract extends BookingRequestContract  implements SOContract {

    public SOBookingRequestContract(BookingRequestContract bookingRequestContract) {
        super.setBookingState(bookingRequestContract.getBookingStateValue());
        super.setChannel(bookingRequestContract.getChannel());
    }

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "SO Request XML payload.")
    private String xmlPayload;

}
