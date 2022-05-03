package com.inttra.mercury.connections.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerConnection {

    @NotEmpty
    private String carrierInttraCompanyId;

    @NotEmpty
    private String customerInttraCompanyId;
    private String companyAlias; // Always has to new Alias. Fail if its already found
}
