package com.inttra.mercury.rates.contract.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import lombok.Data;

import java.time.LocalDate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({
        "OrganizationNum",
        "OrganizationName",
        "TariffID",
        "TariffType",
        "TariffCurrency",
        "ContractName",
        "AccessDate",
        "CommodityCategoryNum",
        "CommoditySequenceNum",
        "CommodityDescription",
        "TLINum",
        "TLIEffectiveDate",
        "TLIExpirationDate",
        "Count1",
        "CountUM",
        "RatedCount",
        "RatedCountUM",
        "Height",
        "HeightUM",
        "Length",
        "LengthUM",
        "ThousandBoardFeet",
        "RatedThousandBoard",
        "ActualValue",
        "RatedValue",
        "Volume",
        "VolumeUM",
        "RatedVolume",
        "RatedVolumeUM",
        "Weight",
        "WeightUM",
        "RatedWeight",
        "RatedWeightUM",
        "Width",
        "WidthUM",
        "Count2",
        "ServiceType",
        "ContainerSize",
        "ContainerTemperatureCode",
        "ContainerType",
        "PackagingType",
        "RateBasis",
        "ShipperOwned",
        "StowageCode",
        "TransShip",
        "StrippingMode",
        "StuffingMode1",
        "StuffingMode2",
        "InlandDist",
        "OriginInlandDist",
        "DestinationInlandDist",
        "OriginInlandMode",
        "DestinationInlandMode",
        "CarrierCode",
        "FreightForwarderCode",
        "Origin",
        "OriginCode",
        "OriginType",
        "OriginState",
        "OriginStateCode",
        "OriginZip",
        "OriginCountry",
        "OriginVia",
        "OriginViaCode",
        "OriginViaState",
        "OriginViaStateCode",
        "OriginViaZip",
        "OriginViaCountry",
        "Destination",
        "DestinationCode",
        "DestinationType",
        "DestinationState",
        "DestinationStateCode",
        "DestinationZip",
        "DestinationCountry",
        "DestinationVia",
        "DestinationViaCode",
        "DestinationViaState",
        "DestinationViaStateCode",
        "DestinationViaZip",
        "DestinationViaCountry",
        "Carrier",
        "TransitTime",
        "TransitTimeLocationCode",
        "WeightOrMeasure",
        "NumberOfContainers",
        "TLIRate",
        "TLIRateCurrency",
        "ModifiedBOF",
        "BOFPaymentTerm",
        "BOFInTariffCurrency",
        "AdjustedBOFInTariffCurrency",
        "BOFAlternateCurrencyCode",
        "BOFInAlternateCurrency",
        "AdjustedBOFInAlternateCurrency",
        "Total",
        "PrepaidTotal",
        "CollectTotal",
        "AdjustedTotal",
        "AdjustedPrepaidTotal",
        "AdjustedCollectTotal",
        "MarkupDescription",
        "ChangedLocation",
        "ChangedServiceCode",
        "ChangedCommodity",
        "FlexAV1",
        "FlexAV2",
        "FlexAV3",
        "FlexAV4",
        "FlexAV5",
        "FlexAV6",
        "FlexAV7",
        "FlexAV8",
        "FlexAV9",
        "FlexAV10",
        "CalculationErrors",
        "Rules",
        "SpecialCharges"
})
public class FreightCalculation {
    @JsonProperty("OrganizationNum")
    @JacksonXmlCData
    private String organizationNum;

    @JsonProperty("OrganizationName")
    @JacksonXmlCData
    private String organizationName;

    @JsonProperty("TariffID")
    @JacksonXmlCData
    private String tariffID;

    @JsonProperty("TariffType")
    @JacksonXmlCData
    private String tariffType;

    @JsonProperty("TariffCurrency")
    @JacksonXmlCData
    private String tariffCurrency;

    @JsonProperty("ContractName")
    @JacksonXmlCData
    private String contractName;

    @JsonProperty("AccessDate")
    private Integer accessDate;

    @JsonProperty("CommodityCategoryNum")
    @JacksonXmlCData
    private String commodityCategoryNum;

    @JsonProperty("CommoditySequenceNum")
    @JacksonXmlCData
    private String commoditySequenceNum;

    @JsonProperty("CommodityDescription")
    @JacksonXmlCData
    private String commodityDescription;

    @JsonProperty("TLINum")
    @JacksonXmlCData
    private String tliNum;

    @JsonProperty("TLIEffectiveDate")
    private Integer tliEffectiveDate;

    @JsonProperty("TLIExpirationDate")
    private Integer tliExpirationDate;

    @JsonProperty("Count1")
    private Float count1;

    @JsonProperty("CountUM")
    @JacksonXmlCData
    private String countUM;

    @JsonProperty("RatedCount")
    private Float ratedCount;

    @JsonProperty("RatedCountUM")
    @JacksonXmlCData
    private String ratedCountUM;

    @JsonProperty("Height")
    private Float height;

    @JsonProperty("HeightUM")
    @JacksonXmlCData
    private String heightUM;

    @JsonProperty("Length")
    private Float length;

    @JsonProperty("LengthUM")
    @JacksonXmlCData
    private String lengthUM;

    @JsonProperty("ThousandBoardFeet")
    private Float thousandBoardFeet;

    @JsonProperty("RatedThousandBoard")
    private Float ratedThousandBoard;

    @JsonProperty("ActualValue")
    private Float actualValue;

    @JsonProperty("RatedValue")
    private Float ratedValue;

    @JsonProperty("Volume")
    private Float volume;

    @JsonProperty("VolumeUM")
    @JacksonXmlCData
    private String volumeUM;

    @JsonProperty("RatedVolume")
    private Float ratedVolume;

    @JsonProperty("RatedVolumeUM")
    @JacksonXmlCData
    private String ratedVolumeUM;

    @JsonProperty("Weight")
    private Float weight;

    @JsonProperty("WeightUM")
    @JacksonXmlCData
    private String weightUM;

    @JsonProperty("RatedWeight")
    private Float ratedWeight;

    @JsonProperty("RatedWeightUM")
    @JacksonXmlCData
    private String ratedWeightUM;

    @JsonProperty("Width")
    private Float width;

    @JsonProperty("WidthUM")
    @JacksonXmlCData
    private String widthUM;

    @JsonProperty("Count2")
    private Integer count2;

    @JsonProperty("ServiceType")
    @JacksonXmlCData
    private String serviceType;

    @JsonProperty("ContainerSize")
    @JacksonXmlCData
    private String containerSize;

    @JsonProperty("ContainerTemperatureCode")
    @JacksonXmlCData
    private String containerTemperatureCode;

    @JsonProperty("ContainerType")
    @JacksonXmlCData
    private String containerType;

    @JsonProperty("PackagingType")
    @JacksonXmlCData
    private String packagingType;

    @JsonProperty("RateBasis")
    @JacksonXmlCData
    private String rateBasis;

    @JsonProperty("ShipperOwned")
    @JacksonXmlCData
    private String shipperOwned;

    @JsonProperty("StowageCode")
    @JacksonXmlCData
    private String stowageCode;

    @JsonProperty("TransShip")
    @JacksonXmlCData
    private String transShip;

    @JsonProperty("StrippingMode")
    @JacksonXmlCData
    private String strippingMode;

    @JsonProperty("StuffingMode1")
    @JacksonXmlCData
    private String stuffingMode1;

    @JsonProperty("StuffingMode2")
    @JacksonXmlCData
    private String stuffingMode2;

    @JsonProperty("InlandDist")
    private Float inlandDist;

    @JsonProperty("OriginInlandDist")
    private Float originInlandDist;

    @JsonProperty("DestinationInlandDist")
    private Float destinationInlandDist;

    @JsonProperty("OriginInlandMode")
    @JacksonXmlCData
    private String originInlandMode;

    @JsonProperty("DestinationInlandMode")
    @JacksonXmlCData
    private String destinationInlandMode;

    @JsonProperty("CarrierCode")
    @JacksonXmlCData
    private String carrierCode;

    @JsonProperty("FreightForwarderCode")
    @JacksonXmlCData
    private String freightForwarderCode;

    @JsonProperty("Origin")
    @JacksonXmlCData
    private String origin;

    @JsonProperty("OriginCode")
    @JacksonXmlCData
    private String originCode;

    @JsonProperty("OriginType")
    @JacksonXmlCData
    private String originType;

    @JsonProperty("OriginState")
    @JacksonXmlCData
    private String originState;

    @JsonProperty("OriginStateCode")
    @JacksonXmlCData
    private String originStateCode;

    @JsonProperty("OriginZip")
    @JacksonXmlCData
    private String originZip;

    @JsonProperty("OriginCountry")
    @JacksonXmlCData
    private String originCountry;

    @JsonProperty("OriginVia")
    @JacksonXmlCData
    private String originVia;

    @JsonProperty("OriginViaCode")
    @JacksonXmlCData
    private String originViaCode;

    @JsonProperty("OriginViaState")
    @JacksonXmlCData
    private String originViaState;

    @JsonProperty("OriginViaStateCode")
    @JacksonXmlCData
    private String originViaStateCode;

    @JsonProperty("OriginViaZip")
    @JacksonXmlCData
    private String originViaZip;

    @JsonProperty("OriginViaCountry")
    @JacksonXmlCData
    private String originViaCountry;

    @JsonProperty("Destination")
    @JacksonXmlCData
    private String destination;

    @JsonProperty("DestinationCode")
    @JacksonXmlCData
    private String destinationCode;

    @JsonProperty("DestinationType")
    @JacksonXmlCData
    private String destinationType;

    @JsonProperty("DestinationState")
    @JacksonXmlCData
    private String destinationState;

    @JsonProperty("DestinationStateCode")
    @JacksonXmlCData
    private String destinationStateCode;

    @JsonProperty("DestinationZip")
    @JacksonXmlCData
    private String destinationZip;

    @JsonProperty("DestinationCountry")
    @JacksonXmlCData
    private String destinationCountry;

    @JsonProperty("DestinationVia")
    @JacksonXmlCData
    private String destinationVia;

    @JsonProperty("DestinationViaCode")
    @JacksonXmlCData
    private String destinationViaCode;

    @JsonProperty("DestinationViaState")
    @JacksonXmlCData
    private String destinationViaState;

    @JsonProperty("DestinationViaStateCode")
    @JacksonXmlCData
    private String destinationViaStateCode;

    @JsonProperty("DestinationViaZip")
    @JacksonXmlCData
    private String destinationViaZip;

    @JsonProperty("DestinationViaCountry")
    @JacksonXmlCData
    private String destinationViaCountry;

    @JsonProperty("Carrier")
    @JacksonXmlCData
    private String carrier;

    @JsonProperty("TransitTime")
    @JacksonXmlCData
    private String transitTime;

    @JsonProperty("TransitTimeLocationCode")
    @JacksonXmlCData
    private String transitTimeLocationCode;

    @JsonProperty("WeightOrMeasure")
    @JacksonXmlCData
    private String weightOrMeasure;

    @JsonProperty("NumberOfContainers")
    private Integer numberOfContainers;

    @JsonProperty("TLIRate")
    private Float tliRate;

    @JsonProperty("TLIRateCurrency")
    @JacksonXmlCData
    private String tliRateCurrency;

    @JsonProperty("ModifiedBOF")
    @JacksonXmlCData
    private String modifiedBOF;

    @JsonProperty("BOFPaymentTerm")
    @JacksonXmlCData
    private String bufPaymentTerm;

    @JsonProperty("BOFInTariffCurrency")
    private Float bufInTariffCurrency;

    @JsonProperty("AdjustedBOFInTariffCurrency")
    private Float adjustedBOFInTariffCurrency;

    @JsonProperty("BOFAlternateCurrencyCode")
    @JacksonXmlCData
    private String bufAlternateCurrencyCode;

    @JsonProperty("BOFInAlternateCurrency")
    private Float bufInAlternateCurrency;

    @JsonProperty("AdjustedBOFInAlternateCurrency")
    private Float adjustedBOFInAlternateCurrency;

    @JsonProperty("Total")
    private Float total;

    @JsonProperty("PrepaidTotal")
    private Float prepaidTotal;

    @JsonProperty("CollectTotal")
    private Float collectTotal;

    @JsonProperty("AdjustedTotal")
    private Float adjustedTotal;

    @JsonProperty("AdjustedPrepaidTotal")
    private Float adjustedPrepaidTotal;

    @JsonProperty("AdjustedCollectTotal")
    private Float adjustedCollectTotal;

    @JsonProperty("MarkupDescription")
    @JacksonXmlCData
    private String markupDescription;

    @JsonProperty("ChangedLocation")
    @JacksonXmlCData
    private String changedLocation;

    @JsonProperty("ChangedServiceCode")
    @JacksonXmlCData
    private String changedServiceCode;

    @JsonProperty("ChangedCommodity")
    @JacksonXmlCData
    private String changedCommodity;

    @JsonProperty("FlexAV1")
    @JacksonXmlCData
    private String flexAV1;

    @JsonProperty("FlexAV2")
    @JacksonXmlCData
    private String flexAV2;

    @JsonProperty("FlexAV3")
    @JacksonXmlCData
    private String flexAV3;

    @JsonProperty("FlexAV4")
    @JacksonXmlCData
    private String flexAV4;

    @JsonProperty("FlexAV5")
    @JacksonXmlCData
    private String flexAV5;

    @JsonProperty("FlexAV6")
    @JacksonXmlCData
    private String flexAV6;

    @JsonProperty("FlexAV7")
    @JacksonXmlCData
    private String flexAV7;

    @JsonProperty("FlexAV8")
    @JacksonXmlCData
    private String flexAV8;

    @JsonProperty("FlexAV9")
    @JacksonXmlCData
    private String flexAV9;

    @JsonProperty("FlexAV10")
    @JacksonXmlCData
    private String flexAV10;

    @JsonProperty("CalculationErrors")
    private CalculationErrors calculationErrors;

    @JsonProperty("Rules")
    private Rules rules;

    @JsonProperty("SpecialCharges")
    private SpecialCharges specialCharges;
}
