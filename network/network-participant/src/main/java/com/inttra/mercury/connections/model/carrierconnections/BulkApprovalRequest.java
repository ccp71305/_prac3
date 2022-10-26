package com.inttra.mercury.connections.model.carrierconnections;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BulkApprovalRequest {

    private String existingSharedAlias;
    private String newSharedAlias;
    @NotEmpty
    @NotNull
    List<CarrierConnectionDetail> connectionDetails;
}
