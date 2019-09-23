package com.inttra.mercury.booking.carrierspotrates.model.Canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Price {

    @JsonProperty
    private String priceId;

    @JsonProperty
    private String containerSizeType;

    @JsonProperty
    private String priceValidFromDate;

    @JsonProperty
    private List<Rate> rates;

    @JsonProperty
    private long total;

    @JsonProperty
    private long totalBas;

}
