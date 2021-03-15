package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedService;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedServiceResponse;
import com.inttra.mercury.vas.model.hapaglloyd.constants.Scope;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceProduct;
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

    public ValueAddedServiceResponse mapResponse(String scacCode, HapagLloydValueAddedServiceResponse hapagLloydValueAddedServiceResponse, String locale) {
        return ValueAddedServiceResponse
                .builder()
                .id(UUID.randomUUID().toString())
                .valueAddedServiceProducts(mapValueAddedServiceProducts(scacCode, hapagLloydValueAddedServiceResponse, locale))
                .build();
    }

    List<ValueAddedServiceProduct> mapValueAddedServiceProducts(String scacCode, HapagLloydValueAddedServiceResponse hapagLloydValueAddedServiceResponse, String locale){

        if (hapagLloydValueAddedServiceResponse != null
                && hapagLloydValueAddedServiceResponse.getValueAddedServices() != null
                && hapagLloydValueAddedServiceResponse.getValueAddedServices().size() > 0) {
            List<ValueAddedServiceProduct> valueAddedServiceProducts = new ArrayList<>();
            hapagLloydValueAddedServiceResponse
                    .getValueAddedServices()
                    .stream()
                    .filter(Objects::nonNull)
                    .forEach( vas -> valueAddedServiceProducts.add(mapValueAddedServiceProduct(scacCode, vas, locale)));
            return valueAddedServiceProducts;
        }
        return  Collections.emptyList();
    }

    ValueAddedServiceProduct mapValueAddedServiceProduct(String scacCode, HapagLloydValueAddedService hapagLloydValueAddedService, String locale) {
      return  ValueAddedServiceProduct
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
                .rateLevel(getRateLevel(hapagLloydValueAddedService.getScope()))
                .rateType(RateType.Amount)
                .currencyCode(hapagLloydValueAddedService.getUnitPriceCurrency())
                .amount(Double.parseDouble(hapagLloydValueAddedService.getUnitPriceAmount().toPlainString()))
                .termsAndConditionsUrl(hapagLloydValueAddedService.getTermsAndConditions())
                .termsAndConditionsValidationRequired(true)
                .build();
    }

    RateLevel getRateLevel(Scope scope) {
        if(Scope.SHIPMENT.equals(scope)) {
            return RateLevel.Shipment;
        }
        return RateLevel.ContainerUnits;
    }
}
