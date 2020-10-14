package com.inttra.mercury.rps.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@XmlRootElement(name = "PARTNER_OUTBOUND_V2")
public class PartnerOutboundResponse {

    @XmlElement(name = "INTEGRATION_MESSAGE_CONTROL")
    @NonNull
    private IntegrationMessageControl integrationMessageControl;

    @XmlElement(name = "PARTNER")
    @NonNull
    private PartnerOut partnerOut;
}
