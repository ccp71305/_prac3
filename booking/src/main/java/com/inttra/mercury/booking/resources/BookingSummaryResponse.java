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

    private Long cancelledStatusCount;
    private Long confirmedStatusCount;
    private Long declinedStatusCount;
    private Long pendingStatusCount;
    private Long replacedStatusCount;
    private Long requestedStatusCount;
    private Long amendedStatusCount;

}
