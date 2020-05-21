package com.inttra.mercury.visibility.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class TransportationDate {
    private String transportationDateType;
    private Date transportationLocationDateTime;
}
