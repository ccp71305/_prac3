package com.inttra.mercury.cam.dashboards.supply.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booked {
    private String ffRef;
    private int teu;
}
