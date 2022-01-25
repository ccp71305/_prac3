package com.inttra.mercury.vas.model.inttra;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Unique Identification for Routing")
public class RoutingId {
    private Integer requestIdNumber;
    private Integer relativeNumber;
}
