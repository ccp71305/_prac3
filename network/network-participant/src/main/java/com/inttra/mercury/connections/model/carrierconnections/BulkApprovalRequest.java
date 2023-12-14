package com.inttra.mercury.connections.model.carrierconnections;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BulkApprovalRequest {

    @Size(max = 35, message = "Max of 35 characters is expected for shared alias.")
    private String existingSharedAlias;

    @Size(max = 35, message = "Max of 35 characters is expected for shared alias.")
    private String newSharedAlias;

    @Size(max = 4000, message = "Max of 4000 characters is expected for carrier comments.")
    private String carrierComments;
    @NotEmpty
    @NotNull
    List<CarrierConnectionDetail> connectionDetails;

    @JsonIgnore
    public List<Integer> getCarrierINTTRACompanyIdList() {
        if(connectionDetails != null) {
            return this.connectionDetails.stream()
                    .filter(Objects:: nonNull)
                    .map(CarrierConnectionDetail::getCarrierConnectionRequest)
                    .filter(Objects::nonNull)
                    .map(CarrierConnectionRequest::getCarrierINTTRACompanyId)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
