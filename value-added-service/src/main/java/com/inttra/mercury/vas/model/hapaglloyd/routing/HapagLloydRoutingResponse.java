package com.inttra.mercury.vas.model.hapaglloyd.routing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HapagLloydRoutingResponse {
    private List<HapagLlyodRoutingDetail> routings;
}
