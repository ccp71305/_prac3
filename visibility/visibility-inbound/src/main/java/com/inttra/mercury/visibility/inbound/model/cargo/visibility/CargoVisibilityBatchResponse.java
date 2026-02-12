package com.inttra.mercury.visibility.inbound.model.cargo.visibility;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@ToString(callSuper = true)
public class CargoVisibilityBatchResponse {
    @JsonProperty("items")
    List<CargoVisibilityResponse> items;

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;
}
