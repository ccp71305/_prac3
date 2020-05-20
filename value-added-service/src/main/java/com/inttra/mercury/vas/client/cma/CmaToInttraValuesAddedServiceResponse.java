package com.inttra.mercury.vas.client.cma;

import com.google.inject.Inject;
import com.inttra.mercury.vas.client.CarrierToInttraValueAddedServiceResponseMapper;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.PricedVas;
import com.inttra.mercury.vas.model.inttra.ContainerPricedOffer;
import com.inttra.mercury.vas.model.inttra.PricedOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class CmaToInttraValuesAddedServiceResponse implements CarrierToInttraValueAddedServiceResponseMapper<CmaValueAddedServiceResponse> {

    private final ContainerTypeClient containerTypeClient;

    @Inject
    public CmaToInttraValuesAddedServiceResponse(ContainerTypeClient containerTypeClient) {
        this.containerTypeClient = containerTypeClient;
    }

    /**
     * Maps CMA's VAS response to an INTTRA VAS Response
     * @param scacCode SCAC code from original request
     * @param carrierValueAddedServiceResponse Response from CMA's VAS API
     * @return INTTRA's VAS Response
     */
    @Override
    public ValueAddedServiceResponse mapResponse(String scacCode, CmaValueAddedServiceResponse carrierValueAddedServiceResponse) {
        ValueAddedServiceResponse inttraResponse = new ValueAddedServiceResponse();
        if (carrierValueAddedServiceResponse.getCargoPricedVasList() != null) {
            inttraResponse.setContainerPricedOffers(
                    carrierValueAddedServiceResponse.getCargoPricedVasList()
                            .parallelStream()
                            .filter(Objects::nonNull)
                            .map(cmaCargoVas -> {
                                ContainerType containerType = containerTypeClient.getContainerType(cmaCargoVas.getEquipmentSizeType());
                                if (containerType == null) {
                                    log.error("SKIPPING OFFER. Could not find matching ISO Container Code for {}", cmaCargoVas.getEquipmentSizeType());
                                    return null;
                                }
                                ContainerPricedOffer inttraContainerOffer = new ContainerPricedOffer();
                                inttraContainerOffer.setContainerIsoCode(cmaCargoVas.getEquipmentSizeType());
                                mapCmaPricedVasToInttraPricedVas(cmaCargoVas, inttraContainerOffer, scacCode);
                                return inttraContainerOffer;
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList())
            );
        }
        if (carrierValueAddedServiceResponse.getBlPricedVasList() != null) {
            inttraResponse.setPricedOffers(
                    carrierValueAddedServiceResponse.getBlPricedVasList()
                            .parallelStream()
                            .filter(Objects::nonNull)
                            .map(cmaPricedVas -> {
                                PricedOffer inttraPricedOffer = new PricedOffer();
                                mapCmaPricedVasToInttraPricedVas(cmaPricedVas, inttraPricedOffer, scacCode);
                                return inttraPricedOffer;
                            })
                            .collect(Collectors.toList())
            );
        }
        return inttraResponse;
    }

    private void mapCmaPricedVasToInttraPricedVas(PricedVas cmaPricedVas, PricedOffer inttraPricedOffer, String scacCode) {
        inttraPricedOffer.setAmount(cmaPricedVas.getAmount());
        inttraPricedOffer.setBestSeller(cmaPricedVas.isBestSeller());
        inttraPricedOffer.setChargeCode(cmaPricedVas.getChargeCode());
        inttraPricedOffer.setContactEmail(cmaPricedVas.getContactEmail());
        inttraPricedOffer.setCurrencyCode(cmaPricedVas.getCurrencyCode());
        inttraPricedOffer.setCurrencyName(cmaPricedVas.getCurrencyName());
        inttraPricedOffer.setFamily(cmaPricedVas.getFamily());
        inttraPricedOffer.setFeatured(cmaPricedVas.isFeatured());
        inttraPricedOffer.setProductDescription(cmaPricedVas.getProductDescription());
        inttraPricedOffer.setProductFlyerUrl(cmaPricedVas.getProductFlyerUrl());
        inttraPricedOffer.setProductMainImageUrl(cmaPricedVas.getProductMainImageUrl());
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
        inttraPricedOffer.setTermsAndConditionsUrl(cmaPricedVas.getTermsAndConditionsUrl());
        inttraPricedOffer.setTermsAndConditionsValidationRequired(cmaPricedVas.isTermsAndConditionsValidationRequired());
    }
}    

