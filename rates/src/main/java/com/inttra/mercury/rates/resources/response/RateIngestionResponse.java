package com.inttra.mercury.rates.resources.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RateIngestionResponse {
    private String trackingId;
}
