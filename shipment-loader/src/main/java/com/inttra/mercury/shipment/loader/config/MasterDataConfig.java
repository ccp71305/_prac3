package com.inttra.mercury.shipment.loader.config;

import lombok.Data;

import java.io.Serializable;

@Data
public class MasterDataConfig implements Serializable {
    private String s3BucketPathMasterData;
    private String geographyFileName;
    private String udlCompanyLocationFileName;
}
