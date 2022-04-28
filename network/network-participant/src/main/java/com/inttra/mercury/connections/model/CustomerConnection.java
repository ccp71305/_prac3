package com.inttra.mercury.connections.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerConnection {

    private String carrierInttraCompanyId;
    private String customerInttraCompanyId;
    private String companyAlias;
}
