package com.inttra.mercury.visibility.inbound.model.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CoreContainerEventSubscription {
    private String ediId;
    private Integer inttraTpId;
    private Integer inttraCompanyId;
    private Integer subscriptionTransporterId;
    private Integer subscriptionTransporterStatus;
    private String ediFormat;
    private String formatCode;
    private Integer serviceSubscriptionId;
    private String outboundBatchSize;
    private String outboundTimeInterval;
    private String ftpId;
    private String tpCode;
    private String inttraTpName;
}
