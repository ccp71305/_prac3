package com.inttra.mercury.connections.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerConnection {

    private static final String CARRIER_ID_ALIAS_CONNECTION_FORMAT = "%s|%s";

    @NotEmpty
    private String carrierInttraCompanyId;

    @NotEmpty
    private String customerInttraCompanyId;
    private String companyAlias;

    @JsonIgnore
    public String getCarrierIdAliasConnectionFormat() {
        return String.format(CARRIER_ID_ALIAS_CONNECTION_FORMAT, carrierInttraCompanyId, companyAlias);
    }
}
