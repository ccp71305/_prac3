package com.inttra.mercury.shippinginstruction.resources;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SummaryResponse {
    private long submittedStatusCount;
    private long amendedStatusCount;
    private long acceptedStatusCount;
    private long rejectedStatusCount;
    private long pendingStatusCount;
    private long naAcknowledgedCount;
}
