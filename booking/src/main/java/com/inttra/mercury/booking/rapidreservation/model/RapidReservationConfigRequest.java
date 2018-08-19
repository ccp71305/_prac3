package com.inttra.mercury.booking.rapidreservation.model;

import com.inttra.mercury.booking.networkservices.common.model.Condition;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RapidReservationConfigRequest {
    private String carrierId;
    private List<Condition> conditionList;
    private List<Range> rangeList;
}
