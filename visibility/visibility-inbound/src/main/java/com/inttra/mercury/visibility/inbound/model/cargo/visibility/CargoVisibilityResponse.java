package com.inttra.mercury.visibility.inbound.model.cargo.visibility;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Response model for cargo visibility data submission
 * Extends CargoVisibilityRequest to include the original request data plus status and message
 */
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class CargoVisibilityResponse extends CargoVisibilityRequest {

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;
}

