package com.inttra.mercury.vas.model.hapaglloyd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContainerDetails {

    private String containerIsoSizeType;
    private Integer equipmentAmount;
    private Boolean isShippersOwnedContainer;
}
