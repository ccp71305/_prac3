package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Predicate;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OuterPackage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class PackageEnrichment {

    @Inject
    public PackageEnrichment(){

    }

    public void enrichCargoLineOuterPackage(Contract contract, EnrichedAttributes enrichedAttributes,PackageTypeCodeType packageTypeCodeType){
        try{

            int cargoLinesCount = Optional.of(contract).map(Contract::getCargoLines).map(List::size).orElse(0);
            for (int index = 0; index < cargoLinesCount; index++) {
                contract.getCargoLines().set(index,enrichCargoLineOuterPackage
                    (contract.getCargoLines().get(index),
                        enrichedAttributes.getPackageTypeList(),
                        packageTypeCodeType));
            }
        }
        catch (Exception ex){
            throw ex;
        }
    }

    private CargoLine enrichCargoLineOuterPackage(CargoLine cargoLine,
                                                  List<PackageType> packageTypeList,
                                                  PackageTypeCodeType packageTypeCodeType) {

        if(Optional.of(cargoLine).map(CargoLine::getOuterPackage)
            .map(OuterPackage::getPackageDetails).isPresent()){
            PackageDetails packageDetails =
                ResolvePackageDetails(cargoLine.getOuterPackage().getPackageDetails(),
                packageTypeList,packageTypeCodeType);
            cargoLine.getOuterPackage().setPackageDetails(packageDetails);
        }

        return cargoLine;
    }


    private PackageDetails ResolvePackageDetails(PackageDetails packageDetails,
                                                 List<PackageType> packageTypeList,
                                                 PackageTypeCodeType packageTypeCodeType){

        // resolve only if Both Type code and TypeValue is present and Type code is not EDI.
        // Outbound is always assumed to be EDI
        if(!Strings.isNullOrEmpty(packageDetails.getTypeCode()) &&
            !Strings.isNullOrEmpty(packageDetails.getTypeValue()) &&
            !packageTypeCodeType.toString().equalsIgnoreCase(packageDetails.getTypeCode())){

            Optional<PackageType> packageType = getPackageType(packageTypeList.stream(),
                PackageTypeCodeType.valueOf(packageDetails.getTypeCode()),
                packageDetails.getTypeValue());

            if(packageType.isPresent()) {
                packageDetails.setTypeCode(packageTypeCodeType.toString());
                packageDetails.setTypeValue(packageType.get().getEdifactCode());
            }
        }

        return packageDetails;
    }

    private Optional<PackageType> getPackageType(Stream<PackageType> packageTypeStream,
                                       PackageTypeCodeType packageTypeCodeType,
                                       String packageCodeValue){

        switch (packageTypeCodeType){
            case StandardName:
                return packageTypeStream.filter(packageType ->
                    compareStrings(packageType.getStandardName(),packageCodeValue))
                    .findFirst();

            case ShortName:
                return packageTypeStream.filter(packageType ->
                    compareStrings(packageType.getShortName(),packageCodeValue))
                    .findFirst();

            case EDI:
                return packageTypeStream.filter(packageType ->
                    compareStrings(packageType.getEdifactCode(),packageCodeValue))
                    .findFirst();

            case X12:
                return packageTypeStream.filter(packageType ->
                    compareStrings(packageType.getX12Code(),packageCodeValue))
                    .findFirst();

            case Xml:
                return packageTypeStream.filter(packageType ->
                    compareStrings(packageType.getXmlCode(),packageCodeValue))
                    .findFirst();

                default:
                    return Optional.empty();
        }

    }

    private Boolean compareStrings(String strOne, String strTwo){
        if(Strings.isNullOrEmpty(strOne) || Strings.isNullOrEmpty(strTwo)){
            return false;
        }
        return strOne.equalsIgnoreCase(strOne);
    }




}
