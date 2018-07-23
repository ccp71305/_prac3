package com.inttra.mercury.cam.dashboards.supply.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Booked {
    private String ffRef;
    private int teu;
}
