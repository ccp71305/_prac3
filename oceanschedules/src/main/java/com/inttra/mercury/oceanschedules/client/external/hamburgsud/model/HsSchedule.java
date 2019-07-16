package com.inttra.mercury.oceanschedules.client.external.hamburgsud.model;

import lombok.Data;

import java.util.List;

@Data
public class HsSchedule {
    private HsRouting routing;
    private List<HsLeg> leg;
    private HsProduct products;
}
