package com.inttra.mercury.shipment.loader.config;

import lombok.Data;

import java.io.Serializable;

@Data
public class SiConfig implements Serializable {
    private String s3BucketPathSi;
    private String udlSiFileName;
    private String udlSiReferenceFileName;
    private String udlSiContainerFileName;
    private String udlSiLineItemFileName;
    private String udlSiContainerLineItemFileName;
}
