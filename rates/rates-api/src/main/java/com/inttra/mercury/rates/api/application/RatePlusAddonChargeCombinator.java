package com.inttra.mercury.rates.api.application;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Money;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class RatePlusAddonChargeCombinator {
    private final FxRatesProvider fxRatesProvider;

    @Inject
    public RatePlusAddonChargeCombinator(FxRatesProvider fxRatesProvider) {
        this.fxRatesProvider = fxRatesProvider;
    }

    List<CanonicalCharge> combineCharges(CanonicalRate rate, CanonicalAddon leftAddon, CanonicalAddon rightAddon) {
        List<CanonicalCharge> resultCharges = Lists.newArrayList();
        List<CanonicalCharge> rateCharges = rate.getCharges();
        Optional<CanonicalCharge> rateBaseOptional = getBaseRate(rateCharges);
        if (rateBaseOptional.isPresent()) {
            CanonicalCharge rateBase = rateBaseOptional.get();
            double leftAddonCost = convertAddonCost(rateBase, leftAddon).orElse(0D);
            double rightAddonCost = convertAddonCost(rateBase, rightAddon).orElse(0D);
            Money cost = Optional.ofNullable(rateBase.getCost()).orElse(getFxRatesConfig().getZeroCost());
            CanonicalCharge fullRateBase = rateBase.toBuilder()
                    .cost(Money.builder()
                            .amount(cost.getAmount() + leftAddonCost + rightAddonCost)
                            .currency(cost.getCurrency())
                            .build())
                    .build();
            resultCharges.add(fullRateBase);
        }

        resultCharges.addAll(getNonBaseRates(rateCharges));
        resultCharges.addAll(getNonBaseRates(leftAddon.getCharges()));
        resultCharges.addAll(getNonBaseRates(rightAddon.getCharges()));

        return resultCharges;
    }

    private Optional<Double> convertAddonCost(CanonicalCharge rateBase, CanonicalAddon addon) {
        FxRatesConfig fxRatesConfig = getFxRatesConfig();

        Optional<CanonicalCharge> addonBaseRate = getBaseRate(addon.getCharges());

        Currency rateBaseCurrency = Currency.valueOf(rateBase.getCost().getCurrency());
        Optional<Currency> addonCostCurrency = addonBaseRate
                .map(CanonicalCharge::getCost)
                .map(Money::getCurrency)
                .map(Currency::valueOf);
        Optional<Double> addonCostAmount = addonBaseRate
                .map(CanonicalCharge::getCost)
                .map(Money::getAmount);
        if (addonCostAmount.isPresent() && addonCostCurrency.isPresent()) {
            return fxRatesConfig.fxConvert(addonCostAmount.get(), addonCostCurrency.get(), rateBaseCurrency);
        }
        return Optional.empty();
    }

    private FxRatesConfig getFxRatesConfig() {
        return fxRatesProvider.getFxRatesConfig()
                    .orElseThrow(() -> new RuntimeException("No fx rates found."));
    }

    private Optional<CanonicalCharge> getBaseRate(List<CanonicalCharge> rateCharges) {
        return rateCharges.stream()
                .filter(charge -> ChargeCodes.isBaseCharge(charge.getCode()))
                .findFirst();
    }

    private List<CanonicalCharge> getNonBaseRates(List<CanonicalCharge> rateCharges) {
        return rateCharges.stream()
                .filter(charge -> !ChargeCodes.isBaseCharge(charge.getCode()))
                .collect(Collectors.toList());
    }
}
