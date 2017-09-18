package com.inttra.mercury.carrierservice.model;

import lombok.Data;

@Data
public class ServicePort {
    private int serviceId;
    private int locationId;
    private Direction direction;
    private int order;
    private int transitTime;
}
