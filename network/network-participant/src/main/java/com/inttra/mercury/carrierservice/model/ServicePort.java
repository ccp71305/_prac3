package com.inttra.mercury.carrierservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServicePort {
    private int serviceId;
    private int locationId;
    private Direction direction;
    private int portOrder;
    private int transitTime;
}
