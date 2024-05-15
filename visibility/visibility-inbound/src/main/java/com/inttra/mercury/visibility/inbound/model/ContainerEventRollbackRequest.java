package com.inttra.mercury.visibility.inbound.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContainerEventRollbackRequest {
    @NotNull
    private Integer inttraCompanyId;

    @NotNull
    private String subscriptionHashKey;

    @NotNull
    private List<Integer> coreSubscriptionTransporterIds;
}
