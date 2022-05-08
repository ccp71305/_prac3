package com.inttra.mercury.connections.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerConnection {

    @NotEmpty
    private String carrierInttraCompanyId;

    @NotEmpty
    private String customerInttraCompanyId;
    private String companyAlias;
}
