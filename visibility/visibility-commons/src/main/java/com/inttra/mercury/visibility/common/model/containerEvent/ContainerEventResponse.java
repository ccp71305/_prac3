package com.inttra.mercury.visibility.common.model.containerEvent;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ContainerEvent")
public class ContainerEventResponse {
    private String containerEventId;
}
