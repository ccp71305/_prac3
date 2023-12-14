package com.inttra.mercury.connections.model.carrierconnections;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.util.CollectionSupport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Arrays;
import java.util.List;

import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.DECLINED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.DE_MAPPED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierConnectionDetail {

    @Positive
    private int carrierConnectionRequestId;

    @Size(max = 35, message = "Max of 35 characters is expected for company alias.")
    private String companyAlias;

    @Size(max = 35, message = "Max of 35 characters is expected for shared alias.")
    private String existingSharedAlias;

    @Size(max = 35, message = "Max of 35 characters is expected for shared alias.")
    private String newSharedAlias;
    private List<ModuleType> serviceModules;
    private ConnectionRequestStatusType status;
    private List<Integer> statusReasonIds;

    @Size(max = 4000, message = "Max of 4000 characters is expected for carrier comments")
    private String carrierComments;

    @JsonIgnore
    private CarrierConnectionRequest carrierConnectionRequest;  // Only used for internal processing.

    @JsonIgnore
    public void validateForManageOperation() {
            // service module is optional for Pending Add info, Decline and Demap
        if (!CollectionSupport.collectionHas(Arrays.asList(PENDING_ADDITIONAL_INFO, DECLINED, DE_MAPPED), this.status)) {
            if (this.serviceModules == null || this.serviceModules.isEmpty()) {
                throw new IllegalArgumentException("At least one service module must be provided");
            }
        }

        if (this.status == null) {
            throw new IllegalArgumentException("Status must be provided");
        }

        if (CollectionSupport.collectionHas(Arrays.asList(DECLINED, PENDING_ADDITIONAL_INFO, DE_MAPPED), this.status)
                && (this.statusReasonIds == null || this.statusReasonIds.isEmpty())) {
            throw new IllegalArgumentException("Status reasons must be provided for the given status.");
        }
    }
}
