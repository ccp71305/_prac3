package com.inttra.mercury.visibility.outbound.processor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VisibilityOutboundContractWrapper {
    VisibilityOutboundContract contract;
}
