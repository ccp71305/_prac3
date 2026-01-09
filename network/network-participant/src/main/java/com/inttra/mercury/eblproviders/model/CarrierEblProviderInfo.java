package com.inttra.mercury.eblproviders.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Model class representing carrier-specific eBL provider information.
 * Contains the carrier SCAC code and a list of associated eBL providers
 * with their names and codes as key-value pairs.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierEblProviderInfo {

    /**
     * Standard Carrier Alpha Code (SCAC) identifying the carrier
     */
    @NotBlank(message = "Carrier SCAC cannot be blank")
    private String carrierScac;

    /**
     * List of eBL providers associated with this carrier,
     * each containing provider name and code
     */
    @NotNull(message = "EBL providers list cannot be null")
    @Valid
    private List<EBLProviderInfo> eblProviders;

    @Override
    public String toString() {
        return String.format("CarrierEblProviderInfo[carrierScac=%s, eblProviders=%s]",
                this.carrierScac,
                this.eblProviders != null ? this.eblProviders.size() + " providers" : "null");
    }
}

