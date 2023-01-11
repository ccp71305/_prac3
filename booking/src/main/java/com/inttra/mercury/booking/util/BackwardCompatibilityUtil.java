package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;

import java.util.ArrayList;
import java.util.List;

public class BackwardCompatibilityUtil {

    /**
     * Method to add the value present in the now unused seggregation group object
     * to the new seggregation groups list.
     * This is done to handle dgs bookings that were created with a single
     * segregation group object
     * @param contract
     */
    public static void mergeSegregationGroups(Contract contract){
        //get the package details
        List<PackageDetails> packageDetails = contract.calcPackageDetails();
        if(packageDetails!=null) {
            for (PackageDetails packageDetail : packageDetails) {
                //check if the package has dangerous goods
                if (packageDetail.hasDangerousGoods()){
                    List<DangerousGoods> dangerousGoods = packageDetail.getDangerousGoods();
                    if(dangerousGoods!=null) {
                        for (DangerousGoods dangerousGood : dangerousGoods) {
                            //check if the segregation group object has value
                            if(dangerousGood.getSegregationGroup()!=null){
                                if(dangerousGood.getSegregationGroups()!=null && !dangerousGood.getSegregationGroups().isEmpty()){
                                //check if the list already has the segregation group code present in it
                                if (!dangerousGood.getSegregationGroups().stream()
                                        .filter(sg -> sg.getGroupCode() == dangerousGood.getSegregationGroup().getGroupCode())
                                        .findFirst().isPresent()) {
                                    //add the group object to the list
                                    dangerousGood.getSegregationGroups().add(dangerousGood.getSegregationGroup());
                                }
                                }else{
                                    List<SegregationGroup> segregationGroups = new ArrayList<>();
                                    segregationGroups.add(dangerousGood.getSegregationGroup());
                                    dangerousGood.setSegregationGroups(segregationGroups);
                                }
                                //nullify the unused segregation group object
                                dangerousGood.setSegregationGroup(null);
                            }
                        }
                    }
                }
            }
        }
    }
}
