package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.CommodityCategory;
import com.inttra.mercury.rates.commons.domain.model.Customer;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isEmpty;

@Singleton
public class CommodityCategoryValidator implements Validator<CanonicalRate, Void> {

    @Override
    public Result<Void> validate(CanonicalRate rate) {
        if (rate == null) {
            return Result.failure("Rate cannot be null");
        }

        if (isBlank(rate.getCommodityCategory())) {
            return Result.failure("Commodity category cannot be blank");
        }

        if (rate.getCommodityCategory().equalsIgnoreCase(CommodityCategory.FAK.name())) {
            return Result.success();
        }

        if (rate.getCommodityCategory().equalsIgnoreCase(CommodityCategory.NAC.name())) {
            Customer nacCustomer = rate.getNacCustomer();
            if (nacCustomer != null
                    && !(isEmpty(nacCustomer.getName()) && isEmpty(nacCustomer.getAlias()))) {
                return Result.success();
            } else {
                return Result.failure("NAC customer is missing.");
            }
        }

        return Result.failure("Unknown Commodity");
    }
}
