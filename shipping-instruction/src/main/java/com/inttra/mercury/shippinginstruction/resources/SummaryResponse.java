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
    private int submittedStatusCount;
    private int amendedStatusCount;
    private int acceptedStatusCount;
    private int rejectedStatusCount;
    private int pendingStatusCount;
    private int naAcknowledgedCount;
}
