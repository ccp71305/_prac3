package com.inttra.mercury.booking.rapidreservation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Builder
public class Range {

    private Long startingValue;

    private Long replenishAt;

    private Long endingValue;

}
