package com.inttra.mercury.shippinginstruction.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.shippinginstruction.model.PackageType;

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

    public List<PackageType> getPackageTypeByCode(Set<String> packageTypeCode) {
       return inttraMapper.getPackageType(packageTypeCode);
    }

    public PackageType getPackageType(String packageTypeCode){
        Set<String> packageTypeCodeSet = new HashSet<String>();
        packageTypeCodeSet.add(packageTypeCode);
        List<PackageType> packageTypes = inttraMapper.getPackageType(packageTypeCodeSet);
        if(packageTypes != null && packageTypes.size() > 0){
            return packageTypes.get(0);
        }
        return PackageType.builder().build();
    }
}
