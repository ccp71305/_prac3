package com.inttra.mercury.shippinginstruction.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class SIInttraRepository {

    private final InttraSIMapper inttraMapper;

    @Inject
    public SIInttraRepository(InttraSIMapper inttraMapper) {
        this.inttraMapper = inttraMapper;
    }

    public List<PackageType> getPackageTypesByCodes(Set<String> packageTypeCode) {
       return inttraMapper.getPackageTypes(packageTypeCode);
    }

    public PackageType getPackageType(String packageTypeCode){
        PackageType packageType = inttraMapper.getPackageTypeByCode(packageTypeCode);
        if(packageType != null){
            return packageType;
        }
        return PackageType.builder().build();
    }

    public SIDetailForBillOfLading findSIDetailForBillOfLading(Integer carrierCompanyId, String blNumber) {
        return inttraMapper.findSIDetailForBillOfLading(carrierCompanyId, blNumber);
    }
}
