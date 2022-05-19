package com.inttra.mercury.connections.persistence.model.inttra;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Service {
    private int serviceId;
    private String serviceCode;
}
