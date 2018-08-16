package com.inttra.mercury.rates.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.v1.Rate;
import com.inttra.mercury.rates.domain.model.CalculationType;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.domain.model.Carrier;
import com.inttra.mercury.rates.domain.model.CommodityCategory;
import com.inttra.mercury.rates.domain.model.Currency;
import com.inttra.mercury.rates.domain.model.Location;
import com.inttra.mercury.rates.domain.model.Money;
import com.inttra.mercury.rates.domain.model.RateOwner;
import com.inttra.mercury.rates.infrastructure.GeographyClient;
import com.inttra.mercury.rates.infrastructure.NetworkParticipantClient;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.infrastructure.external.NetworkParticipant;

import java.util.Optional;
import java.util.function.BiFunction;

@Singleton
public class RateToCanonicalMapper implements BiFunction<RateOwnerContext, Rate, CanonicalRate> {
    private final NetworkParticipantClient networkParticipantClient;
    private final GeographyClient geographyClient;

    @Inject
    public RateToCanonicalMapper(NetworkParticipantClient networkParticipantClient, GeographyClient geographyClient) {
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
    }

    @Override
    public CanonicalRate apply(RateOwnerContext context, Rate rate) {
        Optional<NetworkParticipant> carrierByScac = networkParticipantClient.findNetworkParticipantByScac(rate.getCarrier().getScac());
        Carrier carrier = carrierByScac.map(Carrier::fromParticipant)
                .orElseThrow(() -> new RuntimeException("No carrier found: " + rate.getCarrier()));

        Location locationFrom = geographyClient.getByUnlocCode(rate.getLocationFrom().getUNLOCODE())
                .map(Location::fromGeography)
                .orElseThrow(() -> new RuntimeException("No location resolved from: " + rate.getLocationFrom()));
        Location locationTo = geographyClient.getByUnlocCode(rate.getLocationTo().getUNLOCODE())
                .map(Location::fromGeography)
                .orElseThrow(() -> new RuntimeException("No location resolved to: " + rate.getLocationTo()));

        return CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(context.getGlobalRateOwnerId())
                        .build())
                .origin(locationFrom)
                .destination(locationTo)
                .effectiveFrom(rate.getEffectiveFrom())
                .effectiveUntil(rate.getEffectiveUntil())
                .carrier(carrier)
                .calculationType(CalculationType.valueOf(rate.getCalculationType().name()))
                .commodityCategory(CommodityCategory.valueOf(rate.getCommodityCategory().getCommodityCategoryKind().name()))
                .comments(rate.getComments())
                .totalRate(Money.builder()
                        .currency(Currency.valueOf(rate.getBaseRateCurrency().name()))
                        .amount(rate.getBaseRate())
                        .build())
                .build();
    }
}
