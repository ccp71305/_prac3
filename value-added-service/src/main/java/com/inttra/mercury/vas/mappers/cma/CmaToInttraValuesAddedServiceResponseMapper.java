package com.inttra.mercury.vas.mappers.cma;

import com.google.inject.Inject;
import com.inttra.mercury.vas.client.cma.CmaAssetClient;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.PricedVas;
import com.inttra.mercury.vas.model.inttra.ValueAddedService;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceProduct;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
public class CmaToInttraValuesAddedServiceResponseMapper {

    private final ContainerTypeClient containerTypeClient;
    private final CmaAssetClient cmaAssetClient;

    @Inject
    public CmaToInttraValuesAddedServiceResponseMapper(ContainerTypeClient containerTypeClient,
                                                       CmaAssetClient cmaAssetClient) {
        this.containerTypeClient = containerTypeClient;
        this.cmaAssetClient = cmaAssetClient;
    }

    /**
     * Maps CMA's VAS response to an INTTRA VAS Response
     * @param scacCode SCAC code from original request
     * @param locale Locale from original request
     * @param carrierValueAddedServiceResponse Response from CMA's VAS API
     * @return INTTRA's VAS Response
     */
    public ValueAddedServiceResponse mapResponse(String scacCode, String locale, CmaValueAddedServiceResponse carrierValueAddedServiceResponse) {
        return ValueAddedServiceResponse
                .builder()
                .id(UUID.randomUUID().toString())
                .valueAddedServices(createValueAddedServices(carrierValueAddedServiceResponse, scacCode, locale))
                .build();
    }

    private List<ValueAddedService> createValueAddedServices(CmaValueAddedServiceResponse carrierValueAddedServiceResponse, String scacCode, String locale) {
        return List.of(
                ValueAddedService.builder()
                        .scac(scacCode)
                        .valueAddedServiceOffers(createProductOffers(carrierValueAddedServiceResponse, locale))
                        .build()
        );
    }

    private MultivaluedMap<ValueAddedServiceProduct, ValueAddedServiceOffer> createProductOffers(CmaValueAddedServiceResponse carrierValueAddedServiceResponse, String locale) {
        MultivaluedMap<ValueAddedServiceProduct, ValueAddedServiceOffer> productOffers = new MultivaluedHashMap<>();
        if (carrierValueAddedServiceResponse.getCargoPricedVasList() != null) {
            carrierValueAddedServiceResponse.getCargoPricedVasList()
                    .stream()
                    .filter(Objects::nonNull)
                    .forEach(cmaCargoPricedVas -> {
                        ContainerType containerType = containerTypeClient.getContainerType(cmaCargoPricedVas.getEquipmentSizeType());
                        if (containerType == null) {
                            log.error("SKIPPING OFFER. Could not find matching ISO Container Code for {}", cmaCargoPricedVas.getEquipmentSizeType());
                        } else {
                            ValueAddedServiceProduct product = buildProduct(cmaCargoPricedVas, locale);
                            ValueAddedServiceOffer valueAddedServiceOffer = buildValueAddedServiceOffer(cmaCargoPricedVas, locale);
                            valueAddedServiceOffer.setContainerIsoCode(cmaCargoPricedVas.getEquipmentSizeType());
                            productOffers.add(product, valueAddedServiceOffer);
                        }
                    });
        }
        if (carrierValueAddedServiceResponse.getBlPricedVasList() != null) {
            carrierValueAddedServiceResponse.getBlPricedVasList()
                    .stream()
                    .filter(Objects::nonNull)
                    .forEach(cmaPricedVas -> {
                        ValueAddedServiceProduct product = buildProduct(cmaPricedVas, locale);
                        ValueAddedServiceOffer valueAddedServiceOffer = buildValueAddedServiceOffer(cmaPricedVas, locale);
                        productOffers.add(product, valueAddedServiceOffer);
                    });
        }
        return productOffers;
    }

    private ValueAddedServiceProduct buildProduct(PricedVas cmaPricedVas, String locale) {
        return ValueAddedServiceProduct
                .builder()
                .productName(cmaPricedVas.getProductName())
                .productDescription(cmaPricedVas.getProductDescription())
                .productShortDescription(cmaPricedVas.getProductShortDescription())
                .productMainImageUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getProductMainImageUrl()))
                .productFlyerUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getProductFlyerUrl()))
                .build();
    }

    private ValueAddedServiceOffer buildValueAddedServiceOffer(PricedVas cmaPricedVas, String locale) {
        return ValueAddedServiceOffer
                .builder()
                .amount(cmaPricedVas.getAmount())
                .bestSeller(cmaPricedVas.isBestSeller())
                .chargeCode(cmaPricedVas.getChargeCode())
                .contactEmail(cmaPricedVas.getContactEmail())
                .currencyCode(cmaPricedVas.getCurrencyCode())
                .currencyName(cmaPricedVas.getCurrencyName())
                .family(cmaPricedVas.getFamily())
                .featured(cmaPricedVas.isFeatured())
                .quantity(cmaPricedVas.getQuantity())
                .rate(cmaPricedVas.getRate())
                .subscribable(cmaPricedVas.isSubscribable())
                .subscriptionMode(cmaPricedVas.getSubscriptionMode().name())
                .taxCode(cmaPricedVas.getTaxCode())
                .taxName(cmaPricedVas.getTaxName())
                .taxRate(cmaPricedVas.getTaxRate())
                .termsAndConditionsUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getTermsAndConditionsUrl()))
                .termsAndConditionsValidationRequired(cmaPricedVas.isTermsAndConditionsValidationRequired())
                .variantName(cmaPricedVas.getVariantName())
                .variantDescription(cmaPricedVas.getVariantDescription())
                .build();
    }
}

