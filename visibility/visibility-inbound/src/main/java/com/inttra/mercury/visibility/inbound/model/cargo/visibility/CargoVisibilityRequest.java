package com.inttra.mercury.visibility.inbound.model.cargo.visibility;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Request model for cargo visibility data submission
 */
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class CargoVisibilityRequest {

    @JsonProperty("carrier_scac")
    @NotNull(message = "Carrier SCAC is required")
    @NotEmpty(message = "Carrier SCAC cannot be empty")
    private String carrierScac;

    @JsonProperty("booking_number")
    private String bookingNumber;

    @JsonProperty("bill_of_lading_number")
    private String billOfLadingNumber;

    @JsonProperty("start_location_unloc")
    private String startLocationUnloc;

    @JsonProperty("end_location_unloc")
    private String endLocationUnloc;
}

