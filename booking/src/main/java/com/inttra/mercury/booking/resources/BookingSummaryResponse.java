package com.inttra.mercury.booking.resources;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingSummaryResponse {

    private long amendedStatusCount;
    private long cancelledStatusCount;
    private long confirmedStatusCount;
    private long declinedStatusCount;
    private long pendingStatusCount;
    private long replacedStatusCount;
    private long requestedStatusCount;

}
