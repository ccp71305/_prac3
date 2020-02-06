package com.inttra.mercury.booking.resources;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BooknigSummaryResponse {

    private long requestStatusCount;
    private long confirmStatusCount;
    private long amendStatusCount;
    private long cancelStatusCount;
    private long deleteStatusCount;

}
