package com.inttra.mercury.rates.contract.model.tm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// NOTE: Date fields defined as an Integer have a format of YYYYMMDD.
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({
        "UserId", "Password", "AccessDate", "Reference_ID", "OrgorScac", "TariffNumber", "ContractName",
        "CommodityNumber", "CommodityKeyword1", "LogicalConnection1", "CommodityKeyword2", "LogicalConnection2",
        "CommodityKeyword3", "LineCodeKeyword1", "LineCodeLogicalConnection1", "LineCodeKeyword2",
        "LineCodeLogicalConnection2", "LineCodeKeyword3", "ContainerSize", "ContainerType", "ContainerISO",
        "NumberOfContainers", "RateBasis", "ServiceType", "ContainerTemperatureCode", "PackagingType",
        "StrippingMode", "StuffingMode", "StowageCode", "FreightForwarderCode", "HazardCode", "TransShip",
        "ShipperOwned", "CarrierCode", "ActualMBF", "ActualValue", "Length", "LengthUM", "Width", "WidthUM",
        "Height",  "HeightUM", "Volume", "VolumeUM", "Weight", "WeightUM", "PieceCount", "PieceCountUM",
        "OriginInlandMode", "DestinationInlandMode", "OriginType", "Origin", "OriginCountry", "OriginStateCode",
        "OriginZip", "OriginVia", "OriginViaCountry", "OriginViaStateCode", "DestinationType", "Destination",
        "DestinationCountry", "DestinationStateCode", "DestinationZip", "DestinationVia", "DestinationViaCountry",
        "DestinationViaStateCode", "Incoterm", "RateType", "FlexAV1", "FlexAV2", "FlexAV3","FlexAV4", "FlexAV5",
        "FlexAV6", "FlexAV7", "FlexAV8", "FlexAV9", "FlexAV10","TLINum" })
public class RequestFreightCalculation {
    @JsonProperty("UserId")
    private String userId;

    @JsonProperty("Password")
    private String password;

    @JsonProperty("AccessDate")
    private Integer accessDate;

    @JsonProperty("Reference_ID")
    private String reference_ID;

    @JsonProperty("OrgorScac")
    private String orgorScac;

    @JsonProperty("TariffNumber")
    private Integer tariffNumber;

    @JsonProperty("ContractName")
    private String contractName;

    @JsonProperty("CommodityNumber")
    private String commodityNumber;

    @JsonProperty("CommodityKeyword1")
    private String commodityKeyword1;

    @JsonProperty("LogicalConnection1")
    private String logicalConnection1;

    @JsonProperty("CommodityKeyword2")
    private String commodityKeyword2;

    @JsonProperty("LogicalConnection2")
    private String logicalConnection2;

    @JsonProperty("CommodityKeyword3")
    private String commodityKeyword3;

    @JsonProperty("LineCodeKeyword1")
    private String lineCodeKeyword1;

    @JsonProperty("LineCodeLogicalConnection1")
    private String lineCodeLogicalConnection1;

    @JsonProperty("LineCodeKeyword2")
    private String lineCodeKeyword2;

    @JsonProperty("LineCodeLogicalConnection2")
    private String lineCodeLogicalConnection2;

    @JsonProperty("LineCodeKeyword3")
    private String lineCodeKeyword3;

    @JsonProperty("ContainerSize")
    private String containerSize;

    @JsonProperty("ContainerType")
    private String containerType;

    @JsonProperty("ContainerISO")
    private String containerISO;

    @JsonProperty("NumberOfContainers")
    private Integer numberOfContainers;

    @JsonProperty("RateBasis")
    private String rateBasis;

    @JsonProperty("ServiceType")
    private String serviceType;

    @JsonProperty("ContainerTemperatureCode")
    private String containerTemperatureCode;

    @JsonProperty("PackagingType")
    private String packagingType;

    @JsonProperty("StrippingMode")
    private String strippingMode;

    @JsonProperty("StuffingMode")
    private String stuffingMode;

    @JsonProperty("StowageCode")
    private String stowageCode;

    @JsonProperty("FreightForwarderCode")
    private String freightForwarderCode;

    @JsonProperty("HazardCode")
    private String hazardCode;

    @JsonProperty("TransShip")
    private String transShip;

    @JsonProperty("ShipperOwned")
    private String shipperOwned;

    @JsonProperty("CarrierCode")
    private String carrierCode;

    @JsonProperty("ActualMBF")
    private Float actualMBF;

    @JsonProperty("ActualValue")
    private Float actualValue;

    @JsonProperty("Length")
    private Float length;

    @JsonProperty("LengthUM")
    private String lengthUM;

    @JsonProperty("Width")
    private Float width;

    @JsonProperty("WidthUM")
    private String widthUM;

    @JsonProperty("Height")
    private Float height;

    @JsonProperty("HeightUM")
    private String heightUM;

    @JsonProperty("Volume")
    private Float volume;

    @JsonProperty("VolumeUM")
    private String volumeUM;

    @JsonProperty("Weight")
    private Float weight;

    @JsonProperty("WeightUM")
    private String weightUM;

    @JsonProperty("PieceCount")
    private Float pieceCount;

    @JsonProperty("PieceCountUM")
    private String pieceCountUM;

    @JsonProperty("OriginInlandMode")
    private String originInlandMode;

    @JsonProperty("DestinationInlandMode")
    private String destinationInlandMode;

    @JsonProperty("OriginType")
    private String originType;

    @JsonProperty("Origin")
    private String origin;

    @JsonProperty("OriginCountry")
    private String originCountry;

    @JsonProperty("OriginStateCode")
    private String originStateCode;

    @JsonProperty("OriginZip")
    private String originZip;

    @JsonProperty("OriginVia")
    private String originVia;

    @JsonProperty("OriginViaCountry")
    private String originViaCountry;

    @JsonProperty("OriginViaStateCode")
    private String originViaStateCode;

    @JsonProperty("DestinationType")
    private String destinationType;

    @JsonProperty("Destination")
    private String destination;

    @JsonProperty("DestinationCountry")
    private String destinationCountry;

    @JsonProperty("DestinationStateCode")
    private String destinationStateCode;

    @JsonProperty("DestinationZip")
    private String destinationZip;

    @JsonProperty("DestinationVia")
    private String destinationVia;

    @JsonProperty("DestinationViaCountry")
    private String destinationViaCountry;

    @JsonProperty("DestinationViaStateCode")
    private String destinationViaStateCode;

    @JsonProperty("Incoterm")
    private String incoterm;

    @JsonProperty("RateType")
    private String rateType;

    @JsonProperty("FlexAV1")
    private String flexAV1;

    @JsonProperty("FlexAV2")
    private String flexAV2;

    @JsonProperty("FlexAV3")
    private String flexAV3;

    @JsonProperty("FlexAV4")
    private String flexAV4;

    @JsonProperty("FlexAV5")
    private String flexAV5;

    @JsonProperty("FlexAV6")
    private String flexAV6;

    @JsonProperty("FlexAV7")
    private String flexAV7;

    @JsonProperty("FlexAV8")
    private String flexAV8;

    @JsonProperty("FlexAV9")
    private String flexAV9;

    @JsonProperty("FlexAV10")
    private String flexAV10;

    @JsonProperty("TLINum")
    private Integer tliNum;
}

