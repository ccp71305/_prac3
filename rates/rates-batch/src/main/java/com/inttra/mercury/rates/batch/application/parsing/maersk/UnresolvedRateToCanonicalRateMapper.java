package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.CompanyToIdLookup;
import com.inttra.mercury.rates.commons.infrastructure.MaerskAliasService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Slf4j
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

        Result<Void> combinedResult = Result.combineToVoid(effectiveFrom, effectiveUntil, moveType, containerCode,
                rateOwner, origin, destination, charges, tradeCodeName, portOfLoad, portOfDischarge);
        if (combinedResult.isFailure()) {
            return Result.failure(combinedResult.getErrors());
        } else {
            return Result.success(
                    CanonicalRate.builder()
                            .carrier(Carrier.builder().scac(key.getCarrier()).build())
                            .contractNumber(key.getContractNumber())
                            .effectiveFrom(effectiveFrom.get())
                            .effectiveUntil(effectiveUntil.get())
                            .commodityCategory(key.getCommodityName())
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
                            .tradeLaneDescription(tradeCodeNameDescriptionFrom(key.getTradeCode()))
                            .build()
            );
        }
    }

    private Result<String> moveTypeFrom(String serviceMode) {
        if (StringUtils.isBlank(serviceMode)) {
            return Result.failure("Service mode cannot be blank");
        }

        Optional<String> moveTypeOrEmpty = aliasService.getMoveType(serviceMode);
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
        return Result.success(LocalDate.parse(date, DATE_TIME_FORMATTER));
    }

    private Result<String> tradeCodeNameFrom(String tradeCode) {
        if (StringUtils.isBlank(tradeCode)) {
            return Result.failure("Cannot resolve trade code from file name");
        }

        return Result.success(tradeCode);
    }

    private String tradeCodeNameDescriptionFrom(String tradeCode) {
        return aliasService.getTradeCodeName(tradeCode).orElse(tradeCode);
    }

    private Result<CanonicalLocation> locationFrom(String unloCodeAlias) {
        if (StringUtils.isBlank(unloCodeAlias)) {
            return Result.failure("Unlo code cannot be blank");
        }

        String unloCode = aliasService.getUnlocCodeByAlias(unloCodeAlias)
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

        Optional<String> containerCodeOrEmpty = aliasService.getContainerCode(maerskContainerCode);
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
        String chargeCodeDescription = aliasService
                .getChargeCodeDescription(csvCharge.getChargeCode())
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

        return Result.success(
                CanonicalCharge.builder()
                        .code(csvCharge.getChargeCode())
                        .name(chargeCodeDescription)
                        .cost(moneyFrom(csvCharge.getCost()))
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

        Optional<String> rateBasisOrEmpty = aliasService.getRateBasis(rateBasis);
        return rateBasisOrEmpty
                .map(Result::success)
                .orElse(Result.failure("Could not resolve Maersk-specific rate basis " + rateBasis));

    }

    private Money moneyFrom(CsvCost cost) {
        return Money.builder()
                .amount(Double.parseDouble(cost.getAmount()))
                .currency(cost.getCurrency())
                .build();
    }
}
