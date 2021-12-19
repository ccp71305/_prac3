package com.inttra.mercury.vas.model.hapaglloyd.routing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HapagLloydRoutingId {
    private Integer requestIdNumber;
    private Integer relativeNumber;
}
