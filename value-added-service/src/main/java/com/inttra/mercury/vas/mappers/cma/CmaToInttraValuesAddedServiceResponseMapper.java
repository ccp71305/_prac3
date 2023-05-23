package com.inttra.mercury.vas.mappers.cma;

import com.google.inject.Inject;
import com.inttra.mercury.vas.client.cma.CmaAssetClient;
import com.inttra.mercury.vas.model.cma.CargoPricedVas;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.PricedVas;
import com.inttra.mercury.vas.model.cma.constants.SubscriptionMode;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceProduct;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.model.inttra.constants.RateLevel;
import com.inttra.mercury.vas.model.inttra.constants.RateType;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class CmaToInttraValuesAddedServiceResponseMapper {
    private static final String CMA_PERCENTAGE_INDICATOR = "PRC";
    private final ContainerTypeClient containerTypeClient;
    private final CmaAssetClient cmaAssetClient;

    Comparator<ValueAddedServiceProduct> valueAddedServiceProductFeatureSort =
            Comparator.comparing(ValueAddedServiceProduct::isFeatured).reversed();
    Comparator<ValueAddedServiceProduct> valueAddedServiceProductBestSellerSort =
            Comparator.comparing(ValueAddedServiceProduct::isBestSeller).reversed();
    Comparator<ValueAddedServiceProduct> valueAddedServiceProductNameSort =
            Comparator.comparing(ValueAddedServiceProduct::getName);
    Comparator<ValueAddedServiceProduct> valueAddedServiceProductSort =
            valueAddedServiceProductFeatureSort
                    .thenComparing(valueAddedServiceProductNameSort)
                    .thenComparing(valueAddedServiceProductBestSellerSort)
                    .thenComparing(valueAddedServiceProductNameSort);

    Comparator<ValueAddedServiceOffer> vasOfferRateTypeSort =
            Comparator.comparing(ValueAddedServiceOffer::getRateType, Comparator.comparing(Enum::name));
    Comparator<ValueAddedServiceOffer> vasOfferRateSort =
            Comparator.comparing(ValueAddedServiceOffer::getRate);
    Comparator<ValueAddedServiceOffer> vasOfferVariantNameSort =
            Comparator.comparing(ValueAddedServiceOffer::getVariantName);
    Comparator<ValueAddedServiceOffer> valueAddedServiceOfferSort =
            vasOfferRateTypeSort
                    .thenComparing(vasOfferRateSort)
                    .thenComparing(vasOfferVariantNameSort);

    @Inject
    public CmaToInttraValuesAddedServiceResponseMapper(ContainerTypeClient containerTypeClient,
                                                       CmaAssetClient cmaAssetClient) {
        this.containerTypeClient = containerTypeClient;
        this.cmaAssetClient = cmaAssetClient;
    }

    /**
     * Maps CMA's VAS response to an INTTRA VAS Response
     *
     * @param scacCode                         SCAC code from original request
     * @param locale                           Locale from original request
     * @param carrierValueAddedServiceResponse Response from CMA's VAS API
     * @return INTTRA's VAS Response
     */
    public ValueAddedServiceResponse mapResponse(String scacCode, String locale, CmaValueAddedServiceResponse carrierValueAddedServiceResponse) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            return ValueAddedServiceResponse
                    .builder()
                    .id(UUID.randomUUID().toString())
                    .valueAddedServiceProducts(createValueAddedServiceProducts(carrierValueAddedServiceResponse, scacCode, locale))
                    .build();
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("Mapping CMA VAS Response to INTTRA VAS Response took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    private List<ValueAddedServiceProduct> createValueAddedServiceProducts(CmaValueAddedServiceResponse carrierValueAddedServiceResponse, String scacCode, String locale) {
        MultivaluedMap<ValueAddedServiceProduct, ValueAddedServiceOffer> productOffers = new MultivaluedHashMap<>();
        if (carrierValueAddedServiceResponse.getCargoPricedVasList() != null) {
            carrierValueAddedServiceResponse.getCargoPricedVasList()
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(CargoPricedVas::isSubscribable)
                    .forEach(cmaCargoPricedVas -> {
                        //ION-2755 changing to equipment iso code as part of moving to v2 cma api
                        ContainerType containerType = containerTypeClient.getContainerType(cmaCargoPricedVas.getEquipmentIsoCode());
                        if (containerType == null) {
                            log.error("SKIPPING OFFER. Could not find matching ISO Container Code for {}", cmaCargoPricedVas.getEquipmentIsoCode());
                        } else {
                            ValueAddedServiceProduct product = buildProduct(cmaCargoPricedVas, locale, scacCode);
                            ValueAddedServiceOffer valueAddedServiceOffer = buildValueAddedServiceOffer(cmaCargoPricedVas, locale, cmaCargoPricedVas.getEquipmentIsoCode());
                            productOffers.add(product, valueAddedServiceOffer);
                        }
                    });
        }
        if (carrierValueAddedServiceResponse.getBlPricedVasList() != null) {
            carrierValueAddedServiceResponse.getBlPricedVasList()
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(PricedVas::isSubscribable)
                    .forEach(cmaPricedVas -> {
                        ValueAddedServiceProduct product = buildProduct(cmaPricedVas, locale, scacCode);
                        ValueAddedServiceOffer valueAddedServiceOffer = buildValueAddedServiceOffer(cmaPricedVas, locale, null);
                        productOffers.add(product, valueAddedServiceOffer);
                    });
        }
        return productOffers.entrySet()
                .stream()
                .map(entry -> {
                    entry.getKey().setValueAddedServiceOffers(
                            entry.getValue()
                                    .stream()
                                    .sorted(valueAddedServiceOfferSort)
                                    .collect(Collectors.toList())
                    );
                    return entry.getKey();
                })
                .sorted(valueAddedServiceProductSort)
                .collect(Collectors.toList());
    }

    private ValueAddedServiceProduct buildProduct(PricedVas cmaPricedVas, String locale, String scacCode) {
        return ValueAddedServiceProduct
                .builder()
                .scac(scacCode)
                .name(cmaPricedVas.getProductName())
                .description(cmaPricedVas.getProductDescription())
                .shortDescription(cmaPricedVas.getProductShortDescription())
                .mainImageUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getProductMainImageUrl()))
                .flyerUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getProductFlyerUrl()))
                .bestSeller(cmaPricedVas.isBestSeller())
                .contactEmail(cmaPricedVas.getContactEmail())
                .family(cmaPricedVas.getFamily())
                .featured(cmaPricedVas.isFeatured())
                .build();
    }

    private ValueAddedServiceOffer buildValueAddedServiceOffer(PricedVas cmaPricedVas, String locale, String isoContainerType) {
        return ValueAddedServiceOffer
                .builder()
                .amount(cmaPricedVas.getAmount())
                .chargeCode(cmaPricedVas.getChargeCode())
                .currencyCode(cmaPricedVas.getCurrencyCode())
                .currencyName(cmaPricedVas.getCurrencyName())
                .quantity(cmaPricedVas.getQuantity())
                .rate(cmaPricedVas.getRate())
                .rateType(CMA_PERCENTAGE_INDICATOR.equalsIgnoreCase(cmaPricedVas.getCalculationMethod())
                        ? RateType.Percentage
                        : RateType.Amount)
                .subscribable(cmaPricedVas.isSubscribable())
                .rateLevel(cmaSubscriptionModeToInttraRateLevel(cmaPricedVas.getSubscriptionMode()))
                .taxCode(cmaPricedVas.getTaxCode())
                .taxName(cmaPricedVas.getTaxName())
                .taxRate(cmaPricedVas.getTaxRate())
                .variantName(cmaPricedVas.getVariantName())
                .variantDescription(cmaPricedVas.getVariantDescription())
                .termsAndConditionsUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getTermsAndConditionsUrl()))
                .termsAndConditionsValidationRequired(cmaPricedVas.isTermsAndConditionsValidationRequired())
                .containerIsoCode(isoContainerType)
                .build();
    }

    private RateLevel cmaSubscriptionModeToInttraRateLevel(String cmaSubscriptionNMode) {
        SubscriptionMode subscriptionMode = EnumUtils.getEnumIgnoreCase(SubscriptionMode.class, cmaSubscriptionNMode);
        if (subscriptionMode == null) {
            log.warn("Could not find a valid subscription mode from CMA value {}", cmaSubscriptionNMode);
            return null;
        }
        switch (subscriptionMode) {
            case cargoline:
                return RateLevel.ContainerLine;
            case unitspercargoline:
                return RateLevel.ContainerUnits;
            case shipmentlevel:
                return RateLevel.Shipment;
            default:
                return null;
        }
    }
}

