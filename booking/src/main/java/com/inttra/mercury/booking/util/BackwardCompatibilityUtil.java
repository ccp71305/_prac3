package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;

import java.util.List;

public class BackwardCompatibilityUtil {

    public static void mergeSegregationGroups(Contract contract){
        List<PackageDetails> packageDetails = contract.calcPackageDetails();
        if(packageDetails!=null) {
            for (PackageDetails packageDetail : packageDetails) {
                if (packageDetail.hasDangerousGoods()){
                    List<DangerousGoods> dangerousGoods = packageDetail.getDangerousGoods();
                    if(dangerousGoods!=null) {
                        for (DangerousGoods dangerousGood : dangerousGoods) {
                            if(dangerousGood.getSegregationGroup()!=null){
                                if (!dangerousGood.getSegregationGroups().stream()
                                        .filter(sg -> sg.getGroupCode() == dangerousGood.getSegregationGroup().getGroupCode())
                                        .findFirst().isPresent()) {
                                    dangerousGood.getSegregationGroups().add(dangerousGood.getSegregationGroup());
                                }
                                dangerousGood.setSegregationGroup(null);
                            }
                        }
                    }
                }
            }
        }
    }
}
