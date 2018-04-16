package com.inttra.mercury.shipment.loader.config;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class ShipmentLoaderConfig implements Serializable{
    private String s3BucketPath;
    private String udlBookingFileName;
    private String udlBookingTransportationFileName;
    private String udlBookingReferenceFileName;
    private String udlBookingContainerGroupFileName;
    private String udlBookingLineItemFileName;
    private String geographyFileName;
    private String udlCompanyLocationFileName;
}
