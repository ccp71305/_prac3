package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.Dimension;
import com.e2open.watermill.proto.logistics.PartyDetails;
import com.e2open.watermill.proto.logistics.VentSettings;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.watermill.booking.type.AirFlowTypeMap;
import com.inttra.mercury.watermill.booking.type.AtmosphereSettingTypeMap;
import com.inttra.mercury.watermill.booking.type.DimentionTypeMap;
import com.inttra.mercury.watermill.booking.type.EquipmentReferenceTypeMap;
import com.inttra.mercury.watermill.booking.type.GasTypeMap;
import com.inttra.mercury.watermill.booking.type.HaulageDateTypeMap;
import com.inttra.mercury.watermill.booking.type.HaulagePartyTypeMap;
import com.inttra.mercury.watermill.booking.type.StowageTypeMap;
import com.inttra.mercury.watermill.booking.type.TemperatureTypeMap;
import com.inttra.mercury.watermill.booking.type.VolumeTypeMap;
import com.inttra.mercury.watermill.booking.type.WeightTypeMap;

import java.util.List;

import static com.inttra.mercury.watermill.booking.transformer.TransformerHelper.buildDateTime;

public class EquipmentTransformer {
    public void transform(BookingConfirmationTransaction.Builder confirmBuilder,
                          List<Equipment> equipments) {
        for (Equipment equipment : equipments) {
            com.e2open.watermill.proto.logistics.Equipment.Builder equipmentBuilder =
                    com.e2open.watermill.proto.logistics.Equipment.newBuilder()
                            .setEquipmentCount(equipment.getCount())
                            .setIdentifier(equipment.getIdentifierValue())
                            .setIdentifierIsActual(equipment.isIdentifierIsActual());
            com.e2open.watermill.proto.logistics.Equipment.EquipmentSizeCode equipmentSizeCode = com.e2open.watermill.proto.logistics.Equipment.EquipmentSizeCode.newBuilder()
                    .setType("ISO")
                    .setDescription(equipment.getEquipmentSizeCode().getSizeCodeDescription())
                    .setValue(equipment.getEquipmentSizeCode().getSizeCodeValue())
                    .build();
            equipmentBuilder.setEquipmentSizeCode(equipmentSizeCode);
            equipmentBuilder.setSupplierType(equipment.getSupplierType());
            equipmentBuilder.setServiceType(equipment.getServiceType());
            if (equipment.getFullIndicator() != null)
                equipmentBuilder.setFullIndicator(equipment.getFullIndicator());

            if (equipment.getNetWeight() != null) {
                com.e2open.watermill.proto.logistics.Weight weight = com.e2open.watermill.proto.logistics.Weight.newBuilder()
                        .setType(WeightTypeMap.resolve(equipment.getNetWeight().getWeightType()))
                        .setValue(Double.parseDouble(equipment.getNetWeight().getWeightValue()))
                        .build();
                equipmentBuilder.setNetWeight(weight);
            }

            if (equipment.getNetVolume() != null) {
                com.e2open.watermill.proto.logistics.Volume volume = com.e2open.watermill.proto.logistics.Volume.newBuilder()
                        .setType(VolumeTypeMap.resolve(equipment.getNetVolume().getVolumeType()))
                        .setValue(Double.parseDouble(equipment.getNetVolume().getVolumeValue()))
                        .build();
                equipmentBuilder.setNetVolume(volume);
            }

            List<EquipmentReference> equipmentReferences = equipment.getReferences();
            for (EquipmentReference equipmentReference : equipmentReferences) {
                com.e2open.watermill.proto.logistics.Equipment.EquipmentReference equipReference =
                        com.e2open.watermill.proto.logistics.Equipment.EquipmentReference.newBuilder()
                                .setReferenceType(EquipmentReferenceTypeMap.resolve(equipmentReference.getReferenceType()))
                                .setReferenceValue(equipmentReference.getEquipmentReferenceValue())
                                .build();
                equipmentBuilder.addReferences(equipReference);
            }

            List<String> equipmentComments = equipment.getComments();
            if (equipmentComments != null)
                equipmentBuilder.addAllComments(equipmentComments);

            ReeferHandling reeferHandling = equipment.getReeferHandling();

            if (reeferHandling != null) {
                com.e2open.watermill.proto.logistics.ReeferHandling.Builder reeferBuilder =
                        com.e2open.watermill.proto.logistics.ReeferHandling.newBuilder()
                                .setInactiveReeferIndicator(equipment.isNonActiveReefer());

                if (reeferHandling.isVentOpened()) {
                    reeferBuilder.setVentSetting(VentSettings.VENT_SETTINGS_OPEN);
                }
                if (equipment.getTemperature() != null) {
                    com.e2open.watermill.proto.logistics.Temperature temp = com.e2open.watermill.proto.logistics.Temperature.newBuilder()
                            .setType(TemperatureTypeMap.resolve(equipment.getTemperature().getType()))
                            .setValue(Double.parseDouble(equipment.getTemperature().getValue()))
                            .build();
                    reeferBuilder.setTemperature(temp);
                }
                if (equipment.getAirFlow() != null) {
                    com.e2open.watermill.proto.logistics.ReeferHandling.AirFlow airFlow = com.e2open.watermill.proto.logistics.ReeferHandling.AirFlow.newBuilder()
                            .setType(AirFlowTypeMap.resolve(equipment.getAirFlow().getType()))
                            .setValue(Double.parseDouble(equipment.getTemperature().getValue()))
                            .build();

                    reeferBuilder.setAirFlow(airFlow);
                }

                reeferBuilder.setHumidificationRequested(reeferHandling.isHumidity());
                reeferBuilder.setGensetRequested(reeferHandling.isGenSetRequired());
                reeferBuilder.setControlledAtmosphereRequested(reeferHandling.isEquipmentControlledAtmosphere());

                List<Atmosphere> atmosphereList = equipment.getAtmosphere();
                for (Atmosphere atmosphere : atmosphereList) {
                    com.e2open.watermill.proto.logistics.ReeferHandling.Atmosphere.Builder atmosphereBuilder
                            = com.e2open.watermill.proto.logistics.ReeferHandling.Atmosphere.newBuilder();
                    if (atmosphere.getAtmosphereSettingType() != null) {
                        atmosphereBuilder.setAtmosphereSettingType(AtmosphereSettingTypeMap.resolve(atmosphere.getAtmosphereSettingType()));
                    }
                    if (atmosphere.getGasType() != null) {
                        atmosphereBuilder.setGasType(GasTypeMap.resolve(atmosphere.getGasType()));
                    }
                    if (atmosphere.getSettingValue() != null) {
                        atmosphereBuilder.setAtmosphereSettingValue(atmosphere.getSettingValue());
                    }
                    reeferBuilder.addAtmosphereSettings(atmosphereBuilder.build());
                }

                reeferBuilder.setInTransitColdSterilizationRequested(reeferHandling.isInTransitColdSterilization());
                reeferBuilder.setUSDProbesCount(reeferHandling.getNumberOfUSDProbesForIctService());
                reeferBuilder.setReeferProbesCount(reeferHandling.getNumberOfTemperatureProbesRequested());
                reeferBuilder.setTemperatureVariance(reeferHandling.getTemperatureVariance());
                //reeferBuilder.setTemperatureControlInstructions(reeferHandling.get)


                //reeferBuilder.addAllReeferParties()
                equipmentBuilder.setReeferHandling(reeferBuilder.build());
            }

            if (equipment.getSpecialServices() != null) {
                com.e2open.watermill.proto.logistics.Equipment.SpecialServices.Builder specialServiceBuilder =
                        com.e2open.watermill.proto.logistics.Equipment.SpecialServices.newBuilder();

                if (equipment.getSpecialServices().getEquipmentSubstituted() != null)
                    specialServiceBuilder.setEquipmentSubstituted(equipment.getSpecialServices().getEquipmentSubstituted());

                if (equipment.getSpecialServices().getCleanEquipmentRequested() != null)
                    specialServiceBuilder.setCleanEquipmentRequested(equipment.getSpecialServices().getCleanEquipmentRequested());

                if (equipment.getSpecialServices().getEquipmentSubstituted() != null)
                    specialServiceBuilder.setEquipmentSubstituted(equipment.getSpecialServices().getEquipmentSubstituted());

                if (equipment.getSpecialServices().getFoodGradeEquipmentRequested() != null)
                    specialServiceBuilder.setFoodGradeEquipmentRequested(equipment.getSpecialServices().getFoodGradeEquipmentRequested());

                if (equipment.getSpecialServices().getFumigationRequested() != null)
                    specialServiceBuilder.setFumigationRequested(equipment.getSpecialServices().getFumigationRequested());

                if (equipment.getSpecialServices().getGarmentOnHangersRequested() != null)
                    specialServiceBuilder.setGarmentOnHangersRequested(equipment.getSpecialServices().getGarmentOnHangersRequested());

                if (equipment.getSpecialServices().getHeavyWeightTestedRequested() != null)
                    specialServiceBuilder.setHeavyWeightTestedRequested(equipment.getSpecialServices().getHeavyWeightTestedRequested());

                specialServiceBuilder.setSmartContainer(equipment.getSpecialServices().isSmartContainer());

                if (equipment.getSpecialServices().getSweptEquipmentRequested() != null)
                    specialServiceBuilder.setSweptEquipmentRequested(equipment.getSpecialServices().getSweptEquipmentRequested());

                if (equipment.getSpecialServices().getStowageType() != null)
                    specialServiceBuilder.setStowage(StowageTypeMap.resolve(equipment.getSpecialServices().getStowageType()));

                equipmentBuilder.setSpecialServices(specialServiceBuilder.build());
            }
            OutOfGaugeDetails outOfGaugeDetails = equipment.getEquipmentOutOfGaugeDetails();
            if (outOfGaugeDetails != null) {
                com.e2open.watermill.proto.logistics.OutOfGaugeDetails.Builder outOfGaugeDetailsBuilder =
                        com.e2open.watermill.proto.logistics.OutOfGaugeDetails.newBuilder();
                if (outOfGaugeDetails.getHeight() != null) {
                    com.inttra.mercury.booking.model.Common.Artifacts.Dimension height = outOfGaugeDetails.getHeight();
                    outOfGaugeDetailsBuilder.setHeight(Dimension.newBuilder()
                            .setType(DimentionTypeMap.resolve(height.getType()))
                            .setValue(height.getValue()).build());
                }
                if (outOfGaugeDetails.getLength() != null) {
                    com.inttra.mercury.booking.model.Common.Artifacts.Dimension length = outOfGaugeDetails.getLength();
                    outOfGaugeDetailsBuilder.setHeight(Dimension.newBuilder()
                            .setType(DimentionTypeMap.resolve(length.getType()))
                            .setValue(length.getValue()).build());
                }
                if (outOfGaugeDetails.getWidth() != null) {
                    com.inttra.mercury.booking.model.Common.Artifacts.Dimension width = outOfGaugeDetails.getWidth();
                    outOfGaugeDetailsBuilder.setHeight(Dimension.newBuilder()
                            .setType(DimentionTypeMap.resolve(width.getType()))
                            .setValue(width.getValue()).build());
                }
                equipmentBuilder.setEquipmentOutOfGaugeDetails(outOfGaugeDetailsBuilder.build());
            }
            EquipmentHaulage equipmentHaulage = equipment.getHaulage();
            if (equipmentHaulage != null) {
                com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.Builder equipmentHaulageBuilder =
                        com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.newBuilder();
                List<HaulagePoint> haulagePoints = equipmentHaulage.getPoints();
                for (HaulagePoint haulagePoint : haulagePoints) {

                    com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.HaulagePoint.Builder haulagePointBuilder
                            = com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.HaulagePoint.newBuilder();
                    if (haulagePoint.getHaulageParty() != null) {
                        PartyDetails partyDetails = TransformerHelper.buildPartyDetails(haulagePoint.getHaulageParty());
                        com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.HaulagePoint.HaulageParty haulageParty =
                                com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.HaulagePoint.HaulageParty.newBuilder()
                                        .setParty(partyDetails)
                                        .setPartyType(HaulagePartyTypeMap.resolve(haulagePoint.getHaulageParty().getPartyRole()))
                                        .build();
                        haulagePointBuilder.setHaulageParty(haulageParty);
                    }
                    if (haulagePoint.getDates() != null) {
                        List<HaulageDate> dates = haulagePoint.getDates();
                        for (HaulageDate date : dates) {
                            com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.HaulagePoint.HaulageDate.Builder
                                    haulageDateBuilder = com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.HaulagePoint.HaulageDate.newBuilder();
                            haulageDateBuilder.setDate(buildDateTime(date.getLocalDateTime()));
                            haulageDateBuilder.setDateType(HaulageDateTypeMap.resolve(date.getDateType()));
                            haulagePointBuilder.addDates(haulageDateBuilder.build());
                        }
                    }
                    equipmentHaulageBuilder.addHaulagePoints(haulagePointBuilder.build());
                }
                if (equipmentHaulage.getArrangement() != null) {
                    equipmentHaulageBuilder.setHaulageArrangement(equipmentHaulage.getArrangement());
                }
                equipmentBuilder.setHaulage(equipmentHaulageBuilder.build());
            }
            confirmBuilder.addEquipments(equipmentBuilder.build());
        }
    }
}