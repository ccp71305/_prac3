package com.inttra.mercury.watermill.booking.transformer.bookingtransformer;

import com.e2open.watermill.proto.logistics.BookingTransaction;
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
import com.inttra.mercury.watermill.booking.transformer.TransformerHelper;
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
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.GasType.HUMIDITY;
import static com.inttra.mercury.watermill.booking.transformer.TransformerHelper.buildDateTime;

public class BKEquipmentTransformer {
    public void transform(BookingTransaction.Builder bookingBuilder,
                          List<Equipment> equipments) {
        for (Equipment equipment : equipments) {
            if (equipment != null) {
                com.e2open.watermill.proto.logistics.Equipment.Builder equipmentBuilder =
                        com.e2open.watermill.proto.logistics.Equipment.newBuilder();
                if (equipment.getCount() != null) {
                    equipmentBuilder.setEquipmentCount(equipment.getCount());
                }
                equipmentBuilder.setIdentifierIsActual(equipment.isIdentifierIsActual());
                if (equipment.getIdentifierValue() != null) {
                    equipmentBuilder.setIdentifier(equipment.getIdentifierValue());
                }
                if (equipment.getEquipmentSizeCode() != null) {
                    com.e2open.watermill.proto.logistics.Equipment.EquipmentSizeCode.Builder equipmentSizeCodeBuilder = com.e2open.watermill.proto.logistics.Equipment.EquipmentSizeCode.newBuilder();
                    if (equipment.getEquipmentSizeCode().getSizeCodeDescription() != null) {
                        equipmentSizeCodeBuilder.setDescription(equipment.getEquipmentSizeCode().getSizeCodeDescription());
                    }
                    if (equipment.getEquipmentSizeCode().getSizeCodeValue() != null) {
                        equipmentSizeCodeBuilder.setValue(equipment.getEquipmentSizeCode().getSizeCodeValue());
                    }
                    if (equipment.getEquipmentSizeCode().getSizeCodeType() != null) {
                        equipmentSizeCodeBuilder.setType(equipment.getEquipmentSizeCode().getSizeCodeType().name());
                    }
                    equipmentBuilder.setEquipmentSizeCode(equipmentSizeCodeBuilder.build());
                }

                if (equipment.getSupplierType() != null)
                    equipmentBuilder.setSupplierType(equipment.getSupplierType());
                if (equipment.getServiceType() != null)
                    equipmentBuilder.setServiceType(equipment.getServiceType());
                if (equipment.getFullIndicator() != null)
                    equipmentBuilder.setFullIndicator(equipment.getFullIndicator());

                if (equipment.getNetWeight() != null) {
                    com.e2open.watermill.proto.logistics.Weight weight = com.e2open.watermill.proto.logistics.Weight.newBuilder()
                            .setType(WeightTypeMap.resolve(equipment.getNetWeight().getWeightType()))
                            .setValue(Double.parseDouble(equipment.getNetWeight().getWeightValue()))
                            .setValueString(equipment.getNetWeight().getWeightValue())
                            .build();
                    equipmentBuilder.setNetWeight(weight);
                }

                if (equipment.getNetVolume() != null && equipment.getNetVolume().getVolumeValue()!=null && equipment.getNetVolume().getVolumeType()!=null) {
                    com.e2open.watermill.proto.logistics.Volume volume = com.e2open.watermill.proto.logistics.Volume.newBuilder()
                            .setType(VolumeTypeMap.resolve(equipment.getNetVolume().getVolumeType()))
                            .setValue(Double.parseDouble(equipment.getNetVolume().getVolumeValue()))
                            .setValueString(equipment.getNetVolume().getVolumeValue())
                            .build();
                    equipmentBuilder.setNetVolume(volume);
                }

                List<EquipmentReference> equipmentReferences = equipment.getReferences();
                if (equipmentReferences != null) {
                    transformEquipmentReference(equipmentBuilder, equipmentReferences);
                }

                List<String> equipmentComments = equipment.getComments();
                if (equipmentComments != null) {
                    equipmentBuilder.addAllComments(equipmentComments.stream().filter(Objects::nonNull).collect(Collectors.toList()));
                }

                ReeferHandling reeferHandling = equipment.getReeferHandling();
                transformReeferHandling(equipmentBuilder, equipment, reeferHandling);

                if (equipment.getSpecialServices() != null) {
                    transformSpecialServices(equipmentBuilder, equipment);
                }

                OutOfGaugeDetails outOfGaugeDetails = equipment.getEquipmentOutOfGaugeDetails();
                if (outOfGaugeDetails != null) {
                    transformOutOfGauge(equipmentBuilder, outOfGaugeDetails);
                }

                EquipmentHaulage equipmentHaulage = equipment.getHaulage();
                if (equipmentHaulage != null) {
                    transformEquipmentHaulage(equipmentBuilder, equipmentHaulage);
                }
                //DGS Addition
                if (equipment.getFumigationDateAndTime() != null && equipment.getFumigationDateAndTime().getLocalDateTime() != null) {
                    equipmentBuilder.setFumigationDateAndTime(buildDateTime(equipment.getFumigationDateAndTime().getLocalDateTime()));
                }
                if (equipment.getFumigationTypeAndAmount() != null) {
                    equipmentBuilder.setFumigationTypeAndAmount(equipment.getFumigationTypeAndAmount());
                }
                bookingBuilder.addEquipments(equipmentBuilder.build());
            }
        }
    }

    public void transformEquipmentReference(com.e2open.watermill.proto.logistics.Equipment.Builder equipmentBuilder,
                                            List<EquipmentReference> equipmentReferences) {
        for (EquipmentReference equipmentReference : equipmentReferences) {
            if(equipmentReference.getReferenceType() != null && equipmentReference.getEquipmentReferenceValue() != null) {
                com.e2open.watermill.proto.logistics.Equipment.EquipmentReference equipReference =
                        com.e2open.watermill.proto.logistics.Equipment.EquipmentReference.newBuilder()
                                .setReferenceType(EquipmentReferenceTypeMap.resolve(equipmentReference.getReferenceType()))
                                .setReferenceValue(equipmentReference.getEquipmentReferenceValue())
                                .build();
                equipmentBuilder.addReferences(equipReference);
            }
        }
    }

    private void transformReeferHandling(com.e2open.watermill.proto.logistics.Equipment.Builder equipmentBuilder,
                                         Equipment equipment, ReeferHandling reeferHandling) {
        com.e2open.watermill.proto.logistics.ReeferHandling.Builder reeferBuilder =
                com.e2open.watermill.proto.logistics.ReeferHandling.newBuilder()
                        .setInactiveReeferIndicator(equipment.isNonActiveReefer());

        if (equipment.getTemperature() != null) {
            com.e2open.watermill.proto.logistics.Temperature temp = com.e2open.watermill.proto.logistics.Temperature.newBuilder()
                    .setType(TemperatureTypeMap.resolve(equipment.getTemperature().getType()))
                    .setValue(Double.parseDouble(equipment.getTemperature().getValue()))
                    .setValueString(equipment.getTemperature().getValue())
                    .build();
            reeferBuilder.setTemperature(temp);
        }
        if (equipment.getAirFlow() != null) {
            com.e2open.watermill.proto.logistics.ReeferHandling.AirFlow airFlow = com.e2open.watermill.proto.logistics.ReeferHandling.AirFlow.newBuilder()
                    .setType(AirFlowTypeMap.resolve(equipment.getAirFlow().getType()))
                    .setValue(equipment.getAirFlow().getValue())
                    .build();
            reeferBuilder.setAirFlow(airFlow);
        }
        setHumidityPercentOfMoistureInAir(reeferBuilder, equipment);
        List<Atmosphere> atmosphereList = equipment.getAtmosphere();
        if (atmosphereList != null) {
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
        }

        if (reeferHandling != null) {
            if (reeferHandling.isVentOpened()) {
                reeferBuilder.setVentSetting(VentSettings.VENT_SETTINGS_OPEN);
            } else {
                reeferBuilder.setVentSetting(VentSettings.VENT_SETTINGS_CLOSED);
            }
            reeferBuilder.setHumidificationRequested(reeferHandling.isHumidity());
            reeferBuilder.setGensetRequested(reeferHandling.isGenSetRequired());
            reeferBuilder.setControlledAtmosphereRequested(reeferHandling.isEquipmentControlledAtmosphere());
            reeferBuilder.setSuperFreezerRequested(reeferHandling.isSuperFreezerService());
            reeferBuilder.setInTransitColdSterilizationRequested(reeferHandling.isInTransitColdSterilization());
            if (reeferHandling.getNumberOfUSDProbesForIctService() != null) {
                reeferBuilder.setUSDProbesCount(reeferHandling.getNumberOfUSDProbesForIctService());
            }
            if (reeferHandling.getNumberOfTemperatureProbesRequested() != null) {
                reeferBuilder.setReeferProbesCount(reeferHandling.getNumberOfTemperatureProbesRequested());
            }
            if (reeferHandling.getTemperatureVariance() != null) {
                reeferBuilder.setTemperatureVariance(reeferHandling.getTemperatureVariance());
            }
            if (reeferHandling.getComments() != null) {
                reeferBuilder.setTemperatureControlInstructions(reeferHandling.getComments());
            }
        }
        equipmentBuilder.setReeferHandling(reeferBuilder.build());
    }

    private void setHumidityPercentOfMoistureInAir(com.e2open.watermill.proto.logistics.ReeferHandling.Builder reeferBuilder,
                                                   Equipment equipment) {
        List<Atmosphere> atmospheres = equipment.getAtmosphere();
        if (atmospheres != null) {
            Optional<Atmosphere> humidityOptional = atmospheres.stream().filter(x -> x.getGasType() == HUMIDITY).findFirst();
            if (humidityOptional.isPresent()) {
                reeferBuilder.setHumidityPercentOfMoistureInAir(Double.parseDouble(humidityOptional.get().getSettingValue()));
            }
        }
    }

    private void transformSpecialServices(com.e2open.watermill.proto.logistics.Equipment.Builder equipmentBuilder,
                                          Equipment equipment) {
        com.e2open.watermill.proto.logistics.Equipment.SpecialServices.Builder specialServiceBuilder =
                com.e2open.watermill.proto.logistics.Equipment.SpecialServices.newBuilder();

        if (equipment.getSpecialServices().getEquipmentSubstituted() != null)
            specialServiceBuilder.setEquipmentSubstituted(equipment.getSpecialServices().getEquipmentSubstituted());

        if (equipment.getSpecialServices().getCleanEquipmentRequested() != null)
            specialServiceBuilder.setCleanEquipmentRequested(equipment.getSpecialServices().getCleanEquipmentRequested());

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

    private void transformOutOfGauge(com.e2open.watermill.proto.logistics.Equipment.Builder equipmentBuilder,
                                     OutOfGaugeDetails outOfGaugeDetails) {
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
            outOfGaugeDetailsBuilder.setLength(Dimension.newBuilder()
                    .setType(DimentionTypeMap.resolve(length.getType()))
                    .setValue(length.getValue()).build());
        }
        if (outOfGaugeDetails.getWidth() != null) {
            com.inttra.mercury.booking.model.Common.Artifacts.Dimension width = outOfGaugeDetails.getWidth();
            outOfGaugeDetailsBuilder.setWidth(Dimension.newBuilder()
                    .setType(DimentionTypeMap.resolve(width.getType()))
                    .setValue(width.getValue()).build());
        }
        equipmentBuilder.setEquipmentOutOfGaugeDetails(outOfGaugeDetailsBuilder.build());
    }

    private void transformEquipmentHaulage(com.e2open.watermill.proto.logistics.Equipment.Builder equipmentBuilder,
                                           EquipmentHaulage equipmentHaulage) {
        com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.Builder equipmentHaulageBuilder =
                com.e2open.watermill.proto.logistics.Equipment.EquipmentHaulage.newBuilder();
        List<HaulagePoint> haulagePoints = equipmentHaulage.getPoints();
        if (haulagePoints != null) {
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
                       if(date.getLocalDateTime() != null) {
                           haulageDateBuilder.setDate(buildDateTime(date.getLocalDateTime()));
                           haulageDateBuilder.setDateType(HaulageDateTypeMap.resolve(date.getDateType()));
                           haulagePointBuilder.addDates(haulageDateBuilder.build());
                       }
                    }
                }
                equipmentHaulageBuilder.addHaulagePoints(haulagePointBuilder.build());
            }
        }
        if (equipmentHaulage.getArrangement() != null) {
            equipmentHaulageBuilder.setHaulageArrangement(equipmentHaulage.getArrangement());
        }
        equipmentBuilder.setHaulage(equipmentHaulageBuilder.build());
    }
}