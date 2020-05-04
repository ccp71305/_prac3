package com.inttra.mercury.rates.contract.model.inttra;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class FreightCalculation {
    private String organizationNum;
    private String organizationName;
    private String tariffID;
    private String tariffType;
    private String tariffCurrency;
    private String contractName;

    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate accessDate;

    private String commodityCategoryNum;
    private String commoditySequenceNum;
    private String commodityDescription;
    private String tliNum;

    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate tliEffectiveDate;

    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate tliExpirationDate;

    private Float count1;
    private String countUM;
    private Float ratedCount;
    private String ratedCountUM;
    private Float height;
    private String heightUM;
    private Float length;
    private String lengthUM;
    private Float thousandBoardFeet;
    private Float ratedThousandBoard;
    private Float actualValue;
    private Float ratedValue;
    private Float volume;
    private String volumeUM;
    private Float ratedVolume;
    private String ratedVolumeUM;
    private Float weight;
    private String weightUM;
    private Float ratedWeight;
    private String ratedWeightUM;
    private Float width;
    private String widthUM;
    private Integer count2;
    private String serviceType;
    private String containerSize;
    private String containerTemperatureCode;
    private String containerType;
    private String containerISOCode;
    private String packagingType;
    private String rateBasis;
    private String shipperOwned;
    private String stowageCode;
    private String transShip;
    private String strippingMode;
    private String stuffingMode;
    private String hazardCode;
    private Float inlandDist;
    private Float originInlandDist;
    private Float destinationInlandDist;
    private String originInlandMode;
    private String destinationInlandMode;
    private String carrierCode;
    private String freightForwarderCode;
    private String origin;
    private String originUnloc;
    private String originCode;
    private String originType;
    private String originState;
    private String originStateCode;
    private String originZip;
    private String originCountry;
    private String originVia;
    private String originViaCode;
    private String originViaState;
    private String originViaStateCode;
    private String originViaZip;
    private String originViaCountry;
    private String destination;
    private String destinationUnloc;
    private String destinationCode;
    private String destinationType;
    private String destinationState;
    private String destinationStateCode;
    private String destinationZip;
    private String destinationCountry;
    private String destinationVia;
    private String destinationViaCode;
    private String destinationViaState;
    private String destinationViaStateCode;
    private String destinationViaZip;
    private String destinationViaCountry;
    private String incoterm;
    private String rateType;
    private String carrier;
    private String carrierScac;
    private String transitTime;
    private String lineCode;
    private String transitTimeLocationCode;
    private String vesselName;
    private String voyageNumber;

    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate departureDate;

    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate arrivalDate;

    private String weightOrMeasure;
    private Integer numberOfContainers;
    private Float tliRate;
    private String tliRateCurrency;
    private String modifiedBOF;
    private String bufPaymentTerm;
    private Float bufInTariffCurrency;
    private Float adjustedBOFInTariffCurrency;
    private String bufAlternateCurrencyCode;
    private Float bufInAlternateCurrency;
    private Float adjustedBOFInAlternateCurrency;
    private Float total;
    private Float prepaidTotal;
    private Float collectTotal;
    private Float adjustedTotal;
    private Float adjustedPrepaidTotal;
    private Float adjustedCollectTotal;
    private String markupDescription;
    private String changedLocation;
    private String changedServiceCode;
    private String changedCommodity;
    private String flexAV1;
    private String flexAV2;
    private String flexAV3;
    private String flexAV4;
    private String flexAV5;
    private String flexAV6;
    private String flexAV7;
    private String flexAV8;
    private String flexAV9;
    private String flexAV10;
    private List<CalculationError> calculationErrors;
    private List<Rule> rules;
    private List<SpecialCharge> specialCharges;
}
