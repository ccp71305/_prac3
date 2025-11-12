package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedService;
import com.inttra.mercury.vas.model.hapaglloyd.constants.Scope;
import com.inttra.mercury.vas.model.hapaglloyd.constants.UnitOfPrice;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceProduct;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.model.inttra.constants.RateLevel;
import com.inttra.mercury.vas.model.inttra.constants.RateType;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@NoArgsConstructor
public class HapaglloydToInttraValuesAddedServiceResponseMapper {

    public ValueAddedServiceResponse mapResponse(String scacCode, List<HapagLloydValueAddedService> hapagLloydValueAddedServiceResponse, String locale) {
        return ValueAddedServiceResponse
                .builder()
                .id(UUID.randomUUID().toString())
                .valueAddedServiceProducts(mapValueAddedServiceProducts(scacCode, hapagLloydValueAddedServiceResponse, locale))
                .build();
    }

    List<ValueAddedServiceProduct> mapValueAddedServiceProducts(String scacCode, List<HapagLloydValueAddedService> hapagLloydValueAddedServiceResponse, String locale) {

        if (hapagLloydValueAddedServiceResponse != null
                && !hapagLloydValueAddedServiceResponse.isEmpty()) {
            List<ValueAddedServiceProduct> valueAddedServiceProducts = new ArrayList<>();
            hapagLloydValueAddedServiceResponse
                    .stream()
                    .filter(Objects::nonNull)
                    .forEach(vas -> valueAddedServiceProducts.add(mapValueAddedServiceProduct(scacCode, vas, locale)));
            return valueAddedServiceProducts;
        }
        return Collections.emptyList();
    }

    ValueAddedServiceProduct mapValueAddedServiceProduct(String scacCode, HapagLloydValueAddedService hapagLloydValueAddedService, String locale) {
        return ValueAddedServiceProduct
                .builder()
                .scac(scacCode)
                .name(hapagLloydValueAddedService.getTypeName())
                .description(hapagLloydValueAddedService.getTypeLongDescription())
                .shortDescription(hapagLloydValueAddedService.getTeaser())
                .mainImageUrl(hapagLloydValueAddedService.getImageApiUrl())
                .flyerUrl(hapagLloydValueAddedService.getAdvertising())
                .valueAddedServiceOffers(Collections.singletonList(mapValueAddedServiceOffer(hapagLloydValueAddedService)))
                .build();
    }

    ValueAddedServiceOffer mapValueAddedServiceOffer(HapagLloydValueAddedService hapagLloydValueAddedService) {
        return ValueAddedServiceOffer
                .builder()
                .chargeCode(hapagLloydValueAddedService.getTypeCode().concat(hapagLloydValueAddedService.getVersion().toPlainString()))
                .variantName(hapagLloydValueAddedService.getTypeName())
                .variantDescription(hapagLloydValueAddedService.getTypeLongDescription())
                .rateLevel(getRateLevel(hapagLloydValueAddedService.getUnitOfPrice(), hapagLloydValueAddedService.getScope()))
                .rate(Double.parseDouble(hapagLloydValueAddedService.getUnitPriceAmount().toPlainString()))
                .rateType(RateType.Amount)
                .currencyCode(hapagLloydValueAddedService.getUnitPriceCurrency())
                .amount(Double.parseDouble(hapagLloydValueAddedService.getUnitPriceAmount().toPlainString()))
                .termsAndConditionsUrl(hapagLloydValueAddedService.getTermsAndConditions())
                .termsAndConditionsValidationRequired(true)
                .subscribable(true)
                .build();
    }

    private RateLevel getRateLevel(UnitOfPrice unitOfPrice, Scope scope) {
        if (UnitOfPrice.SHIPMENT.equals(unitOfPrice) && Scope.SHIPMENT.equals(scope)) {
            return RateLevel.Shipment;
        }

        if (UnitOfPrice.CONTAINER.equals(unitOfPrice) && Scope.CONTAINER.equals(scope)) {
            return RateLevel.ContainerUnits;
        }

        return RateLevel.ContainerLine;
    }

    public void mapTotals(ValueAddedServiceRequest vasRequest, ValueAddedServiceResponse valueAddedServiceResponse) {
        if (valueAddedServiceResponse.getValueAddedServiceProducts().size() > 0) {
            valueAddedServiceResponse.getValueAddedServiceProducts().forEach(product -> {
                if (product.getValueAddedServiceOffers().size() > 0) {
                    product.getValueAddedServiceOffers().forEach(offer -> {
                        offer.setContainerIsoCode(vasRequest.getContainers().get(0).getIsoCode());
                        offer.setQuantity(vasRequest.getContainers().get(0).getQuantity());
                        if (RateLevel.ContainerUnits.equals(offer.getRateLevel())) {
                            offer.setAmount(offer.getQuantity() * offer.getRate());
                        }
                    });
                }
            });
        }
    }
}
