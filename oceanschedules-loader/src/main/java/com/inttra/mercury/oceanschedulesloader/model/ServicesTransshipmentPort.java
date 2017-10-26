package com.inttra.mercury.oceanschedulesloader.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServicesTransshipmentPort {
    private String carrierId;
    private String leg1ServiceName;
    private String transshipmentPortUncode;
    private String leg2ServiceName;
}
