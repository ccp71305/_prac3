package com.inttra.mercury.shipment.loader.config;

import lombok.Data;

import java.io.Serializable;

@Data
public class BookingConfig implements Serializable {
    private String s3BucketPath;
    private String udlBookingFileName;
    private String udlBookingTransportationFileName;
    private String udlBookingReferenceFileName;
    private String udlBookingContainerGroupFileName;
    private String udlBookingLineItemFileName;
}
