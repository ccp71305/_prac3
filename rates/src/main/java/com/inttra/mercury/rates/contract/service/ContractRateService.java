package com.inttra.mercury.rates.contract.service;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvParser;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.contract.client.TMClient;
import com.inttra.mercury.rates.contract.model.inttra.ContractRate;
import com.inttra.mercury.rates.contract.model.inttra.FreightCalculation;
import com.inttra.mercury.rates.contract.model.tm.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.model.tm.TMContainer;
import com.inttra.mercury.rates.contract.model.tm.TMContainerDetail;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.subscription.Subscription;
import com.inttra.mercury.rates.networkservices.subscription.SubscriptionClient;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.inttra.mercury.rates.common.SharedUtil.getResourceAsString;


@Singleton
@Slf4j
public class ContractRateService {
    private static final String CARRIER_MAP_RESOURCE_FILE = "contract-rates/TMCarrierToINTTRAScac.csv";
    private static final Pattern FIVE_DIGIT_PATTERN = Pattern.compile("^\\d{1,5}$");
    private final GeographyClient geographyClient;
    private final NetworkParticipantClient networkParticipantClient;
    private final SubscriptionClient subscriptionClient;
    private final TMClient tmClient;
    private final ISOContainerToTmContainer isoContainerToTmContainer;
    private final Map<String, String> tmCarrierToInttraScacMap;

    @Inject
    public ContractRateService(GeographyClient geographyClient,
                               NetworkParticipantClient networkParticipantClient,
                               SubscriptionClient subscriptionClient,
                               TMClient tmClient,
                               ISOContainerToTmContainer isoContainerToTmContainer) {
        this.geographyClient = geographyClient;
        this.networkParticipantClient = networkParticipantClient;
        this.subscriptionClient = subscriptionClient;
        this.tmClient = tmClient;
        this.isoContainerToTmContainer = isoContainerToTmContainer;
        this.tmCarrierToInttraScacMap = createMapFromResource();
    }

    private Map<String, String> createMapFromResource() {
        String csvContent = getResourceAsString(this.getClass().getClassLoader(), CARRIER_MAP_RESOURCE_FILE);
        if (Strings.isNullOrEmpty(csvContent)) {
            throw new IllegalArgumentException("Resource file for Carrier Map is missing or empty");
        }
        try {
            Map<String, String> carrierMap = new ConcurrentHashMap<>();
            CsvMapper csvMapper = new CsvMapper();
            csvMapper.enable(CsvParser.Feature.WRAP_AS_ARRAY);
            ObjectReader oReader = csvMapper.readerFor(String[].class);
            MappingIterator<String[]> iterator = oReader.readValues(csvContent);
            while (iterator.hasNext()) {
                String[] values = iterator.next();
                if (values.length == 2 &&
                        !Strings.isNullOrEmpty(values[0]) &&
                        !Strings.isNullOrEmpty(values[1]) ) {
                    carrierMap.put(values[0].trim().toUpperCase(), values[1].trim());
                } else {
                    log.warn(String.format("Invalid data %s", Arrays.asList(values)));
                }
            }
            return carrierMap;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<ContractRate> getRates(Integer inttraCompanyId,
                                       String commodity,
                                       String containers,
                                       String originUnLoc,
                                       String destinationUnloc) {
        String keyword = getFirstKeyword(commodity);
        Set<TMContainerDetail> containerSet = getContainers(containers);
        Geography origin = getLocation(originUnLoc, "Origin");
        Geography destination = getLocation(destinationUnloc, "Destination");
        Subscription subscription = getSubscription(inttraCompanyId);

        return containerSet
                .parallelStream()
                .map(tmContainerDetail -> {
                    ContractRate inttraContractRate = null;
                    BatchFreightCalculationList tmRate = tmClient.submitRequest(subscription, keyword, tmContainerDetail, origin, destination);
                    if (tmRate != null) {
                        try {
                            inttraContractRate = convertTmRatesToInttraContractRates(tmRate);
                            updateInttraContractRateLocationsAndContainers(inttraContractRate, origin.getUnLocode(), destination.getUnLocode(), tmContainerDetail.getContainerISOCode());
                        } catch (Exception e) {
                            log.error("An error ocurred mapping TM Rates Response to INTTRA Contract Rate", e);
                            throw new WebApplicationException("Error processing message", e, Response.Status.INTERNAL_SERVER_ERROR);
                        }
                    }
                    return inttraContractRate;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private String getFirstKeyword(String commodity) {
        if (Strings.isNullOrEmpty(commodity)) {
            return null;
        }
        return commodity.trim().split(" +")[0];
    }

    private Geography getLocation(String unloc, String locationType) {
        Geography geography = geographyClient.getLocationByUncode(unloc);
        if (geography == null) {
            throw new WebApplicationException(String.format("%s has an invalid un location code %s", locationType, unloc), Response.Status.BAD_REQUEST);
        }
        return geography;
    }

    private Subscription getSubscription(Integer inttraCompanyId) {
        NetworkParticipant networkParticipant = networkParticipantClient.getByInttraCompanyId(inttraCompanyId);
        if (networkParticipant == null) {
            log.error("Network Participant is null (not found) for INTTRA Company ID {}", inttraCompanyId);
            throw new WebApplicationException("Could not find Network Participant for current user", Response.Status.NOT_FOUND);
        }

        // find subscription for current company
        Subscription subscription = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(networkParticipant.getInttraCompanyId(), true);

        // if a subscription was not found
        // AND the current networkParticipant has a global parent Id
        // AND the global parent ID does not reference itself,
        // Then get network participant for the global parent id
        if (subscription == null &&
                networkParticipant.getGlobalParentId() != null &&
                networkParticipant.getGlobalParentId() != networkParticipant.getId()) {
            NetworkParticipant parent = networkParticipantClient.getById(networkParticipant.getGlobalParentId());
            if (parent == null) {
                log.error("Network Participant is null (not found) for Global Parent Id {}", networkParticipant.getGlobalParentId());
                throw new WebApplicationException("Could not find parent network participant for current user", Response.Status.NOT_FOUND);
            }
            if (networkParticipant.getInttraCompanyId() == null) {
                log.error("Network Participant (id: {}) has a null INTTRA Company ID", networkParticipant.getId());
                throw new WebApplicationException("Could not find INTTRA Company ID", Response.Status.NOT_FOUND);
            }
            return getSubscription(parent.getInttraCompanyId());
        }

        // Validate subscription
        if (subscription == null ||
                subscription.getWebHookActions() == null ||
                subscription.getWebHookActions().isEmpty() ||
                subscription.getWebHookActions().get(0) == null ||
                subscription.getWebHookActions().get(0).getActionParameters() == null ||
                subscription.getWebHookActions().get(0).getActionParameters().isEmpty() ||
                Strings.isNullOrEmpty(subscription.getWebHookActions().get(0).getRefId())) {
            throw new WebApplicationException("Could not find subscription for current user", Response.Status.NOT_FOUND);
        }
        return subscription;
    }

    private Set<TMContainerDetail> getContainers(String containers) {
        if (Strings.isNullOrEmpty(containers)) {
            throw new WebApplicationException("At least one Container quantity 'x' ISO Type must be provided.", Response.Status.BAD_REQUEST);
        }
        StringBuilder errorMessage = new StringBuilder();
        Set<TMContainerDetail> containerSet = new HashSet<>();
        List<String> containerTypeQtyList = Lists.newArrayList(containers.split(",")) ;
        for (String containerQtyType : containerTypeQtyList) {
            if (Strings.isNullOrEmpty(containerQtyType)) {
                errorMessage.append("Invalid input. Missing quantity and ISO Container Code");
                continue;
            }
            String[] parts = containerQtyType.split("x",2);
            if (parts.length != 2) {
                errorMessage.append(String.format("Could not parse '%s' into quantity and ISO Container Code", containerQtyType));
                continue;
            }
            if (!FIVE_DIGIT_PATTERN.matcher(parts[0]).matches() ) {
                errorMessage.append(String.format("Quantity '%s' is invalid. Value should be a valid integer, up to 5 digits", parts[0]));
                continue;
            }
            TMContainer tmContainer =  isoContainerToTmContainer.getTMContainerFromIsoContainerCode(parts[1]);
            if (tmContainer == null) {
                errorMessage.append(String.format("Could not resolve ISO Container Code '%s' into a TM Container", parts[1]));
                continue;
            }
            containerSet.add(new TMContainerDetail(Integer.parseInt(parts[0]), tmContainer.getContainerType(), tmContainer.getContainerSize(), parts[1].toUpperCase()));
        }
        if (errorMessage.length() > 0) {
            throw new WebApplicationException(errorMessage.toString(), Response.Status.BAD_REQUEST);
        }
        return containerSet;
    }

    private ContractRate convertTmRatesToInttraContractRates(BatchFreightCalculationList tmRates) {
        com.inttra.mercury.rates.contract.model.tm.FreightCalculationList tmFreightCalculationList = tmRates.getFreightCalculationList();
        return createInttraContractRate(tmFreightCalculationList);
    }

    private ContractRate createInttraContractRate(com.inttra.mercury.rates.contract.model.tm.FreightCalculationList tmFreightCalculationList) {
        return ContractRate.builder()
                .referenceId(tmFreightCalculationList.getReferenceId())
                .contactName(tmFreightCalculationList.getContactName())
                .createDate(tmFreightCalculationList.getCreateDateAsLocalDate())
                .customerName(tmFreightCalculationList.getCustomerName())
                .email(tmFreightCalculationList.getEmail())
                .expirationDate(tmFreightCalculationList.getExpirationDateAsLocalDate())
                .fax(tmFreightCalculationList.getFax())
                .phone(tmFreightCalculationList.getPhone())
                .quoteNum(tmFreightCalculationList.getQuoteNum())
                .quoteState(tmFreightCalculationList.getQuoteState())
                .freightCalculations(createInttraFreightCalculationList(tmFreightCalculationList.getFreightCalculations()))
                .build();
    }

    private List<com.inttra.mercury.rates.contract.model.inttra.FreightCalculation> createInttraFreightCalculationList(com.inttra.mercury.rates.contract.model.tm.FreightCalculations tmFreightCalculations) {
        if (tmFreightCalculations == null ||
                tmFreightCalculations.getFreightCalculation() == null ||
                tmFreightCalculations.getFreightCalculation().isEmpty()) {
            return null;
        }
        return tmFreightCalculations.getFreightCalculation()
                .stream()
                .map(tmFreightCalculation -> FreightCalculation.builder()
                            .organizationNum(tmFreightCalculation.getOrganizationNum())
                            .organizationName(tmFreightCalculation.getOrganizationName())
                            .tariffID(tmFreightCalculation.getTariffID())
                            .tariffType(tmFreightCalculation.getTariffType())
                            .tariffCurrency(tmFreightCalculation.getTariffCurrency())
                            .contractName(tmFreightCalculation.getContractName())
                            .accessDate(tmFreightCalculation.getAccessDateAsLocalDate())
                            .commodityCategoryNum(tmFreightCalculation.getCommodityCategoryNum())
                            .commoditySequenceNum(tmFreightCalculation.getCommoditySequenceNum())
                            .commodityDescription(tmFreightCalculation.getCommodityDescription())
                            .tliNum(tmFreightCalculation.getTliNum())
                            .tliEffectiveDate(tmFreightCalculation.getTliEffectiveDateAsLocalDate())
                            .tliExpirationDate(tmFreightCalculation.getTliExpirationDateAsLocalDate())
                            .count1(tmFreightCalculation.getCount1())
                            .countUM(tmFreightCalculation.getCountUM())
                            .ratedCount(tmFreightCalculation.getRatedCount())
                            .ratedCountUM(tmFreightCalculation.getRatedCountUM())
                            .height(tmFreightCalculation.getHeight())
                            .heightUM(tmFreightCalculation.getHeightUM())
                            .length(tmFreightCalculation.getLength())
                            .lengthUM(tmFreightCalculation.getLengthUM())
                            .thousandBoardFeet(tmFreightCalculation.getThousandBoardFeet())
                            .ratedThousandBoard(tmFreightCalculation.getRatedThousandBoard())
                            .actualValue(tmFreightCalculation.getActualValue())
                            .ratedValue(tmFreightCalculation.getRatedValue())
                            .volume(tmFreightCalculation.getVolume())
                            .volumeUM(tmFreightCalculation.getVolumeUM())
                            .ratedVolume(tmFreightCalculation.getRatedVolume())
                            .ratedVolumeUM(tmFreightCalculation.getRatedVolumeUM())
                            .weight(tmFreightCalculation.getWeight())
                            .weightUM(tmFreightCalculation.getWeightUM())
                            .ratedWeight(tmFreightCalculation.getRatedWeight())
                            .ratedWeightUM(tmFreightCalculation.getRatedWeightUM())
                            .width(tmFreightCalculation.getWidth())
                            .widthUM(tmFreightCalculation.getWidthUM())
                            .count2(tmFreightCalculation.getCount2())
                            .serviceType(tmFreightCalculation.getServiceType())
                            .containerSize(tmFreightCalculation.getContainerSize())
                            .containerTemperatureCode(tmFreightCalculation.getContainerTemperatureCode())
                            .containerType(tmFreightCalculation.getContainerType())
                            .packagingType(tmFreightCalculation.getPackagingType())
                            .rateBasis(tmFreightCalculation.getRateBasis())
                            .shipperOwned(tmFreightCalculation.getShipperOwned())
                            .stowageCode(tmFreightCalculation.getStowageCode())
                            .transShip(tmFreightCalculation.getTransShip())
                            .strippingMode(tmFreightCalculation.getStrippingMode())
                            .stuffingMode(tmFreightCalculation.getStuffingMode())
                            .hazardCode(tmFreightCalculation.getHazardCode())
                            .inlandDist(tmFreightCalculation.getInlandDist())
                            .originInlandDist(tmFreightCalculation.getOriginInlandDist())
                            .destinationInlandDist(tmFreightCalculation.getDestinationInlandDist())
                            .originInlandMode(tmFreightCalculation.getOriginInlandMode())
                            .destinationInlandMode(tmFreightCalculation.getDestinationInlandMode())
                            .carrierCode(tmFreightCalculation.getCarrierCode())
                            .freightForwarderCode(tmFreightCalculation.getFreightForwarderCode())
                            .origin(tmFreightCalculation.getOrigin())
                            .originCode(tmFreightCalculation.getOriginCode())
                            .originType(tmFreightCalculation.getOriginType())
                            .originState(tmFreightCalculation.getOriginState())
                            .originStateCode(tmFreightCalculation.getOriginStateCode())
                            .originZip(tmFreightCalculation.getOriginZip())
                            .originCountry(tmFreightCalculation.getOriginCountry())
                            .originVia(tmFreightCalculation.getOriginVia())
                            .originViaCode(tmFreightCalculation.getOriginViaCode())
                            .originViaState(tmFreightCalculation.getOriginViaState())
                            .originViaStateCode(tmFreightCalculation.getOriginViaStateCode())
                            .originViaZip(tmFreightCalculation.getOriginViaZip())
                            .originViaCountry(tmFreightCalculation.getOriginViaCountry())
                            .destination(tmFreightCalculation.getDestination())
                            .destinationCode(tmFreightCalculation.getDestinationCode())
                            .destinationType(tmFreightCalculation.getDestinationType())
                            .destinationState(tmFreightCalculation.getDestinationState())
                            .destinationStateCode(tmFreightCalculation.getDestinationStateCode())
                            .destinationZip(tmFreightCalculation.getDestinationZip())
                            .destinationCountry(tmFreightCalculation.getDestinationCountry())
                            .destinationVia(tmFreightCalculation.getDestinationVia())
                            .destinationViaCode(tmFreightCalculation.getDestinationViaCode())
                            .destinationViaState(tmFreightCalculation.getDestinationViaState())
                            .destinationViaStateCode(tmFreightCalculation.getDestinationViaStateCode())
                            .destinationViaZip(tmFreightCalculation.getDestinationViaZip())
                            .destinationViaCountry(tmFreightCalculation.getDestinationViaCountry())
                            .incoterm(tmFreightCalculation.getIncoterm())
                            .rateType(tmFreightCalculation.getRateType())
                            .carrier(tmFreightCalculation.getCarrier())
                            .carrierScac(mapTmCarrierToInttraScac(tmFreightCalculation.getCarrier()))
                            .transitTime(tmFreightCalculation.getTransitTime())
                            .lineCode(tmFreightCalculation.getLineCode())
                            .transitTimeLocationCode(tmFreightCalculation.getTransitTimeLocationCode())
                            .vesselName(tmFreightCalculation.getVesselName())
                            .voyageNumber(tmFreightCalculation.getVoyageNumber())
                            .departureDate(tmFreightCalculation.getDepartureDateAsLocalDate())
                            .arrivalDate(tmFreightCalculation.getArrivalDateAsLocalDate())
                            .weightOrMeasure(tmFreightCalculation.getWeightOrMeasure())
                            .numberOfContainers(tmFreightCalculation.getNumberOfContainers())
                            .tliRate(tmFreightCalculation.getTliRate())
                            .tliRateCurrency(tmFreightCalculation.getTliRateCurrency())
                            .modifiedBOF(tmFreightCalculation.getModifiedBOF())
                            .bufPaymentTerm(tmFreightCalculation.getBufPaymentTerm())
                            .bufInTariffCurrency(tmFreightCalculation.getBufInTariffCurrency())
                            .adjustedBOFInTariffCurrency(tmFreightCalculation.getAdjustedBOFInTariffCurrency())
                            .bufAlternateCurrencyCode(tmFreightCalculation.getBufAlternateCurrencyCode())
                            .bufInAlternateCurrency(tmFreightCalculation.getBufInAlternateCurrency())
                            .adjustedBOFInAlternateCurrency(tmFreightCalculation.getAdjustedBOFInAlternateCurrency())
                            .total(tmFreightCalculation.getTotal())
                            .prepaidTotal(tmFreightCalculation.getPrepaidTotal())
                            .collectTotal(tmFreightCalculation.getCollectTotal())
                            .adjustedTotal(tmFreightCalculation.getAdjustedTotal())
                            .adjustedPrepaidTotal(tmFreightCalculation.getAdjustedPrepaidTotal())
                            .adjustedCollectTotal(tmFreightCalculation.getAdjustedCollectTotal())
                            .markupDescription(tmFreightCalculation.getMarkupDescription())
                            .changedLocation(tmFreightCalculation.getChangedLocation())
                            .changedServiceCode(tmFreightCalculation.getChangedServiceCode())
                            .changedCommodity(tmFreightCalculation.getChangedCommodity())
                            .flexAV1(tmFreightCalculation.getFlexAV1())
                            .flexAV2(tmFreightCalculation.getFlexAV2())
                            .flexAV3(tmFreightCalculation.getFlexAV3())
                            .flexAV4(tmFreightCalculation.getFlexAV4())
                            .flexAV5(tmFreightCalculation.getFlexAV5())
                            .flexAV6(tmFreightCalculation.getFlexAV6())
                            .flexAV7(tmFreightCalculation.getFlexAV7())
                            .flexAV8(tmFreightCalculation.getFlexAV8())
                            .flexAV9(tmFreightCalculation.getFlexAV9())
                            .flexAV10(tmFreightCalculation.getFlexAV10())
                            .calculationErrors(createInttraCalculationErrorList(tmFreightCalculation.getCalculationErrors()))
                            .rules(createInttraRuleList(tmFreightCalculation.getRules()))
                            .specialCharges(createInttraSpecialChargeList(tmFreightCalculation.getSpecialCharges()))
                            .build())
                .collect(Collectors.toList());
    }

    private String mapTmCarrierToInttraScac(String tmCarrier) {
        return tmCarrierToInttraScacMap.getOrDefault(tmCarrier.toUpperCase(), tmCarrier);
    }

    private List<com.inttra.mercury.rates.contract.model.inttra.CalculationError> createInttraCalculationErrorList(com.inttra.mercury.rates.contract.model.tm.CalculationErrors tmCalculationErrors) {
        if (tmCalculationErrors == null ||
                tmCalculationErrors.getCalculationError() == null ||
                tmCalculationErrors.getCalculationError().isEmpty()) {
            return null;
        }
        return tmCalculationErrors.getCalculationError()
                .stream()
                .map(tmCalculationError -> com.inttra.mercury.rates.contract.model.inttra.CalculationError.builder()
                        .error(tmCalculationError.getError())
                        .build())
                .collect(Collectors.toList());
    }

    private List<com.inttra.mercury.rates.contract.model.inttra.Rule> createInttraRuleList(com.inttra.mercury.rates.contract.model.tm.Rules tmRules) {
        if (tmRules == null ||
                tmRules.getRule() == null ||
                tmRules.getRule().isEmpty()) {
            return null;
        }
        return tmRules.getRule()
                .stream()
                .map(tmRule -> com.inttra.mercury.rates.contract.model.inttra.Rule.builder()
                        .organizationNum(tmRule.getOrganizationNum())
                        .organizationName(tmRule.getOrganizationName())
                        .tariffID(tmRule.getTariffID())
                        .ruleNum(tmRule.getRuleNum())
                        .subRule(tmRule.getSubRule())
                        .ruleTitle(tmRule.getRuleTitle())
                        .specialChargeID(tmRule.getSpecialChargeID())
                        .conditionNum(tmRule.getConditionNum())
                        .cycleNum(tmRule.getCycleNum())
                        .effectiveDate(tmRule.getEffectiveDateAsLocalDate())
                        .tariffCurrencyCode(tmRule.getTariffCurrencyCode())
                        .chargeAmountInTariffCurrency(tmRule.getChargeAmountInTariffCurrency())
                        .adjustedChargeAmountInTariffCurrency(tmRule.getAdjustedChargeAmountInTariffCurrency())
                        .alternateCurrencyCode(tmRule.getAlternateCurrencyCode())
                        .chargeAmountInAlternateCurrency(tmRule.getChargeAmountInAlternateCurrency())
                        .adjustedChargeAmountInAlternateCurrency(tmRule.getAdjustedChargeAmountInAlternateCurrency())
                        .addedToTotal(tmRule.getAddedToTotal())
                        .chargePaymentTerm(tmRule.getChargePaymentTerm())
                        .userDefinedCharge(tmRule.getUserDefinedCharge())
                        .modifiedCharge(tmRule.getModifiedCharge())
                        .build())
                .collect(Collectors.toList());
    }

    private List<com.inttra.mercury.rates.contract.model.inttra.SpecialCharge> createInttraSpecialChargeList(com.inttra.mercury.rates.contract.model.tm.SpecialCharges tmSpecialCharges) {
        if (tmSpecialCharges == null ||
                tmSpecialCharges.getSpecialCharge() == null ||
                tmSpecialCharges.getSpecialCharge().isEmpty()) {
            return null;
        }
        return tmSpecialCharges.getSpecialCharge()
                .stream()
                .map(tmSpecialCharge -> com.inttra.mercury.rates.contract.model.inttra.SpecialCharge.builder()
                        .addedToTotal(tmSpecialCharge.getAddedToTotal())
                        .adjustedChargeAmountInTariffCurrency(tmSpecialCharge.getAdjustedChargeAmountInTariffCurrency())
                        .alternateCurrencyCode(tmSpecialCharge.getAlternateCurrencyCode())
                        .chargeAmountInAlternateCurrency(tmSpecialCharge.getChargeAmountInAlternateCurrency())
                        .chargeAmountInTariffCurrency(tmSpecialCharge.getChargeAmountInTariffCurrency())
                        .chargePaymentTerm(tmSpecialCharge.getChargePaymentTerm())
                        .conditionNum(tmSpecialCharge.getConditionNum())
                        .cycleNum(tmSpecialCharge.getCycleNum())
                        .effectiveDate(tmSpecialCharge.getEffectiveDateAsLocalDate())
                        .modifiedCharge(tmSpecialCharge.getModifiedCharge())
                        .organizationName(tmSpecialCharge.getOrganizationName())
                        .organizationNum(tmSpecialCharge.getOrganizationNum())
                        .tariffCurrencyCode(tmSpecialCharge.getTariffCurrencyCode())
                        .tariffID(tmSpecialCharge.getTariffID())
                        .userDefinedCharge(tmSpecialCharge.getUserDefinedCharge())
                        .specialChargeNum(tmSpecialCharge.getSpecialChargeNum())
                        .specialChargeTitle(tmSpecialCharge.getSpecialChargeTitle())
                        .adjustedChargeAmountInAlternateCurrency(tmSpecialCharge.getAdjustedChargeAmountInAlternateCurrency())
                        .build())
                .collect(Collectors.toList());
    }

    private ContractRate updateInttraContractRateLocationsAndContainers(ContractRate inttraContractRate,
                                                                        String originUnloc,
                                                                        String destinationUnloc,
                                                                        String containerISOCode) {
        if (inttraContractRate.getFreightCalculations() != null) {
            inttraContractRate.getFreightCalculations().forEach(inttraRate -> {
                inttraRate.setOriginUnloc(originUnloc);
                inttraRate.setDestinationUnloc(destinationUnloc);
                inttraRate.setContainerISOCode(containerISOCode);
            });
        }
        return inttraContractRate;
    }

}
