package com.inttra.mercury.visibility.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransportationDate {
    private String transportationDateType;
    private Date transportationDateTime;
}
