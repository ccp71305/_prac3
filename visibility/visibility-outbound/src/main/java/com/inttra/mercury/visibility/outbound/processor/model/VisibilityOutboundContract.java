package com.inttra.mercury.visibility.outbound.processor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VisibilityOutboundContract {
    List<VisibilityOutboundTransformerDTO> events;
}
