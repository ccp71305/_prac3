package com.inttra.mercury.visibility.common.model.containerEvent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContainerEventOutboundMetaData {
    private ContainerEventOutbound outboundEvent;
    private ContainerEvent inboundEvent;
}
