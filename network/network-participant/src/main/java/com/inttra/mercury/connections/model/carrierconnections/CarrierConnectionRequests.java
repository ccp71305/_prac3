package com.inttra.mercury.connections.model.carrierconnections;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierConnectionRequests {

    @NotNull
    @Positive
    private Integer total;

    @NotNull
    @Positive
    private Integer offSet;

    @NotNull
    @Positive
    private Integer batchSize;


    private List<CarrierConnectionRequest> requests;
}
