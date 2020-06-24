package com.inttra.mercury.vas.mappers.cma;

import com.google.inject.Inject;
import com.inttra.mercury.vas.client.cma.CmaAssetClient;
import com.inttra.mercury.vas.model.cma.CargoPricedVas;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.PricedVas;
import com.inttra.mercury.vas.model.inttra.ContainerPricedOffer;
import com.inttra.mercury.vas.model.inttra.PricedOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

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
        ValueAddedServiceResponse inttraResponse = new ValueAddedServiceResponse();
        inttraResponse.setId(UUID.randomUUID().toString());
        if (carrierValueAddedServiceResponse.getCargoPricedVasList() != null) {
            inttraResponse.setContainerPricedOffers(
                    carrierValueAddedServiceResponse.getCargoPricedVasList()
                            .parallelStream()
                            .map(cmaCargoPricedVas -> createInttraContainerPricedOffer(cmaCargoPricedVas, scacCode, locale))
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList())
            );
        }
        if (carrierValueAddedServiceResponse.getBlPricedVasList() != null) {
            inttraResponse.setPricedOffers(
                    carrierValueAddedServiceResponse.getBlPricedVasList()
                            .parallelStream()
                            .map(cmaPricedVas -> createInttraPricedOffer(cmaPricedVas, scacCode, locale))
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList())
            );
        }
        return inttraResponse;
    }

    private ContainerPricedOffer createInttraContainerPricedOffer(CargoPricedVas cmaCargoPricedVas, String scacCode, String locale) {
        if (cmaCargoPricedVas == null) {
            return null;
        }
        ContainerType containerType = containerTypeClient.getContainerType(cmaCargoPricedVas.getEquipmentSizeType());
        if (containerType == null) {
            log.error("SKIPPING OFFER. Could not find matching ISO Container Code for {}", cmaCargoPricedVas.getEquipmentSizeType());
            return null;
        }
        ContainerPricedOffer inttraContainerPricedOffer = new ContainerPricedOffer();
        inttraContainerPricedOffer.setContainerIsoCode(cmaCargoPricedVas.getEquipmentSizeType());
        mapCmaPricedVasToInttraPricedVas(cmaCargoPricedVas, inttraContainerPricedOffer, scacCode, locale);
        return inttraContainerPricedOffer;
    }

    private PricedOffer createInttraPricedOffer(PricedVas cmaPricedVas, String scacCode, String locale) {
        if (cmaPricedVas == null) {
            return null;
        }
        PricedOffer inttraPricedOffer = new PricedOffer();
        mapCmaPricedVasToInttraPricedVas(cmaPricedVas, inttraPricedOffer, scacCode, locale);
        return inttraPricedOffer;
    }

    private void mapCmaPricedVasToInttraPricedVas(PricedVas cmaPricedVas, PricedOffer inttraPricedOffer, String scacCode, String locale) {
        inttraPricedOffer.setAmount(cmaPricedVas.getAmount());
        inttraPricedOffer.setBestSeller(cmaPricedVas.isBestSeller());
        inttraPricedOffer.setChargeCode(cmaPricedVas.getChargeCode());
        inttraPricedOffer.setContactEmail(cmaPricedVas.getContactEmail());
        inttraPricedOffer.setCurrencyCode(cmaPricedVas.getCurrencyCode());
        inttraPricedOffer.setCurrencyName(cmaPricedVas.getCurrencyName());
        inttraPricedOffer.setFamily(cmaPricedVas.getFamily());
        inttraPricedOffer.setFeatured(cmaPricedVas.isFeatured());
        inttraPricedOffer.setProductDescription(cmaPricedVas.getProductDescription());
        inttraPricedOffer.setProductFlyerUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getProductFlyerUrl()));
        inttraPricedOffer.setProductMainImageUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getProductMainImageUrl()));
        inttraPricedOffer.setProductName(cmaPricedVas.getProductName());
        inttraPricedOffer.setProductShortDescription(cmaPricedVas.getProductShortDescription());
        inttraPricedOffer.setQuantity(cmaPricedVas.getQuantity());
        inttraPricedOffer.setRate(cmaPricedVas.getRate());
        inttraPricedOffer.setScac(scacCode);
        inttraPricedOffer.setSubscribable(cmaPricedVas.isSubscribable());
        inttraPricedOffer.setSubscriptionMode(cmaPricedVas.getSubscriptionMode().name());
        inttraPricedOffer.setTaxCode(cmaPricedVas.getTaxCode());
        inttraPricedOffer.setTaxName(cmaPricedVas.getTaxName());
        inttraPricedOffer.setTaxRate(cmaPricedVas.getTaxRate());
        inttraPricedOffer.setTermsAndConditionsUrl(cmaAssetClient.transformToUrl(locale, cmaPricedVas.getTermsAndConditionsUrl()));
        inttraPricedOffer.setTermsAndConditionsValidationRequired(cmaPricedVas.isTermsAndConditionsValidationRequired());
        inttraPricedOffer.setVariantName(cmaPricedVas.getVariantName());
        inttraPricedOffer.setVariantDescription(cmaPricedVas.getVariantDescription());
    }
}

