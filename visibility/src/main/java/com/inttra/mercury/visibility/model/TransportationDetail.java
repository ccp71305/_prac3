package com.inttra.mercury.visibility.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransportationDetail {
    private String transportationLocationType;
    private String transportationLocationCode;
    private List<TransportationDate> transportationDates;
}
