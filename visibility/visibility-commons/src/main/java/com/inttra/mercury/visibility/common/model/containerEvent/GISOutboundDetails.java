package com.inttra.mercury.visibility.common.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventEnvelopeCode;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GISOutboundDetails {
    private StatusEventFormat inboundFormat;
    private StatusEventFormat outboundFormat;
    private String receiverEDIId;
    private StatusEventEnvelopeCode outboundEnvelopeCode;
}
