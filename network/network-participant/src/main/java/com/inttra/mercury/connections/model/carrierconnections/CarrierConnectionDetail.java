package com.inttra.mercury.connections.model.carrierconnections;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Positive;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierConnectionDetail {

    @Positive
    private int carrierConnectionRequestId;
    private String companyAlias;
    private String existingSharedAlias;
    private String newSharedAlias;
    private List<ModuleType> serviceModules;
    private ConnectionRequestStatusType status;
    private List<Integer> statusReasonIds;

    @JsonIgnore
    private CarrierConnectionRequest carrierConnectionRequest;  // Only used for internal processing.

}
