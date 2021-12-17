package com.inttra.mercury.vas.model.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.constants.CargoType;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A container group represents a number of containers. They must be of the same container type and cargo type. A container group can be either dangerous goods or not.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "A container group represents a number of containers. They must be of the same container type and cargo type. A container group can be either dangerous goods or not.")
public class ContainerGroup {
    private Integer containerGroupId;

    private Integer numberOfContainers;

    private String containerIsoSizeType = "L5G1";

    private Boolean dangerousGoods = false;

    private CargoType cargoType;

    private Boolean shippersOwned = false;
}

