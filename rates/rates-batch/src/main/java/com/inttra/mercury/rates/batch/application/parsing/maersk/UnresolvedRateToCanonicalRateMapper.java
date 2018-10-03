package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.model.CommodityCategory;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.CompanyToIdLookup;
import com.inttra.mercury.rates.commons.infrastructure.MaerskAliasService;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Singleton
public class UnresolvedRateToCanonicalRateMapper {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("dd-MMM-yyyy")
            .toFormatter(Locale.ENGLISH);

    private final CompanyToIdLookup companyToIdLookup;
    private final MaerskAliasService aliasService;

    @Inject
    public UnresolvedRateToCanonicalRateMapper(@CarrierBindings.MaerskSpecific CompanyToIdLookup companyToIdLookup,
                                               MaerskAliasService aliasService) {
        this.companyToIdLookup = companyToIdLookup;
        this.aliasService = aliasService;
    }

    @Timed
    public CanonicalRate map(UnresolvedRate unresolvedRate) {
        UnresolvedRateKey key = unresolvedRate.getKey();
        return CanonicalRate.builder()
                .carrier(Carrier.builder().scac(key.getCarrier()).build())
                .contractNumber(key.getContractNumber())
                .effectiveFrom(localDateFrom(key.getEffectiveDate()))
                .effectiveUntil(localDateFrom(key.getExpiryDate()))
                .commodityCategory(commodityCategoryFrom(key.getCommodityName()))
                .moveType(moveTypeFrom(key.getServiceMode()))
                .containerType(containerCodeFrom(unresolvedRate.getContainerType()))
                .rateOwner(rateOwnerFrom(key.getCustomerName()))
                .charges(chargesFrom(unresolvedRate.getCharges(), key.getInclusiveSurcharges()))
                .origin(locationFrom(key.getReceipt()))
                .destination(locationFrom(key.getDelivery()))
                .reeferDryUseIndicator(unresolvedRate.isNonOperatingReefer())
                .build();
    }

    private String moveTypeFrom(String serviceMode) {
        if (StringUtils.isBlank(serviceMode)) {
            throw new RuntimeException("Service mode cannot be blank");
        }

        Optional<String> moveType = aliasService.getMoveType(serviceMode);
        if (!moveType.isPresent()) {
            throw new RuntimeException("Could not resolve Maersk-specific move type " + serviceMode);
        }

        return moveType.get();
    }

    private RateOwner rateOwnerFrom(String customerName) {
        if (StringUtils.isBlank(customerName)) {
            throw new RuntimeException("Customer name cannot be blank");
        }

        Optional<Integer> customerId = companyToIdLookup.lookupCompanyId(customerName);

        if (!customerId.isPresent()) {
            throw new RuntimeException("No corresponding id found for customer " + customerName);
        }

        return RateOwner.builder()
                .name(customerName)
                .inttraCompanyId(customerId.get())
                .build();
    }

    private String commodityCategoryFrom(String commodityName) {
        if (commodityName != null
                && commodityName.equalsIgnoreCase(CommodityCategory.FAK.name())) {
            return CommodityCategory.FAK.name();
        }
        return "Unknown Commodity";
    }

    private LocalDate localDateFrom(String date) {
        if (StringUtils.isBlank(date)) {
            throw new RuntimeException("Date cannot be blank");
        }
        return LocalDate.parse(date, DATE_TIME_FORMATTER);
    }

    private CanonicalLocation locationFrom(String unloCodeAlias) {
        if (StringUtils.isBlank(unloCodeAlias)) {
            throw new RuntimeException("Unlo code cannot be blank");
        }

        String unloCode = aliasService.getUnlocCodeByAlias(unloCodeAlias)
                .orElse(unloCodeAlias);

        return CanonicalLocation.builder()
                .unloCode(unloCode)
                .build();
    }

    private String containerCodeFrom(String maerskContainerCode) {
        if (StringUtils.isBlank(maerskContainerCode)) {
            throw new RuntimeException("Container code cannot be blank");
        }

        Optional<String> containerCode = aliasService.getContainerCode(maerskContainerCode);

        if (!containerCode.isPresent()) {
            throw new RuntimeException("Maersk container code " + maerskContainerCode + " could not be resolved");
        }

        return containerCode.get();
    }

    private List<CanonicalCharge> chargesFrom(List<CsvCharge> csvCharges, List<String> inclusiveSurcharges) {
        return csvCharges.stream()
                .map(csvCharge -> chargeFrom(csvCharge, inclusiveSurcharges))
                .collect(toList());
    }

    private CanonicalCharge chargeFrom(CsvCharge csvCharge, List<String> inclusiveSurcharges) {
        String chargeCodeDescription = aliasService
                .getChargeCodeDescription(csvCharge.getChargeCode())
                .orElse(null);

        boolean isIncluded = inclusiveSurcharges.stream()
                .anyMatch(inclusiveSurcharge ->
                        inclusiveSurcharge.equalsIgnoreCase(csvCharge.getChargeCode())
                );

        return CanonicalCharge.builder()
                .code(csvCharge.getChargeCode())
                .name(chargeCodeDescription)
                .cost(moneyFrom(csvCharge.getCost()))
                .rateBasis(rateBasisFrom(csvCharge.getRateBasis()))
                .isApplicable(true)
                .isIncluded(isIncluded)
                .build();
    }

    private String rateBasisFrom(String rateBasis) {
        if (StringUtils.isBlank(rateBasis)) {
            throw new RuntimeException("Rate basis cannot be blank");
        }

        Optional<String> rateBasisOptional = aliasService.getRateBasis(rateBasis);
        if (!rateBasisOptional.isPresent()) {
            throw new RuntimeException("Could not resolve Maersk-specific rate basis " + rateBasis);
        }

        return rateBasisOptional.get();
    }

    private Money moneyFrom(CsvCost cost) {
        return Money.builder()
                .amount(Double.parseDouble(cost.getAmount()))
                .currency(cost.getCurrency())
                .build();
    }
}
