package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class PackageEnrichment {

    @Inject
    public PackageEnrichment(){}

    public void enrichPackageLines(Contract contract, EnrichedAttributes enrichedAttributes,
                                   PackageTypeCodeType packageTypeCodeType) {

        if(contract.calcPackageDetails().size() > 0) {
            contract.calcPackageDetails().forEach(packageDetail -> {
                resolvePackageDetails(packageDetail, enrichedAttributes.getPackageTypeList(), packageTypeCodeType);
                resolveInnerPackageDetails(packageDetail, enrichedAttributes.getPackageTypeList(), packageTypeCodeType);
                resolveInnerInnerPackageDetails(packageDetail, enrichedAttributes.getPackageTypeList(), packageTypeCodeType);
            });
        }
    }


    private void enrichCargoLineOuterPackage(CargoLine cargoLine, List<PackageType> packageTypeList,
                                    PackageTypeCodeType packageTypeCodeType) {
        if(cargoLine.getOuterPackage() != null &&
            cargoLine.getOuterPackage().getPackageDetails() != null) {
            PackageDetails packageDetails = resolvePackageDetails(cargoLine.getOuterPackage().getPackageDetails()
                ,packageTypeList,packageTypeCodeType);
            cargoLine.getOuterPackage().setPackageDetails(packageDetails);
        }
    }

    private PackageDetails resolvePackageDetails(PackageDetails packageDetails,
        List<PackageType> packageTypeList,PackageTypeCodeType packageTypeCodeType) {
        // resolve only if Both Typecode and TypeValue is present and Type code is not EDI.
        // Outbound is always assumed to be EDI
        if (!Strings.isNullOrEmpty(packageDetails.getTypeCode())
                && !Strings.isNullOrEmpty(packageDetails.getTypeValue())) {
            Optional<PackageType> packageType = getPackageType(packageTypeList.stream(),
                    PackageTypeCodeType.valueOf(packageDetails.getTypeCode()), packageDetails.getTypeValue());
            packageType.ifPresent(pckageType -> {
                packageDetails.setTypeCode(packageTypeCodeType.toString());
                packageDetails.setTypeValue(pckageType.getEdifactCode());

                // Package Literal Supplementation. Only if description is missing.
                if (Strings.isNullOrEmpty(packageDetails.getTypeDescription())) {
                    packageDetails.setTypeDescription(pckageType.getShortName());
                }
            });
        }
        return packageDetails;
    }


    //Inner Package Enrichment
    private void resolveInnerPackageDetails(PackageDetails packageDetails,
                                                      List<PackageType> packageTypeList, PackageTypeCodeType packageTypeCodeType) {
        if (!Strings.isNullOrEmpty(packageDetails.getInTypeCode())
                && !Strings.isNullOrEmpty(packageDetails.getInTypeValue())) {
            Optional<PackageType> packageType = getPackageType(packageTypeList.stream(),
                    PackageTypeCodeType.valueOf(packageDetails.getInTypeCode()), packageDetails.getInTypeValue());
            packageType.ifPresent(pckageType -> {
                packageDetails.setInTypeCode(packageTypeCodeType.toString());
                packageDetails.setInTypeValue(pckageType.getEdifactCode());

                // Package Literal Supplementation. Only if description is missing.
                if (Strings.isNullOrEmpty(packageDetails.getInTypeDescription())) {
                    packageDetails.setInTypeDescription(pckageType.getShortName());
                }
            });
        }
    }

    //Inner Inner Package Enrichment
    private void resolveInnerInnerPackageDetails(PackageDetails packageDetails,
                                                           List<PackageType> packageTypeList, PackageTypeCodeType packageTypeCodeType) {
        if (!Strings.isNullOrEmpty(packageDetails.getInInTypeCode())
                && !Strings.isNullOrEmpty(packageDetails.getInInTypeValue())) {
            Optional<PackageType> packageType = getPackageType(packageTypeList.stream(),
                    PackageTypeCodeType.valueOf(packageDetails.getInInTypeCode()), packageDetails.getInInTypeValue());
            packageType.ifPresent(pckageType -> {
                packageDetails.setInInTypeCode(packageTypeCodeType.toString());
                packageDetails.setInInTypeValue(pckageType.getEdifactCode());

                // Package Literal Supplementation. Only if description is missing.
                if (Strings.isNullOrEmpty(packageDetails.getInInTypeDescription())) {
                    packageDetails.setInInTypeDescription(pckageType.getShortName());
                }
            });
        }
    }

    private Optional<PackageType> getPackageType(Stream<PackageType> packageTypeStream,
        PackageTypeCodeType packageTypeCodeType,String packageCodeValue) {
        switch (packageTypeCodeType) {
            case StandardName:
                return packageTypeStream
                    .filter(packageType -> compareStrings(packageType.getStandardName(), packageCodeValue))
                    .findFirst();
            case ShortName:
                return packageTypeStream
                    .filter(packageType -> compareStrings(packageType.getShortName(), packageCodeValue))
                    .findFirst();
            case EDI:
                return packageTypeStream
                    .filter(packageType -> compareStrings(packageType.getEdifactCode(), packageCodeValue))
                    .findFirst();
            case X12:
                return packageTypeStream
                    .filter(packageType -> compareStrings(packageType.getX12Code(), packageCodeValue))
                    .findFirst();
            case Xml:
                return packageTypeStream
                    .filter(packageType -> compareStrings(packageType.getXmlCode(), packageCodeValue))
                    .findFirst();
            default:
                return Optional.empty();
        }
    }

    private Boolean compareStrings(String strOne, String strTwo) {
        return (Strings.isNullOrEmpty(strOne) || Strings.isNullOrEmpty(strTwo)) ? false : strTwo.equalsIgnoreCase(strOne);
    }
}
