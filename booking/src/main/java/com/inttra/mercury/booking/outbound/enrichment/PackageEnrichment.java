package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class PackageEnrichment {

    @Inject
    public PackageEnrichment() {
    }

    public void enrichPackageLines(Contract contract, EnrichedAttributes enrichedAttributes,
                                   PackageTypeCodeType packageTypeCodeType, Subscription subscription) {

        if (!contract.calcPackageDetails().isEmpty()) {
            contract.calcPackageDetails().forEach(packageDetail -> {
                resolvePackageDetails(packageDetail, enrichedAttributes.getPackageTypeList(), packageTypeCodeType, subscription);
                resolveInnerPackageDetails(packageDetail, enrichedAttributes.getPackageTypeList(),
                        packageTypeCodeType, subscription);
                resolveInnerInnerPackageDetails(packageDetail, enrichedAttributes.getPackageTypeList(),
                        packageTypeCodeType, subscription);
            });
        }
    }

    private void resolvePackageDetails(PackageDetails packageDetails,
                                       List<PackageType> packageTypeList, PackageTypeCodeType packageTypeCodeType, Subscription subscription) {
        // resolve only if Both Typecode and TypeValue is present and Type code is not EDI.
        // Outbound is always assumed to be EDI
        if (!Strings.isNullOrEmpty(packageDetails.getTypeCode())
                && !Strings.isNullOrEmpty(packageDetails.getTypeValue())) {
            Optional<PackageType> packageType = getPackageType(packageTypeList.stream(),
                    PackageTypeCodeType.fetchValue(packageDetails.getTypeCode()), packageDetails.getTypeValue());
            packageType.ifPresent(pckageType -> {
                packageDetails.setTypeCode(packageTypeCodeType.toString());
                if (pckageType.getImoCode() == null) {
                    packageDetails.setTypeValue(pckageType.getEdifactCode());
                } else {
                    packageDetails.setTypeValue(pckageType.getImoCode());
                    packageDetails.setTypeCode(String.valueOf(PackageTypeCodeType.IMO));
                }

                // Package Literal Supplementation. Only if description is missing.
                if (Strings.isNullOrEmpty(packageDetails.getTypeDescription())) {
                    packageDetails.setTypeDescription(pckageType.getShortName());
                }

                if (StringUtils.isNotBlank(packageDetails.getTypeDescription()) && packageDetails.getTypeDescription().length() > 35
                        && null != subscription && !subscription.getEDIActions().isEmpty()) {
                    packageDetails.setTypeDescription(packageDetails.getTypeDescription().substring(0,35));
                }
            });
        }
    }


    //Inner Package Enrichment
    private void resolveInnerPackageDetails(PackageDetails packageDetails,
                                            List<PackageType> packageTypeList,
                                            PackageTypeCodeType packageTypeCodeType, Subscription subscription) {
        if (!Strings.isNullOrEmpty(packageDetails.getInTypeCode())
                && !Strings.isNullOrEmpty(packageDetails.getInTypeValue())) {
            Optional<PackageType> packageType = getPackageType(packageTypeList.stream(),
                    PackageTypeCodeType.fetchValue(packageDetails.getInTypeCode()), packageDetails.getInTypeValue());
            packageType.ifPresent(pckageType -> {
                packageDetails.setInTypeCode(packageTypeCodeType.toString());
                if (pckageType.getImoCode() == null) {
                    packageDetails.setInTypeValue(pckageType.getEdifactCode());
                } else {
                    packageDetails.setInTypeValue(pckageType.getImoCode());
                    packageDetails.setInTypeCode(String.valueOf(PackageTypeCodeType.IMO));
                }

                // Package Literal Supplementation. Only if description is missing.
                if (Strings.isNullOrEmpty(packageDetails.getInTypeDescription())) {
                    packageDetails.setInTypeDescription(pckageType.getShortName());
                }

                if (StringUtils.isNotBlank(packageDetails.getInTypeDescription()) && packageDetails.getInTypeDescription().length() > 35
                        && null != subscription && !subscription.getEDIActions().isEmpty()) {
                    packageDetails.setInTypeDescription(packageDetails.getInTypeDescription().substring(0,35));
                }
            });
        }
    }

    //Inner Inner Package Enrichment
    private void resolveInnerInnerPackageDetails(PackageDetails packageDetails,
                                                 List<PackageType> packageTypeList,
                                                 PackageTypeCodeType packageTypeCodeType, Subscription subscription) {
        if (!Strings.isNullOrEmpty(packageDetails.getInInTypeCode())
                && !Strings.isNullOrEmpty(packageDetails.getInInTypeValue())) {
            Optional<PackageType> packageType = getPackageType(packageTypeList.stream(),
                    PackageTypeCodeType.fetchValue(packageDetails.getInInTypeCode()), packageDetails.getInInTypeValue());
            packageType.ifPresent(pckageType -> {
                packageDetails.setInInTypeCode(packageTypeCodeType.toString());
                if (pckageType.getImoCode() == null) {
                    packageDetails.setInInTypeValue(pckageType.getEdifactCode());
                } else {
                    packageDetails.setInInTypeValue(pckageType.getImoCode());
                    packageDetails.setInInTypeCode(String.valueOf(PackageTypeCodeType.IMO));
                }

                // Package Literal Supplementation. Only if description is missing.
                if (Strings.isNullOrEmpty(packageDetails.getInInTypeDescription())) {
                    packageDetails.setInInTypeDescription(pckageType.getShortName());
                }
            });

            if (StringUtils.isNotBlank(packageDetails.getInInTypeDescription()) && packageDetails.getInInTypeDescription().length() > 35
                    && null != subscription && !subscription.getEDIActions().isEmpty()) {
                packageDetails.setInInTypeDescription(packageDetails.getInInTypeDescription().substring(0,35));
            }
        }
    }

    private Optional<PackageType> getPackageType(Stream<PackageType> packageTypeStream,
                                                 PackageTypeCodeType packageTypeCodeType, String packageCodeValue) {
       if(packageTypeCodeType != null) {
           switch (packageTypeCodeType) {
               case StandardName:
                   return packageTypeStream
                           .filter(packageType -> StringUtils.equals(packageType.getStandardName(), packageCodeValue))
                           .findFirst();
               case ShortName:
                   return packageTypeStream
                           .filter(packageType -> StringUtils.equals(packageType.getShortName(), packageCodeValue))
                           .findFirst();
               case EDI:
                   return packageTypeStream
                           .filter(packageType -> StringUtils.equals(packageType.getEdifactCode(), packageCodeValue))
                           .findFirst();
               case X12:
                   return packageTypeStream
                           .filter(packageType -> StringUtils.equals(packageType.getX12Code(), packageCodeValue))
                           .findFirst();
               case Xml:
                   return packageTypeStream
                           .filter(packageType -> StringUtils.equals(packageType.getXmlCode(), packageCodeValue))
                           .findFirst();
               case IMO:
                   return packageTypeStream
                           .filter(packageType -> StringUtils.equals(packageType.getImoCode(), packageCodeValue))
                           .findFirst();
               default:
                   return Optional.empty();
           }
       }else{
           return Optional.empty();
       }
    }
}