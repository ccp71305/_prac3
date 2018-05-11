package com.inttra.mercury.shipment.loader.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class ShipmentLoaderConfig implements Serializable{

    @JsonProperty
    private BookingConfig bookingConfig;

    @JsonProperty
    private SiConfig siConfig;

    @JsonProperty
    private MasterDataConfig masterDataConfig;

    @JsonProperty
    private DynamoConfig dynamoConfig;

    @JsonProperty
    private SparkConfig sparkConfig;

    @JsonProperty
    private LogConfig logConfig;
}
