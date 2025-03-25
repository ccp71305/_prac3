package com.inttra.mercury.shippinginstruction.service;

import com.google.inject.Inject;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import com.inttra.mercury.shippinginstruction.persistence.SIInttraRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
public class SIInttraService {
    private SIInttraRepository siInttraRepository;

    @Inject
    public SIInttraService(SIInttraRepository siInttraRepository) {
       this.siInttraRepository = siInttraRepository;
    }

    public Map<String,PackageType> getPackageTypesByCodes(Set<String> codes){
        Map<String,PackageType> packageTypeCodeMap = new HashMap<String,PackageType>();
        if(codes != null && codes.size() >0) {
            List<PackageType> packageTypeList = siInttraRepository.getPackageTypesByCodes(codes);
            if (packageTypeList != null) {
                packageTypeList.forEach(x -> {
                    if (x.getAnsiCode() != null) {
                        packageTypeCodeMap.put(x.getAnsiCode(), x);
                    }
                    if (x.getEdifactCode() != null) {
                        packageTypeCodeMap.put(x.getEdifactCode(), x);
                    }
                });
            }
        }
        return  packageTypeCodeMap;
    }

    public PackageType getPackageType(String packageTypeCode){
        return siInttraRepository.getPackageType(packageTypeCode);
    }

    public SIDetailForBillOfLading findSIDetailForBillOfLading(Integer carrierId, String blNumber) {
        return siInttraRepository.findSIDetailForBillOfLading(carrierId, blNumber);
    }
}
