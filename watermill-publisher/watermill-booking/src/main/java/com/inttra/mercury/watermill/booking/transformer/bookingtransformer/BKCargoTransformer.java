package com.inttra.mercury.watermill.booking.transformer.bookingtransformer;

import com.e2open.watermill.proto.logistics.BookingTransaction;
import com.e2open.watermill.proto.logistics.CargoLine;
import com.e2open.watermill.proto.logistics.SplitGoodsDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.MarksAndNumber;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
import com.inttra.mercury.watermill.booking.transformer.TransformerHelper;
import com.inttra.mercury.watermill.booking.type.AcidConcentrationTypeMap;
import com.inttra.mercury.watermill.booking.type.ContactTypeMap;
import com.inttra.mercury.watermill.booking.type.DimentionTypeMap;
import com.inttra.mercury.watermill.booking.type.ExceptedQuantityMap;
import com.inttra.mercury.watermill.booking.type.GoodsClassificationTypeMap;
import com.inttra.mercury.watermill.booking.type.GoodsReferenceTypeMap;
import com.inttra.mercury.watermill.booking.type.HazmatSubstanceTypeMap;
import com.inttra.mercury.watermill.booking.type.MarinePollutantTypeMap;
import com.inttra.mercury.watermill.booking.type.PackageDangerTypeMap;
import com.inttra.mercury.watermill.booking.type.RadioactivityMeasureTypeMap;
import com.inttra.mercury.watermill.booking.type.SegregationGroupMap;
import com.inttra.mercury.watermill.booking.type.TemperatureTypeMap;
import com.inttra.mercury.watermill.booking.type.VolumeTypeMap;
import com.inttra.mercury.watermill.booking.type.WeightTypeMap;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.watermill.booking.transformer.TransformerHelper.buildDateTime;

public class BKCargoTransformer {
    public void transform(BookingTransaction.Builder bookingBuilder,
                          List<PackageDetails> packageDetails) {

        for (PackageDetails packageDetail : packageDetails) {
            CargoLine.Builder cargoLineBuilder = CargoLine.newBuilder();
            if (packageDetail.getLineNumber() != null) {
                cargoLineBuilder.setLineNumber(packageDetail.getLineNumber());
            }
            CargoLine.OuterPackage.Builder outerPackageBuilder = CargoLine.OuterPackage.newBuilder();
            CargoLine.OuterPackage.InnerPackage.Builder innerPackageBuilder = CargoLine.OuterPackage.InnerPackage.newBuilder();
            com.e2open.watermill.proto.logistics.PackageDetails packageDetailsPB;
            if(packageDetail.getPackageType()==null){
                packageDetail.setPackageType(PackageType.OUTER);
            }
            if (packageDetail.getPackageType() == PackageType.OUTER || packageDetail.getPackageType() == PackageType.SINGLELINE) {
                packageDetailsPB = buildPackageDetail(packageDetail,
                        packageDetail.getCount(),packageDetail.getTypeCode(), packageDetail.getTypeValue(), packageDetail.getTypeDescription());
                outerPackageBuilder.setPackageDetails(packageDetailsPB);

                if (packageDetail.getInTypeCode() != null || packageDetail.getInTypeDescription() !=null ) {
                    com.e2open.watermill.proto.logistics.PackageDetails packageMinDetails = buildPackageDetail(
                            packageDetail.getInCount(), packageDetail.getInTypeCode(),packageDetail.getInTypeValue(), packageDetail.getInTypeDescription());
                    innerPackageBuilder.setPackageDetails(packageMinDetails);
                }
                if (packageDetail.getInInTypeCode() != null || packageDetail.getInInTypeDescription() !=null ) {
                    com.e2open.watermill.proto.logistics.PackageDetails packageMinDetails = buildPackageDetail(
                            packageDetail.getInInCount(), packageDetail.getInInTypeCode(),packageDetail.getInInTypeValue(), packageDetail.getInInTypeDescription());
                    CargoLine.OuterPackage.InnerPackage.InnerInnerPackage innerInnerPackage =
                            CargoLine.OuterPackage.InnerPackage.InnerInnerPackage.newBuilder().setPackageDetails(packageMinDetails).build();

                    innerPackageBuilder.addInnerInnerPackage(innerInnerPackage);
                }

                if (packageDetail.getInTypeCode() != null || packageDetail.getInInTypeCode() != null || packageDetail.getInTypeDescription() !=null || packageDetail.getInInTypeDescription() !=null ) {
                    outerPackageBuilder.addInnerPackage(innerPackageBuilder.build());
                }
                cargoLineBuilder.setOuterPackage(outerPackageBuilder.build());
            }
            if (packageDetail.getPackageType() == PackageType.INNER) {
                packageDetailsPB = buildPackageDetail(packageDetail,
                        packageDetail.getInCount(),packageDetail.getInTypeCode(), packageDetail.getInTypeValue(), packageDetail.getInTypeDescription());
                innerPackageBuilder.setPackageDetails(packageDetailsPB);

                if (packageDetail.getTypeCode() != null || packageDetail.getTypeDescription() !=null) {
                    com.e2open.watermill.proto.logistics.PackageDetails packageMinDetails = buildPackageDetail(
                            packageDetail.getCount(), packageDetail.getTypeCode(),packageDetail.getTypeValue(), packageDetail.getTypeDescription());
                    outerPackageBuilder.setPackageDetails(packageMinDetails);
                }
                if (packageDetail.getInInTypeCode() != null || packageDetail.getInInTypeDescription() !=null) {
                    com.e2open.watermill.proto.logistics.PackageDetails packageMinDetails = buildPackageDetail(
                            packageDetail.getInInCount(), packageDetail.getInInTypeCode(),packageDetail.getInInTypeValue(), packageDetail.getInInTypeDescription());
                    CargoLine.OuterPackage.InnerPackage.InnerInnerPackage innerInnerPackage =
                            CargoLine.OuterPackage.InnerPackage.InnerInnerPackage.newBuilder().setPackageDetails(packageMinDetails).build();
                    innerPackageBuilder.addInnerInnerPackage(innerInnerPackage);
                }
                outerPackageBuilder.addInnerPackage(innerPackageBuilder.build());
                cargoLineBuilder.setOuterPackage(outerPackageBuilder.build());
            }
            if (packageDetail.getPackageType() == PackageType.INNERINNER) {
                packageDetailsPB = buildPackageDetail(packageDetail,
                        packageDetail.getInInCount(), packageDetail.getInInTypeCode(),packageDetail.getInInTypeValue(), packageDetail.getInInTypeDescription());
                CargoLine.OuterPackage.InnerPackage.InnerInnerPackage innerInnerPackage =
                        CargoLine.OuterPackage.InnerPackage.InnerInnerPackage.newBuilder().setPackageDetails(packageDetailsPB).build();
                innerPackageBuilder.addInnerInnerPackage(innerInnerPackage);

                if (packageDetail.getTypeCode() != null || packageDetail.getTypeDescription() !=null) {
                    com.e2open.watermill.proto.logistics.PackageDetails packageMinDetails = buildPackageDetail(
                            packageDetail.getCount(),packageDetail.getTypeCode(), packageDetail.getTypeValue(), packageDetail.getTypeDescription());
                    outerPackageBuilder.setPackageDetails(packageMinDetails);

                }
                if (packageDetail.getInTypeCode() != null || packageDetail.getInTypeDescription() !=null) {
                    com.e2open.watermill.proto.logistics.PackageDetails packageMinDetails = buildPackageDetail(
                            packageDetail.getInCount(), packageDetail.getInTypeCode(),packageDetail.getInTypeValue(), packageDetail.getInTypeDescription());
                    innerPackageBuilder.setPackageDetails(packageMinDetails);
                }
                outerPackageBuilder.addInnerPackage(innerPackageBuilder.build());
                cargoLineBuilder.setOuterPackage(outerPackageBuilder.build());
            }
            bookingBuilder.addCargo(cargoLineBuilder.build());
        }
    }

    private com.e2open.watermill.proto.logistics.PackageDetails buildPackageDetail(int count, String typeCode,String typeValue,
                                                                                   String typeDescription) {
        com.e2open.watermill.proto.logistics.PackageDetails.Builder packageDetailBuilder =
                com.e2open.watermill.proto.logistics.PackageDetails.newBuilder();
        packageDetailBuilder.setPackageCount(count);
        if (typeCode != null) {
            packageDetailBuilder.setPackageTypeCode(typeCode);
        }
        if (typeValue != null) {
            packageDetailBuilder.setPackageTypeValue(typeValue);
        }
        if (typeDescription != null) {
            packageDetailBuilder.setPackageTypeDescription(typeDescription);
        }
        return packageDetailBuilder.build();
    }

    private com.e2open.watermill.proto.logistics.PackageDetails buildPackageDetail(PackageDetails packageDetail, Integer count, String typeCode,String typeValue,
                                                                                   String typeDescription) {
        com.e2open.watermill.proto.logistics.PackageDetails.Builder packageDetailBuilder =
                com.e2open.watermill.proto.logistics.PackageDetails.newBuilder();
        if (count != null) {
            packageDetailBuilder.setPackageCount(count);
        }
        if (typeCode != null) {
            packageDetailBuilder.setPackageTypeCode(typeCode);
        }
        if(typeValue!=null){
            packageDetailBuilder.setPackageTypeValue(typeValue);
        }
        if (typeDescription != null) {
            packageDetailBuilder.setPackageTypeDescription(typeDescription);
        }
        if (packageDetail.getGoodsDescription() != null) {
            packageDetailBuilder.setGoodsDescription(packageDetail.getGoodsDescription());
        }
        if(packageDetail.getGoodsClassificationSchedBValue() !=null){
            packageDetail.setGoodsClassificationSchedBValue(packageDetail.getGoodsClassificationSchedBValue());
        }

        if (packageDetail.getGoodsClassificationType() != null && packageDetail.getGoodsClassificationValue() != null) {
            com.e2open.watermill.proto.logistics.PackageDetails.GoodsClassification goodsClassification =
                    com.e2open.watermill.proto.logistics.PackageDetails.GoodsClassification.newBuilder()
                            .setGoodsClassificationType(GoodsClassificationTypeMap.resolve(packageDetail.getGoodsClassificationType()))
                            .setGoodsClassificationValue(packageDetail.getGoodsClassificationValue())
                            .build();
            packageDetailBuilder.addGoodsClassification(goodsClassification);
        }

        Weight weight = packageDetail.getGoodsGrossWeight();
        if (weight != null) {
            packageDetailBuilder
                    .setGoodsGrossWeight(com.e2open.watermill.proto.logistics.Weight.newBuilder()
                            .setType(WeightTypeMap.resolve(weight.getWeightType())).setValue(Double.parseDouble(weight.getWeightValue())).setValueString(weight.getWeightValue()).build());
        }

        Volume volume = packageDetail.getGoodsGrossVolume();
        if (volume != null) {
            packageDetailBuilder
                    .setGoodsGrossVolume(com.e2open.watermill.proto.logistics.Volume.newBuilder()
                            .setType(VolumeTypeMap.resolve(volume.getVolumeType())).setValue(Double.parseDouble(volume.getVolumeValue())).setValueString(volume.getVolumeValue()).build());
        }
        Weight netWeight = packageDetail.getGoodsNetWeight();

        if (netWeight != null) {
            packageDetailBuilder
                    .setGoodsNetWeight(com.e2open.watermill.proto.logistics.Weight.newBuilder()
                            .setType(WeightTypeMap.resolve(netWeight.getWeightType())).setValue(Double.parseDouble(netWeight.getWeightValue())).setValueString(netWeight.getWeightValue()).build());
        }

        List<GoodsReference> goodsReferences = packageDetail.getGoodsReferences();
        if (goodsReferences != null) {
            transformGoodsReference(packageDetailBuilder, goodsReferences);
        }

        OutOfGaugeDetails outOfGaugeDetails = packageDetail.getOutOfGaugeDetails();
        if (outOfGaugeDetails != null) {
            transformOutOfGauge(packageDetailBuilder, outOfGaugeDetails);
        }

        List<DangerousGoods> dangerousGoods = packageDetail.getDangerousGoods();
        if (dangerousGoods != null) {
            transformDangerousGoods(packageDetailBuilder, dangerousGoods);
        }

        if(packageDetail.getMarksAndNumbers() !=null && !packageDetail.getMarksAndNumbers().isEmpty()){

            for(MarksAndNumber marksAndNumbers: packageDetail.getMarksAndNumbers()){
                if(marksAndNumbers !=null && marksAndNumbers.getMarks()!=null && !marksAndNumbers.getMarks().isEmpty()){
                    packageDetailBuilder.addMarksAndNumbers(com.e2open.watermill.proto.logistics.PackageDetails.MarksAndNumbers.newBuilder().addAllMarks(marksAndNumbers.getMarks()));
                }
            }
        }
        return packageDetailBuilder.build();
    }

    private void transformGoodsReference(com.e2open.watermill.proto.logistics.PackageDetails.Builder
                                                 packageDetailBuilder,
                                         List<GoodsReference> goodsReferences) {
        for (GoodsReference goodsReference : goodsReferences) {
            if(goodsReference.getType() != null && goodsReference.getValue() != null) {
                com.e2open.watermill.proto.logistics.PackageDetails.GoodsReference.Builder goodsBuilder =
                        com.e2open.watermill.proto.logistics.PackageDetails.GoodsReference.newBuilder()
                                .setReferenceType(GoodsReferenceTypeMap.resolve(goodsReference.getType()))
                                .setReferenceValue(goodsReference.getValue());
                if (goodsReference.getIssueDateLocalDateTime() != null)
                    goodsBuilder.setIssueDate(buildDateTime(goodsReference.getIssueDateLocalDateTime()));
                if (goodsReference.getExpiryDateLocalDateTime() != null)
                    goodsBuilder.setExpiryDate(buildDateTime(goodsReference.getExpiryDateLocalDateTime()));

                packageDetailBuilder.addGoodsReferences(goodsBuilder.build());
            }
        }
    }

    private void transformOutOfGauge(com.e2open.watermill.proto.logistics.PackageDetails.Builder
                                             packageDetailBuilder,
                                     OutOfGaugeDetails outOfGaugeDetails) {
        com.e2open.watermill.proto.logistics.OutOfGaugeDetails.Builder outofGuageDetailBuilder =
                com.e2open.watermill.proto.logistics.OutOfGaugeDetails.newBuilder();
        if (outOfGaugeDetails.getHeight() != null) {
            outofGuageDetailBuilder.setHeight(com.e2open.watermill.proto.logistics.Dimension.newBuilder()
                    .setType(DimentionTypeMap.resolve(outOfGaugeDetails.getHeight().getType()))
                    .setValue(outOfGaugeDetails.getHeight().getValue()));
        }
        if (outOfGaugeDetails.getLength() != null) {
            outofGuageDetailBuilder.setLength(com.e2open.watermill.proto.logistics.Dimension.newBuilder()
                    .setType(DimentionTypeMap.resolve(outOfGaugeDetails.getLength().getType()))
                    .setValue(outOfGaugeDetails.getLength().getValue()));
        }
        if (outOfGaugeDetails.getWidth() != null) {
            outofGuageDetailBuilder.setWidth(com.e2open.watermill.proto.logistics.Dimension.newBuilder()
                    .setType(DimentionTypeMap.resolve(outOfGaugeDetails.getWidth().getType()))
                    .setValue(outOfGaugeDetails.getWidth().getValue()));
        }
        packageDetailBuilder.setOutOfGaugeDetails(outofGuageDetailBuilder.build());
    }

    private void transformDangerousGoods(com.e2open.watermill.proto.logistics.PackageDetails.Builder
                                                 packageDetailBuilder,
                                         List<DangerousGoods> dangerousGoods) {
        for (DangerousGoods dangerousGood : dangerousGoods) {
            com.e2open.watermill.proto.logistics.DangerousGoods.Builder dangerousBuilder =
                    com.e2open.watermill.proto.logistics.DangerousGoods.newBuilder();
            if (dangerousGood.getCode() != null)
                dangerousBuilder.setImoClassCode(dangerousGood.getCode());
            if (dangerousGood.getImoCode1() != null)
                dangerousBuilder.setImoCode2(dangerousGood.getImoCode1());
            if (dangerousGood.getImoCode2() != null)
                dangerousBuilder.setImoCode3(dangerousGood.getImoCode2());
            if (dangerousGood.getSubstanceNumber() != null)
                dangerousBuilder.setIMDGPageNumber(dangerousGood.getSubstanceNumber());
            if (dangerousGood.getVersionNumber() != null)
                dangerousBuilder.setIMDGVersionNumber(dangerousGood.getVersionNumber());
            if (dangerousGood.getUndgNumber() != null)
                dangerousBuilder.setUNDGNumber(dangerousGood.getUndgNumber());
            if (dangerousGood.getEmsNumber() != null)
                dangerousBuilder.setEmsNumber(dangerousGood.getEmsNumber());
            if (dangerousGood.getPackageDangerType() != null) {
                dangerousBuilder.setPackageDangerType(PackageDangerTypeMap.resolve(dangerousGood.getPackageDangerType()));
            }
            if (dangerousGood.getTermCardNumber() != null)
                dangerousBuilder.setTremCardNumber(dangerousGood.getTermCardNumber());
            if (dangerousGood.getShippingName() != null)
                dangerousBuilder.setShippingName(dangerousGood.getShippingName());

            if (dangerousGood.getShipmentFlashpoint() != null) {
                dangerousBuilder.setFlashPointTemperature(com.e2open.watermill.proto.logistics.Temperature.newBuilder()
                        .setType(TemperatureTypeMap.resolve(dangerousGood.getShipmentFlashPointType()))
                        .setValue(Double.parseDouble(dangerousGood.getShipmentFlashpoint())));
            }

            if (dangerousGood.getMarinePollutant() != null) {
                dangerousBuilder.setMarinePollutant(MarinePollutantTypeMap.resolve(dangerousGood.getMarinePollutant()));
            }

            if (dangerousGood.getSubstanceType() != null) {
                dangerousBuilder.setSubstanceType(HazmatSubstanceTypeMap.resolve(dangerousGood.getSubstanceType()));
            }
            if(dangerousGood.getLimitedQuantities() !=null ){
                dangerousBuilder.setLimitedQuantitiesIndicator(dangerousGood.getLimitedQuantities());
            }
            if(dangerousGood.getInhalantHazard()!=null){

            if(StringUtils.isNotEmpty(dangerousGood.getInhalantHazard())){
                if ("Y".equalsIgnoreCase(dangerousGood.getInhalantHazard())
                        || "true".equalsIgnoreCase(dangerousGood.getInhalantHazard())
                        || "A".equalsIgnoreCase(dangerousGood.getInhalantHazard())
                        || "B".equalsIgnoreCase(dangerousGood.getInhalantHazard())
                        || "C".equalsIgnoreCase(dangerousGood.getInhalantHazard())
                ){
                    dangerousBuilder.setInhalantHazardIndicator(true);
                } else {
                    dangerousBuilder.setInhalantHazardIndicator(false);
                }
                dangerousBuilder.setInhalantHazardIndicatorCode(dangerousGood.getInhalantHazard());
            }

            }
            if(dangerousGood.getEmptyUncleanedReceptacle() !=null ){
                dangerousBuilder.setEmptyUncleanedReceptacleIndicator(dangerousGood.getEmptyUncleanedReceptacle());
            }

            if (dangerousGood.getTechnicalName() != null)
                dangerousBuilder.setTechnicalName(dangerousGood.getTechnicalName());

            if (dangerousGood.getNetNetWeight() != null && dangerousGood.getNetNetWeight().getWeightType()!=null && dangerousGood.getNetNetWeight().getWeightValue()!=null)
                dangerousBuilder.setNetWeight(com.e2open.watermill.proto.logistics.Weight.newBuilder()
                        .setType(WeightTypeMap.resolve(dangerousGood.getNetNetWeight().getWeightType()))
                        .setValue(Double.parseDouble(dangerousGood.getNetNetWeight().getWeightValue()))
                        .build());

            if (dangerousGood.getNetVolume() != null && dangerousGood.getNetVolume().getVolumeType() !=null &&  dangerousGood.getNetVolume().getVolumeValue()!=null )
                dangerousBuilder.setNetVolume(com.e2open.watermill.proto.logistics.Volume.newBuilder()
                        .setType(VolumeTypeMap.resolve(dangerousGood.getNetVolume().getVolumeType()))
                        .setValue(Double.parseDouble(dangerousGood.getNetVolume().getVolumeValue()))
                        .build());

            if (dangerousGood.getAdditionalInformation() != null)
                dangerousBuilder.setHazardousGoodsComments(dangerousGood.getAdditionalInformation());

            if (dangerousGood.getHazardInformation() != null)
                dangerousBuilder.setPlacardInformation(dangerousGood.getHazardInformation());

            if (dangerousGood.getRadioActiveAdditionalInformation() != null)
                dangerousBuilder.setRadioactiveGoodsInformation(dangerousGood.getRadioActiveAdditionalInformation());

            if (dangerousGood.getRegulatoryInformation() != null)
                dangerousBuilder.setRegulatoryInformation(dangerousGood.getRegulatoryInformation());

            if (dangerousGood.getPackagingInformation() != null)
                dangerousBuilder.setPackagingInformation(dangerousGood.getPackagingInformation());

            if (dangerousGood.getAcidConcentration() != null)
                dangerousBuilder.setAcidConcentration(com.e2open.watermill.proto.logistics.DangerousGoods.AcidConcentration.newBuilder()
                        .setType(AcidConcentrationTypeMap.resolve(dangerousGood.getAcidConcentration().getType()))
                        .setValue(dangerousGood.getAcidConcentration().getValue()));

            if (dangerousGood.getRadioactivity() != null)
                dangerousBuilder.setRadioactivity(com.e2open.watermill.proto.logistics.DangerousGoods.RadioactivityMeasure.newBuilder()
                        .setType(RadioactivityMeasureTypeMap.resolve(dangerousGood.getRadioactivity().getType()))
                        .setValue(dangerousGood.getRadioactivity().getValue()));

            List<com.inttra.mercury.booking.model.Common.Artifacts.Contact> contacts = dangerousGood.getContacts();
            if(contacts != null) {
                for (com.inttra.mercury.booking.model.Common.Artifacts.Contact dangContact : contacts) {
                    com.e2open.watermill.proto.logistics.DangerousGoods.HazardousGoodsContact.Builder builder =
                            com.e2open.watermill.proto.logistics.DangerousGoods.HazardousGoodsContact.newBuilder().setName(dangContact.getName());
                    if (dangContact.getEmails() != null)
                        builder.addAllEmails(dangContact.getEmails().stream().filter(Objects::nonNull).collect(Collectors.toList()));
                    if (dangContact.getFaxes() != null)
                        builder.addAllFaxes(dangContact.getFaxes().stream().filter(Objects::nonNull).collect(Collectors.toList()));
                    if (dangContact.getPhones() != null)
                        builder.addAllPhones(dangContact.getPhones().stream().filter(Objects::nonNull).collect(Collectors.toList()));

                    if(dangContact.getContactType()!=null){
                        builder.setContactType(ContactTypeMap.resolve(dangContact.getContactType()));
                    }
                    dangerousBuilder.addContacts(builder.build());
                }
            }

            //DGS Additions
            if (dangerousGood.getUndgNumberVariant() != null){
                dangerousBuilder.setUndgNumberVariant(dangerousGood.getUndgNumberVariant());
            }
            if(dangerousGood.getEmergencyTemperature()!=null){
                dangerousBuilder.setEmergencyTemperature(com.e2open.watermill.proto.logistics.Temperature.newBuilder()
                        .setType(TemperatureTypeMap.resolve(dangerousGood.getEmergencyTemperature().getType()))
                        .setValue(Double.parseDouble(dangerousGood.getEmergencyTemperature().getValue())));
            }

            if(dangerousGood.getControlTemperature()!=null){
                dangerousBuilder.setControlTemperature(com.e2open.watermill.proto.logistics.Temperature.newBuilder()
                        .setType(TemperatureTypeMap.resolve(dangerousGood.getControlTemperature().getType()))
                        .setValue(Double.parseDouble(dangerousGood.getControlTemperature().getValue())));
            }
            if(dangerousGood.getSadp()!=null){
                dangerousBuilder.setSadp(com.e2open.watermill.proto.logistics.Temperature.newBuilder()
                        .setType(TemperatureTypeMap.resolve(dangerousGood.getSadp().getType()))
                        .setValue(Double.parseDouble(dangerousGood.getSadp().getValue())));
            }
            if(dangerousGood.getSadt()!=null){
                dangerousBuilder.setSadt(com.e2open.watermill.proto.logistics.Temperature.newBuilder()
                        .setType(TemperatureTypeMap.resolve(dangerousGood.getSadt().getType()))
                        .setValue(Double.parseDouble(dangerousGood.getSadt().getValue())));
            }

            if (dangerousGood.getEndOfHoldingTime() != null &&  dangerousGood.getEndOfHoldingTime().getLocalDateTime() != null) {
                dangerousBuilder.setEndOfHoldingTime(TransformerHelper.buildDateTime(dangerousGood.getEndOfHoldingTime().getLocalDateTime()));
            }
            if(dangerousGood.getSegregationGroup()!=null){

                dangerousBuilder.setSegregationGroup(SegregationGroupMap.resolve(dangerousGood.getSegregationGroup()));
            }

            //Segregation groups addition
            if (dangerousGood.getSegregationGroups() != null) {
                for (SegregationGroup segregationGroup : dangerousGood.getSegregationGroups()) {
                    if (segregationGroup != null) {
                        dangerousBuilder.addSegregationGroups(SegregationGroupMap.resolve(segregationGroup));

                    }
                }

            }
            if(dangerousGood.getNaNumberApplicable() !=null){
                dangerousBuilder.setNaNumberApplicable(dangerousGood.getNaNumberApplicable());
            }
            if(dangerousGood.getReportableQuantity() !=null ){
                dangerousBuilder.setReportableQuantity(dangerousGood.getReportableQuantity());
            }
            if (dangerousGood.getEmergencyResponseGuideNumber() != null){
                dangerousBuilder.setEmergencyResponseGuideNumber(dangerousGood.getEmergencyResponseGuideNumber());
            }
            if (dangerousGood.getEmergencySupportContractReference() != null){
                dangerousBuilder.setEmergencySupportContractReference(dangerousGood.getEmergencySupportContractReference());
            }
            if (dangerousGood.getExceptedQuantity() != null){
                dangerousBuilder.setExceptedQuantity(ExceptedQuantityMap.resolve(dangerousGood.getExceptedQuantity()));
            }
            if(dangerousGood.getWaste() !=null ){
                dangerousBuilder.setWaste(dangerousGood.getWaste());
            }
            if(dangerousGood.getHot() !=null ){
                dangerousBuilder.setHot(dangerousGood.getHot());
            }

            if (dangerousGood.getSubstanceNumber() != null){
                dangerousBuilder.setSubstanceNumber(dangerousGood.getSubstanceNumber());
            }

            if (dangerousGood.getAdditionalInformation() != null){
                dangerousBuilder.setAdditionalInformation(dangerousGood.getAdditionalInformation());
            }

            if (dangerousGood.getSplitGoodsDetails() != null && !dangerousGood.getSplitGoodsDetails().isEmpty()){
                for(SplitGoodsDetails splitGoodDetail: dangerousGood.getSplitGoodsDetails()){
                    dangerousBuilder.addSplitGoodDetails(transformSplitGood(splitGoodDetail));

                }
            }
            dangerousBuilder.setTechnicalNameRequired(dangerousGood.isTechnicalNameRequired());
            packageDetailBuilder.addDangerousGoods(dangerousBuilder.build());
        }
    }

    private SplitGoodsDetail transformSplitGood(SplitGoodsDetails splitGoodDetail) {
        SplitGoodsDetail.Builder splitGoodsDetailBuilder = SplitGoodsDetail.newBuilder();

        if(splitGoodDetail.getEquipmentIdentifier()!=null){
            splitGoodsDetailBuilder.setEquipmentIdentifier(splitGoodDetail.getEquipmentIdentifier());
        }

        if(splitGoodDetail.getPackageCount()!=null){
            splitGoodsDetailBuilder.setPackageCount(splitGoodDetail.getPackageCount().toString());
        }
        if(splitGoodDetail.getGrossVolume()!=null){
            splitGoodsDetailBuilder.setGrossVolume(com.e2open.watermill.proto.logistics.Volume.newBuilder()
                    .setType(VolumeTypeMap.resolve(splitGoodDetail.getGrossVolume().getVolumeType())).setValue(Double.parseDouble(splitGoodDetail.getGrossVolume().getVolumeValue())).build());
        }
        if(splitGoodDetail.getGrossWeight()!=null){
            splitGoodsDetailBuilder.setGrossWeight(com.e2open.watermill.proto.logistics.Weight.newBuilder()
                    .setType(WeightTypeMap.resolve(splitGoodDetail.getGrossWeight().getWeightType())).setValue(Double.parseDouble(splitGoodDetail.getGrossWeight().getWeightValue())).build());
        }
        return splitGoodsDetailBuilder.build();

    }
}
