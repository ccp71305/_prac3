package com.inttra.mercury.eblproviders.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request model for creating Carrier-eBL Provider Connections.
 * Contains the required parameters for establishing a connection between
 * a carrier network participant and an eBL provider.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarrierEblProviderConnectionRequest {

    /**
     * The network participant ID of the carrier
     */
    @NotNull(message = "Carrier network participant ID is required")
    @Positive(message = "Carrier network participant ID must be positive")
    @JsonProperty("carrierNetworkParticipantId")
    private Long carrierNetworkParticipantId;

    /**
     * The ID of the eBL provider
     */
    @NotNull(message = "eBL provider ID is required")
    @Positive(message = "eBL provider ID must be positive")
    @JsonProperty("eblProviderId")
    private Long eblProviderId;

    /**
     * The preferred EBL provider code type ID (nullable, optional)
     */
    @JsonProperty("preferredEBLProviderCodeId")
    private Long preferredEBLProviderCodeId;
}