package com.inttra.mercury.rates.application.parsing.maersk;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.domain.model.Carrier;
import com.inttra.mercury.rates.domain.model.CommodityCategory;
import com.inttra.mercury.rates.domain.model.Customer;
import com.inttra.mercury.rates.domain.model.Money;
import com.inttra.mercury.rates.domain.model.RateOwner;
import com.inttra.mercury.rates.infrastructure.AliasService;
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

    private final AliasService aliasService;

    @Inject
    public UnresolvedRateToCanonicalRateMapper(AliasService aliasService) {
        this.aliasService = aliasService;
    }

    public CanonicalRate map(UnresolvedRate unresolvedRate) {
        UnresolvedRateKey key = unresolvedRate.getKey();
        return CanonicalRate.builder()
                .carrier(Carrier.builder().scac(key.getCarrier()).build())
                .contractNumber(key.getContractNumber())
                .effectiveFrom(localDateFrom(key.getEffectiveDate()))
                .effectiveUntil(localDateFrom(key.getExpiryDate()))
                .commodityCategory(commodityCategoryFrom(key.getCommodityName()))
                .serviceName(key.getServiceMode())
                .containerType(containerCodeFrom(unresolvedRate.getContainerType()))
                .includedCommodities(key.getInclusiveSurcharges())
                .rateOwner(rateOwnerFrom(key.getCustomerName()))
                .nacCustomer(customerFrom(key.getCommodityName()).orElse(null))
                .charges(chargesFrom(unresolvedRate.getCharges()))
                .origin(locationFrom(key.getReceipt()))
                .destination(locationFrom(key.getDelivery()))
                .reeferDryUseIndicator(unresolvedRate.isNonOperatingReefer())
                .build();
    }

    private RateOwner rateOwnerFrom(String customerName) {
        if (StringUtils.isBlank(customerName)) {
            throw new RuntimeException("Customer name cannot be blank");
        }

        Optional<Integer> customerId = aliasService.getCompanyIdByName(customerName);

        if (!customerId.isPresent()) {
            throw new RuntimeException("No corresponding id found for customer " + customerName);
        }

        return RateOwner.builder()
                .name(customerName)
                .inttraCompanyId(customerId.get())
                .build();
    }

    private String commodityCategoryFrom(String commodityName) {
        if (StringUtils.isBlank(commodityName)) {
            throw new RuntimeException("Commodity name cannot be blank");
        }

        if (commodityName.equalsIgnoreCase(CommodityCategory.FAK.name())) {
            return CommodityCategory.FAK.name();
        }

        return CommodityCategory.NAC.name();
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

    private List<CanonicalCharge> chargesFrom(List<CsvCharge> csvCharges) {
        return csvCharges.stream()
                .map(this::chargeFrom)
                .collect(toList());
    }

    private CanonicalCharge chargeFrom(CsvCharge csvCharge) {
        Optional<String> chargeCodeDescription = aliasService.getChargeCodeDescription(csvCharge.getChargeCode());

        if (!chargeCodeDescription.isPresent()) {
            throw new RuntimeException("No charge code description found for Maersk code " + csvCharge.getChargeCode());
        }

        return CanonicalCharge.builder()
                .code(csvCharge.getChargeCode())
                .name(chargeCodeDescription.get())
                .cost(moneyFrom(csvCharge.getCost()))
                .rateBasis(csvCharge.getRateBasis())
                .isApplicable(true)
                .isIncluded(true)
                .build();
    }

    private Money moneyFrom(CsvCost cost) {
        return Money.builder()
                .amount(Double.parseDouble(cost.getAmount()))
                .currency(cost.getCurrency())
                .build();
    }

    private Optional<Customer> customerFrom(String commodityName) {
        if (StringUtils.isBlank(commodityName)) {
            throw new RuntimeException("Commodity name cannot be blank");
        }

        if (commodityName.equalsIgnoreCase(CommodityCategory.FAK.name())) {
            return Optional.empty();
        }

        Customer customer = Customer.builder()
                .name(commodityName)
                .build();
        return Optional.of(customer);
    }
}
