package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VisibilityOutbound {
    private String containerEventOutboundEdiId;
    private String containerEventOutboundCustomer;
    private String subscriptionHashKey;
    private String containerEventOutboundS3FileName;
    private String containerEventOutboundCreateDate;
    private String containerEventOutboundS3Bucket;
    private String containerEventOutboundIPFId;
    private String status;
}
