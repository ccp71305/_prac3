package com.inttra.mercury.booking.outbound.email.converter;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;

import java.util.List;

public class PackageTypeUtil {


    public static void assignCargoItemNumber(List<PackageDetails> packageTypeDetails){
        Integer cargoItemNumber = 0;
        //ASSUMPTION : List is already sorted as OUTER-->INNER-->INNER INNER
       for(PackageDetails packageDetail : packageTypeDetails){
           if(null == packageDetail.getPackageType()
                   || PackageType.OUTER == packageDetail.getPackageType()
                   || PackageType.SINGLELINE == packageDetail.getPackageType()){
                ++cargoItemNumber;
           }
            packageDetail.setCargoItemNumber(cargoItemNumber);
       }

    }




}
