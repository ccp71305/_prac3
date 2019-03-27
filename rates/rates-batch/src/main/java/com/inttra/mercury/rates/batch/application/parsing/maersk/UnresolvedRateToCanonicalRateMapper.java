package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.Predicates;
import com.inttra.mercury.rates.batch.application.spy.RateSpyFormatter;
import com.inttra.mercury.rates.batch.application.spy.RateSpyKey;
import com.inttra.mercury.rates.commons.application.aliasing.ChargeCodeToDescriptionLookup;
import com.inttra.mercury.rates.commons.application.aliasing.CompanyToIdLookup;
import com.inttra.mercury.rates.commons.application.aliasing.ContainerCodeToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.MoveTypeToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.RateBasisToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.UnlocCodeToAliasLookup;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.CommodityCategory;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Slf4j
@Singleton
public class UnresolvedRateToCanonicalRateMapper {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("dd-MMM-yyyy")
            .toFormatter(Locale.ENGLISH);
    private static final String COMMA = ",";

    private final CompanyToIdLookup companyToIdLookup;
    private final ChargeCodeToDescriptionLookup chargeCodeDescriptionService;
    private final ContainerCodeToInttraLookup containerCodeService;
    private final MoveTypeToInttraLookup moveTypeService;
    private final RateBasisToInttraLookup rateBasisService;
    private final UnlocCodeToAliasLookup unlocCodeAliasService;
    private final RateSpyFormatter rateSpyFormatter;

    @Inject
    public UnresolvedRateToCanonicalRateMapper(@CarrierBindings.MaerskSpecific CompanyToIdLookup companyToIdLookup,
                                               @CarrierBindings.MaerskSpecific ChargeCodeToDescriptionLookup chargeCodeDescriptionService,
                                               @CarrierBindings.MaerskSpecific ContainerCodeToInttraLookup containerCodeService,
                                               @CarrierBindings.MaerskSpecific MoveTypeToInttraLookup moveTypeService,
                                               @CarrierBindings.MaerskSpecific RateBasisToInttraLookup rateBasisService,
                                               @CarrierBindings.MaerskSpecific UnlocCodeToAliasLookup unlocCodeAliasService,
                                               RateSpyFormatter rateSpyFormatter) {
        this.companyToIdLookup = companyToIdLookup;
        this.chargeCodeDescriptionService = chargeCodeDescriptionService;
        this.containerCodeService = containerCodeService;
        this.moveTypeService = moveTypeService;
        this.rateBasisService = rateBasisService;
        this.unlocCodeAliasService = unlocCodeAliasService;
        this.rateSpyFormatter = rateSpyFormatter;
    }

    @Timed
    public Result<CanonicalRate> map(UnresolvedRate unresolvedRate) {
        UnresolvedRateKey key = unresolvedRate.getKey();

        Result<LocalDate> effectiveFrom = localDateFrom(key.getEffectiveDate());
        Result<LocalDate> effectiveUntil = localDateFrom(key.getExpiryDate());
        Result<String> moveType = moveTypeFrom(key.getServiceMode());
        Result<String> containerCode = containerCodeFrom(key.getContainerType());
        Result<RateOwner> rateOwner = rateOwnerFrom(key.getCustomerName());
        Result<List<CanonicalCharge>> charges = chargesFrom(unresolvedRate.getCharges(), key.getInclusiveSurcharges());
        Result<CanonicalLocation> origin = locationFrom(key.getReceipt());
        Result<CanonicalLocation> destination = locationFrom(key.getDelivery());
        Result<CanonicalLocation> portOfLoad = StringUtils.isBlank(key.getPortOfLoad())
                ? Result.success() : locationFrom(key.getPortOfLoad());
        Result<CanonicalLocation> portOfDischarge = StringUtils.isBlank(key.getPortOfDischarge())
                ? Result.success() : locationFrom(key.getPortOfDischarge());
        Result<String> tradeCodeName = tradeCodeNameFrom(key.getTradeCode());
        Result<List<String>> commodities = includedCommoditiesFrom(key.getCommodityName());
        Result<Void> isBaseChargePresent = isBaseChargePresent(unresolvedRate.getCharges());

        Result<Void> combinedResult = Result.combineToVoid(effectiveFrom, effectiveUntil, moveType, containerCode,
                rateOwner, origin, destination, charges, tradeCodeName, portOfLoad, portOfDischarge,
                commodities, isBaseChargePresent);
        if (combinedResult.isFailure()) {
            RateSpyKey rateSpyKey = RateSpyKey.builder()
                    .rateOwner(rateOwner.orElse(null))
                    .carrier(key.getCarrier() != null ? Carrier.builder().scac(key.getCarrier()).build() : null)
                    .origin(origin.orElse(null))
                    .destination(destination.orElse(null))
                    .effectiveFrom(effectiveFrom.orElse(null))
                    .effectiveUntil(effectiveUntil.orElse(null))
                    .charges(charges.orElse(null))
                    .containerType(containerCode.orElse(null))
                    .build();
            return Result.failure(rateSpyFormatter.format(rateSpyKey, combinedResult.getErrors()));
        } else {
            return Result.success(
                    CanonicalRate.builder()
                            .carrier(Carrier.builder().scac(key.getCarrier()).build())
                            .contractNumber(key.getContractNumber())
                            .effectiveFrom(effectiveFrom.get())
                            .effectiveUntil(effectiveUntil.get())
                            .commodityCategory(CommodityCategory.FAK.getCode())
                            .includedCommodities(commodities.orElse(null))
                            .moveType(moveType.get())
                            .containerType(containerCode.get())
                            .rateOwner(rateOwner.get())
                            .charges(charges.get())
                            .origin(origin.get())
                            .destination(destination.get())
                            .portOfLoad(portOfLoad.get())
                            .portOfDischarge(portOfDischarge.get())
                            .reeferDryUseIndicator(key.isNonOperatingReefer())
                            .tradeLane(tradeCodeName.get())
                            .build()
            );
        }
    }

    private Result<String> moveTypeFrom(String serviceMode) {
        if (StringUtils.isBlank(serviceMode)) {
            return Result.failure("Service mode cannot be blank");
        }

        Optional<String> moveTypeOrEmpty = moveTypeService.lookupInttraMoveType(serviceMode);
        return moveTypeOrEmpty
                .map(Result::success)
                .orElse(Result.failure("Could not resolve Maersk-specific move type " + serviceMode));

    }

    private Result<RateOwner> rateOwnerFrom(String customerName) {
        if (StringUtils.isBlank(customerName)) {
            return Result.failure("Customer name cannot be blank");
        }

        Optional<Integer> customerIdOrEmpty = companyToIdLookup.lookupCompanyId(customerName);
        return customerIdOrEmpty
                .map(customerId -> Result.success(
                        RateOwner.builder()
                                .name(customerName)
                                .inttraCompanyId(customerId)
                                .build()
                ))
                .orElse(Result.failure("No corresponding id found for customer " + customerName));

    }

    private Result<LocalDate> localDateFrom(String date) {
        if (StringUtils.isBlank(date)) {
            return Result.failure("Date cannot be blank");
        }
        try {
            return Result.success(LocalDate.parse(date, DATE_TIME_FORMATTER));
        } catch (DateTimeParseException ex) {
            return Result.failure("Could not parse as date: " + date);
        }
    }

    private Result<String> tradeCodeNameFrom(String tradeCode) {
        if (StringUtils.isBlank(tradeCode)) {
            return Result.failure("Cannot resolve trade code from file name");
        }

        return Result.success(tradeCode);
    }

    private Result<CanonicalLocation> locationFrom(String unloCodeAlias) {
        if (StringUtils.isBlank(unloCodeAlias)) {
            return Result.failure("Unlo code cannot be blank");
        }

        String unloCode = unlocCodeAliasService.lookupUnlocCodeAlias(unloCodeAlias)
                .orElse(unloCodeAlias);

        return Result.success(
                CanonicalLocation.builder()
                        .unloCode(unloCode)
                        .build()
        );
    }

    private Result<String> containerCodeFrom(String maerskContainerCode) {
        if (StringUtils.isBlank(maerskContainerCode)) {
            return Result.failure("Container code cannot be blank");
        }

        Optional<String> containerCodeOrEmpty = containerCodeService.lookupInttraChargeCode(maerskContainerCode);
        return containerCodeOrEmpty
                .map(Result::success)
                .orElse(Result.failure("Maersk container code " + maerskContainerCode + " could not be resolved"));

    }

    private Result<List<CanonicalCharge>> chargesFrom(List<CsvCharge> csvCharges, List<String> inclusiveSurcharges) {
        List<Result<CanonicalCharge>> canonicalCharges = csvCharges.stream()
                .map(csvCharge -> chargeFrom(csvCharge, inclusiveSurcharges))
                .collect(toList());
        return Result.combineToList(canonicalCharges);
    }

    private Result<CanonicalCharge> chargeFrom(CsvCharge csvCharge, List<String> inclusiveSurcharges) {
        String chargeCodeDescription = chargeCodeDescriptionService
                .lookupChargeCodeDescription(csvCharge.getChargeCode())
                .orElseGet(() -> {
                    log.info("Unknown charge code: '{}'", csvCharge.getChargeCode());
                    return null;
                });

        boolean isIncluded = inclusiveSurcharges.stream()
                .anyMatch(inclusiveSurcharge ->
                        inclusiveSurcharge.equalsIgnoreCase(csvCharge.getChargeCode())
                );

        Result<String> rateBasisOrError = rateBasisFrom(csvCharge.getRateBasis());
        if (rateBasisOrError.isFailure()) {
            return Result.failure(rateBasisOrError.getErrors());
        }

        Result<Money> moneyResult = moneyFrom(csvCharge.getCost());
        if (moneyResult.isFailure()) {
            return Result.failure(moneyResult.getErrors());
        }

        return Result.success(
                CanonicalCharge.builder()
                        .code(csvCharge.getChargeCode())
                        .name(chargeCodeDescription)
                        .cost(moneyResult.get())
                        .rateBasis(rateBasisOrError.get())
                        .isApplicable(true)
                        .isIncluded(isIncluded)
                        .build()
        );
    }

    private Result<String> rateBasisFrom(String rateBasis) {
        if (StringUtils.isBlank(rateBasis)) {
            return Result.failure("Rate basis cannot be blank");
        }

        Optional<String> rateBasisOrEmpty = rateBasisService.lookupInttraRateBasis(rateBasis);
        return rateBasisOrEmpty
                .map(Result::success)
                .orElse(Result.failure("Could not resolve Maersk-specific rate basis " + rateBasis));
    }

    private Result<Money> moneyFrom(CsvCost cost) {
        try {
            return Result.success(
                    Money.builder()
                            .amount(Double.parseDouble(cost.getAmount()))
                            .currency(cost.getCurrency())
                            .build()
            );
        } catch (NumberFormatException ex) {
            return Result.failure("Could not parse as double: " + cost.getAmount());
        }
    }

    private Result<List<String>> includedCommoditiesFrom(String csvCommodityName) {
        if (StringUtils.isBlank(csvCommodityName)) {
            return Result.success();
        } else {
            String commodityNameTrimmed = csvCommodityName.trim();
            if (CommodityCategory.NAC.getCode().equalsIgnoreCase(commodityNameTrimmed)) {
                return Result.failure("NAC is not supported for Maersk");
            } else if (CommodityCategory.FAK.getCode().equalsIgnoreCase(commodityNameTrimmed)) {
                return Result.success();
            } else {
                List<String> includedCommodities = Arrays.stream(csvCommodityName.split(COMMA))
                        .map(String::trim)
                        .filter(Predicates::isNotBlank)
                        .collect(toList());
                return Result.success(includedCommodities);
            }
        }
    }

    private Result<Void> isBaseChargePresent(List<CsvCharge> charges) {
        return charges.stream().anyMatch(charge -> Objects.equals(charge.getChargeCode(), ChargeCodes.BAS.getChargeCode()))
                ? Result.success() : Result.failure("Base charge code BAS is not present.");
    }
}
