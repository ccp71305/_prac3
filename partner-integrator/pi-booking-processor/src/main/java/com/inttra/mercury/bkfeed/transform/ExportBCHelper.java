package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioactivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentIdentifierType;
import com.inttra.mercury.common.schema.visibility.core.v1.PartyTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCReeferPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.bkfeed.transform.Utils.PACKAGE_TYPE_EDI;

public class ExportBCHelper {

    public static String getNamedReferenceValue(PIBCHdrReferencesType references, PIBCHdrReferenceTypeValues referenceType) {
        if(references != null && references.getReference() != null) {
            return references.getReference().stream().filter(Objects::nonNull).filter(piReference -> referenceType.equals(piReference.getType()))
                    .map(PIBCHdrReferenceType::getValue).findFirst().orElse(null);
        }
        return null;
    }

    public static Equipment getEquipment(PIBCEquipmentType pibcEquipment) {
        if(pibcEquipment != null) {
            Equipment equipment = new Equipment();
            equipment.setCount(pibcEquipment.getEquipmentCount());

            if(pibcEquipment.getEquipmentIdentifier() != null && !pibcEquipment.getEquipmentIdentifier().isEmpty()) {
                EquipmentIdentifierType equipmentIdentifier = pibcEquipment.getEquipmentIdentifier().stream().findFirst().orElse(null);
                if(equipmentIdentifier != null) {
                    if(Utils.getBooleanFromIndicatorValues(equipmentIdentifier.getActual()) != null) {
                        equipment.setIdentifierIsActual(Utils.getBooleanFromIndicatorValues(equipmentIdentifier.getActual()));
                    }
                    equipment.setIdentifierValue(equipmentIdentifier.getValue());
                }
            }

            if(pibcEquipment.getEquipmentSizeType() != null) {
                PIEquipmentTypeType equipmentTypeType = pibcEquipment.getEquipmentSizeType();

                equipment.setEquipmentSizeCode(EquipmentSizeCode.builder()
                        .sizeCodeDescription(equipmentTypeType.getDescription())
                        .sizeCodeType(equipmentTypeType.getCode() != null && equipmentTypeType.getCode().getType() != null ?
                                equipmentTypeType.getCode().getType().value() : null)
                        .sizeCodeValue(equipmentTypeType.getCode() != null ? equipmentTypeType.getCode().getValue() : null)
                        .build());
            }

            equipment.setSupplierType(pibcEquipment.getEquipmentSupplier() != null ? pibcEquipment.getEquipmentSupplier().value() : null);
            equipment.setServiceType(pibcEquipment.getServiceType() != null ? pibcEquipment.getServiceType().value() : null);
            if(Utils.getBooleanFromIndicatorValues(pibcEquipment.getFullIndicator()) != null) {
                equipment.setFullIndicator(Utils.getBooleanFromIndicatorValues(pibcEquipment.getFullIndicator()));
            }
            equipment.setNetWeight(Utils.getWeight(pibcEquipment.getEquipmentNetWeight()));
            equipment.setNetVolume(Utils.getVolume(pibcEquipment.getEquipmentNetVolume()));

            if(pibcEquipment.getReeferDetails() != null) {
                PIBCEquipReeferDetailsType piReeferDetails = pibcEquipment.getReeferDetails();
                if(piReeferDetails.getAirFlow() != null) {
                    AirFlow airFlow = new AirFlow();
                    airFlow.setType(EnumMapper.getInstance().getEnumObject(piReeferDetails.getAirFlow().getUOM()));
                    airFlow.setValue(piReeferDetails.getAirFlow().getValue() != null ? piReeferDetails.getAirFlow().getValue().doubleValue() : null);
                    equipment.setAirFlow(airFlow);
                }

                if(piReeferDetails.getControlledAtmosphereSettings() != null) {
                    List<Atmosphere> atmosphereList = new ArrayList<>();
                    piReeferDetails.getControlledAtmosphereSettings().forEach(piAtmosphere -> {
                        Atmosphere atmosphere = new Atmosphere();
                        atmosphere.setAtmosphereSettingType(EnumMapper.getInstance().getEnumObject(piAtmosphere.getUOM()));
                        atmosphere.setGasType(EnumMapper.getInstance().getEnumObject(piAtmosphere.getGas()));
                        atmosphere.setSettingValue(piAtmosphere.getValue().toPlainString());
                        atmosphereList.add(atmosphere);
                    });
                    equipment.setAtmosphere(atmosphereList);
                }

                if(piReeferDetails.getPercentHumidity() != null && piReeferDetails.getPercentHumidity().getValue() != null) {
                    Atmosphere percentageHumidityAtmosphere = new Atmosphere();
                    percentageHumidityAtmosphere.setSettingValue(piReeferDetails.getPercentHumidity().getValue().toPlainString());
                    percentageHumidityAtmosphere.setGasType(GasType.HUMIDITY);
                    percentageHumidityAtmosphere.setAtmosphereSettingType(AtmosphereSettingType.PercentOfMoistureInAir);

                    if(equipment.getAtmosphere() == null) {
                        equipment.setAtmosphere(Arrays.asList(percentageHumidityAtmosphere));
                    }
                    else {
                        equipment.getAtmosphere().add(percentageHumidityAtmosphere);
                    }
                }

                if(Utils.getBooleanFromIndicatorValues(piReeferDetails.getInactiveReeferIndicator()) != null) {
                    equipment.setNonActiveReefer(Utils.getBooleanFromIndicatorValues(piReeferDetails.getInactiveReeferIndicator()));
                }

                equipment.setTemperature(Utils.getTemperature(piReeferDetails.getTemperature()));
                equipment.setReeferHandling(getReeferHandling(piReeferDetails));
            }

            if(pibcEquipment.getEquipmentReferences() != null && pibcEquipment.getEquipmentReferences().getReference() != null) {
                List<EquipmentReference> equipmentReferenceList = new ArrayList<>();
                for (PIBCEquipReferenceType piEquipmentReference : pibcEquipment.getEquipmentReferences().getReference()) {
                    EquipmentReference equipmentReference = new EquipmentReference();
                    equipmentReference.setEquipmentReferenceValue(piEquipmentReference.getValue());
                    EquipmentReferenceType equipmentReferenceType = EnumMapper.getInstance().getEnumObject(piEquipmentReference.getType());
                    equipmentReference.setEquipmentReferenceType(equipmentReferenceType != null ? equipmentReferenceType.name() : null);
                    equipmentReferenceList.add(equipmentReference);
                }
                equipment.setReferences(equipmentReferenceList);
            }

            equipment.setComments(pibcEquipment.getComments() != null ? Collections.singletonList(pibcEquipment.getComments().getValue()) : null);
            equipment.setSpecialServices(Utils.getSpecialService(pibcEquipment.getSpecialServices()));
            equipment.setEquipmentOutOfGaugeDetails(Utils.getOutOfGaugeDetails(pibcEquipment.getEquipmentOutOfGaugeDetails()));


            if(pibcEquipment.getEquipmentHaulage() != null) {
                EquipmentHaulage haulage = new EquipmentHaulage();
                HaulageArrangementType haulageArrangementType = EnumMapper.getInstance().getEnumObject(pibcEquipment.getEquipmentHaulage().getHaulageArrangement());
                haulage.setArrangement(haulageArrangementType != null ? haulageArrangementType.name() : null);

                List<HaulagePoint> haulagePointList = new ArrayList<>();
                if(pibcEquipment.getEquipmentHaulage().getHaulagePoint() != null) {
                    pibcEquipment.getEquipmentHaulage().getHaulagePoint().forEach(piHaulagePoint -> {
                        if(piHaulagePoint != null) {
                            HaulagePoint haulagePoint = new HaulagePoint();
                            if(piHaulagePoint.getHaulageAddress() != null) {

                                PartyTypeValues partyRole = piHaulagePoint.getHaulageAddress().getRole() != null ? piHaulagePoint.getHaulageAddress().getRole().value() : null;
                                TransactionParty haulageparty = Utils.getTransactionParty(partyRole
                                        ,piHaulagePoint.getHaulageAddress().getPartyIdentifier()
                                        ,piHaulagePoint.getHaulageAddress().getPartyName()
                                        ,piHaulagePoint.getHaulageAddress().getDUNSNumber()
                                        ,piHaulagePoint.getHaulageAddress().getPassThroughCode()
                                        ,piHaulagePoint.getHaulageAddress().getAddress()
                                        ,null
                                        ,null);

                                haulagePoint.setHaulageParty(haulageparty);
                            }

                            if(piHaulagePoint.getDate() != null) {
                                List<HaulageDate> haulageDateList = new ArrayList<>();
                                piHaulagePoint.getDate().forEach(piHaulageDate -> {
                                    if(piHaulageDate != null) {
                                        HaulageDate haulageDate = new HaulageDate();
                                        HaulageDateType hDateType = EnumMapper.getInstance().getEnumObject(piHaulageDate.getType());
                                        haulageDate.setHaulageDateType(hDateType != null ? hDateType.name() : null);
                                        haulageDate.setDateFormat(Utils.getDateFormat(piHaulageDate.getFormat()));
                                        haulageDate.setDateValue(piHaulageDate.getValue());
                                        haulageDateList.add(haulageDate);
                                    }
                                });
                                haulagePoint.setDates(haulageDateList);
                            }

                            haulagePointList.add(haulagePoint);
                        }
                    });
                }

                haulage.setPoints(haulagePointList);
                equipment.setHaulage(haulage);
            }

            if(pibcEquipment.getReeferDetails() != null && pibcEquipment.getReeferDetails().getReeferParties() != null &&
                    pibcEquipment.getReeferDetails().getReeferParties().getParty() != null) {
                PIBCReeferPartyType reeferParty = pibcEquipment.getReeferDetails().getReeferParties().getParty();
                TransactionParty reeferTransactionParty = Utils.getTransactionParty(reeferParty.getRole().value()
                        , reeferParty.getPartyIdentifier()
                        , reeferParty.getPartyName()
                        , reeferParty.getDUNSNumber()
                        , reeferParty.getPassThroughCode()
                        , reeferParty.getAddress()
                        , null
                        , null);

                if(equipment.getHaulage() == null) {
                    equipment.setHaulage(new EquipmentHaulage());
                }

                if(equipment.getHaulage().getPoints() == null) {
                    equipment.getHaulage().setPoints(new ArrayList<>());
                }

                HaulagePoint reeferPoint = new HaulagePoint();
                reeferPoint.setHaulageParty(reeferTransactionParty);

                equipment.getHaulage().getPoints().add(reeferPoint);
            }

            return equipment;

        }
        return null;
    }

    public static ReeferHandling getReeferHandling(PIBCEquipReeferDetailsType piReeferDetails) {

        if(piReeferDetails != null) {
            ReeferHandling reeferHandling = new ReeferHandling();
            reeferHandling.setComments(piReeferDetails.getTemperatureControlInstructions());
            reeferHandling.setEquipmentControlledAtmosphere(piReeferDetails.getControlledAtmosphereSettings() != null && !piReeferDetails.getControlledAtmosphereSettings().isEmpty());
            if(Utils.getBooleanFromIndicatorValues(piReeferDetails.getSuperFreezerRequested()) != null) {
                reeferHandling.setSuperFreezerService(Utils.getBooleanFromIndicatorValues(piReeferDetails.getSuperFreezerRequested()));
            }

            if(Utils.getBooleanFromIndicatorValues(piReeferDetails.getGensetRequested()) != null) {
                reeferHandling.setGenSetRequired(Utils.getBooleanFromIndicatorValues(piReeferDetails.getGensetRequested()));
            }

            if(Utils.getBooleanFromIndicatorValues(piReeferDetails.getHumidificationRequested()) != null) {
                reeferHandling.setHumidity(Utils.getBooleanFromIndicatorValues(piReeferDetails.getHumidificationRequested()));
            }

            reeferHandling.setNumberOfUSDProbesForIctService(StringUtils.isNumeric(piReeferDetails.getUSDProbesCount()) ? Integer.parseInt(piReeferDetails.getUSDProbesCount()) : null);
            if(Utils.getBooleanFromIndicatorValues(piReeferDetails.getIntransitColdSterilizationRequested()) != null) {
                reeferHandling.setInTransitColdSterilization(Utils.getBooleanFromIndicatorValues(piReeferDetails.getIntransitColdSterilizationRequested()));
            }

            reeferHandling.setNumberOfTemperatureProbesRequested(StringUtils.isNumeric(piReeferDetails.getReeferProbesCount())
                    ? Integer.parseInt(piReeferDetails.getReeferProbesCount()) : null);
            reeferHandling.setTemperatureVariance(piReeferDetails.getTemperatureVariance());

            if(piReeferDetails.getVentSetting() != null) {
                reeferHandling.setVentClosed(VentSettingValues.CLOSED.equals(piReeferDetails.getVentSetting()));
                reeferHandling.setVentOpened(VentSettingValues.OPEN.equals(piReeferDetails.getVentSetting()));
            }
            return reeferHandling;
        }
        return null;
    }

    public static PackageDetails getPackageDetails(PIBCPackageDetailsType piPackageDetails, PackageType packageType, Integer lineNumber) {
        if(piPackageDetails != null) {
            PackageDetails pkgDetail = new PackageDetails();
            pkgDetail.setPackageType(packageType);
            pkgDetail.setLineNumber(lineNumber);
            pkgDetail.setGoodsDescription(piPackageDetails.getGoodsDescription());

            if(piPackageDetails.getGoodsClassification() != null && piPackageDetails.getGoodsClassification().getClassification() != null
                    && !piPackageDetails.getGoodsClassification().getClassification().isEmpty()) {
                PIBKClassificationType pibkClassification = piPackageDetails.getGoodsClassification().getClassification().get(0);
                pkgDetail.setGoodsClassificationType(EnumMapper.getInstance().getEnumObject(pibkClassification.getType()));
                pkgDetail.setGoodsClassificationValue(pibkClassification.getValue());
            }

            pkgDetail.setGoodsGrossWeight(Utils.getWeight(piPackageDetails.getGoodsGrossWeight()));
            pkgDetail.setGoodsGrossVolume(Utils.getVolume(piPackageDetails.getGoodsGrossVolume()));

            if(piPackageDetails.getGoodsReferences() != null && piPackageDetails.getGoodsReferences().getReference() != null) {
                piPackageDetails.getGoodsReferences().getReference().forEach(piGoodsReference -> {
                    if(piGoodsReference != null) {
                        pkgDetail.addGoodsReference(Utils.getGoodsReference(piGoodsReference));
                    }
                });
            }

            pkgDetail.setOutOfGaugeDetails(Utils.getOutOfGaugeDetails(piPackageDetails.getOutOfGaugeDetails()));

            List<DangerousGoods> dangerousGoodsList = new ArrayList<>();
            if(piPackageDetails.getHazardousDetails() != null) {
                piPackageDetails.getHazardousDetails().forEach(piHazardDetails -> {
                    if(piHazardDetails != null && piHazardDetails.getHazardousGoods() != null) {
                        piHazardDetails.getHazardousGoods().forEach(piHazardGoods -> {
                            if(piHazardGoods != null) {
                                dangerousGoodsList.add(getDangerousGoods(piHazardGoods));
                            }
                        });
                    }
                });
            }
            pkgDetail.setDangerousGoods(dangerousGoodsList);
            switch (packageType) {
                case OUTER:
                case SINGLELINE:
                    pkgDetail.setCount(piPackageDetails.getPackageCount());
                    if(piPackageDetails.getPackageType() != null ) {
                        pkgDetail.setTypeCode(PACKAGE_TYPE_EDI);
                        pkgDetail.setTypeValue(piPackageDetails.getPackageType().getCode());
                        pkgDetail.setTypeDescription(piPackageDetails.getPackageType().getValue());
                    }

                    break;

                case INNER:
                    pkgDetail.setInCount(piPackageDetails.getPackageCount());
                    if(piPackageDetails.getPackageType() != null ) {
                        pkgDetail.setInTypeCode(PACKAGE_TYPE_EDI);
                        pkgDetail.setInTypeValue(piPackageDetails.getPackageType().getCode());
                        pkgDetail.setInTypeDescription(piPackageDetails.getPackageType().getValue());
                    }
                    break;

                case INNERINNER:
                    pkgDetail.setInInCount(piPackageDetails.getPackageCount());
                    if(piPackageDetails.getPackageType() != null ) {
                        pkgDetail.setInInTypeCode(PACKAGE_TYPE_EDI);
                        pkgDetail.setInInTypeValue(piPackageDetails.getPackageType().getCode());
                        pkgDetail.setInInTypeDescription(piPackageDetails.getPackageType().getValue());
                    }
                    break;

                default:
                    break;
            }

            return pkgDetail;
        }
        return null;
    }

    public static DangerousGoods getDangerousGoods(PIBCHazardousGoodsType piDangerousGoods) {
        if(piDangerousGoods != null) {
            DangerousGoods dangerousGoods = new DangerousGoods();
            if(piDangerousGoods.getIMOClassCode() != null) {
                dangerousGoods.setCode(piDangerousGoods.getIMOClassCode().size() > 0 ? piDangerousGoods.getIMOClassCode().get(0) : null);
                dangerousGoods.setImoCode1(piDangerousGoods.getIMOClassCode().size() > 1 ? piDangerousGoods.getIMOClassCode().get(1) : null);
                dangerousGoods.setImoCode2(piDangerousGoods.getIMOClassCode().size() > 2 ? piDangerousGoods.getIMOClassCode().get(2) : null);
            }

            dangerousGoods.setSubstanceNumber(piDangerousGoods.getIMDGPageNumber());
            dangerousGoods.setVersionNumber(piDangerousGoods.getIMDGVersionNumber());
            dangerousGoods.setUndgNumber(piDangerousGoods.getUNDGNumber() != null ? piDangerousGoods.getUNDGNumber().toString() : null);

            if(piDangerousGoods.getFlashpointTemperature() != null) {
                dangerousGoods.setShipmentFlashPointType(EnumMapper.getInstance().getEnumObject(piDangerousGoods.getFlashpointTemperature().getUOM()));
                dangerousGoods.setShipmentFlashpoint(piDangerousGoods.getFlashpointTemperature().getValue().toPlainString());
            }

            dangerousGoods.setPackageDangerType(EnumMapper.getInstance().getEnumObject(piDangerousGoods.getPackingGroupCode()));
            dangerousGoods.setEmsNumber(piDangerousGoods.getEMSNumber());
            dangerousGoods.setTermCardNumber(piDangerousGoods.getTremCardNumber());
            dangerousGoods.setAdditionalInformation(null); // Todo: No mapping found
            dangerousGoods.setRadioActiveAdditionalInformation(piDangerousGoods.getRadioactiveGoodsInformation());
            dangerousGoods.setHazardInformation(piDangerousGoods.getPlacardInformation());
            dangerousGoods.setRegulatoryInformation(piDangerousGoods.getRegulatoryInformation());
            dangerousGoods.setPackagingInformation(piDangerousGoods.getIBCPackageCode());

            if(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getEmptyUncleanReceptacleIndicator()) != null) {
                dangerousGoods.setEmptyUncleanedReceptacle(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getEmptyUncleanReceptacleIndicator()));
            }

            dangerousGoods.setSubstanceType(EnumMapper.getInstance().getEnumObject(piDangerousGoods.getAggregationState()));

            if(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getInhalantHazardIndicator()) != null) {
                dangerousGoods.setInhalantHazard(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getInhalantHazardIndicator()).toString());
            }

            dangerousGoods.setMarinePollutant(EnumMapper.getInstance().getEnumObject(piDangerousGoods.getMarinePollutantStatus()));
            dangerousGoods.setShippingName(piDangerousGoods.getProperShippingName());

            if(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getTransportInLimitedQuantitiesIndicator()) != null) {
                dangerousGoods.setLimitedQuantities(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getTransportInLimitedQuantitiesIndicator()));
            }

            dangerousGoods.setTechnicalName(piDangerousGoods.getTechnicalName());
            dangerousGoods.setNetNetWeight(Utils.getWeight(piDangerousGoods.getNetNetWeight()));
            dangerousGoods.setNetVolume(Utils.getVolume(piDangerousGoods.getNetVolume()));

            if(piDangerousGoods.getHazardousGoodsContacts() != null && piDangerousGoods.getHazardousGoodsContacts().getContact() != null) {
                dangerousGoods.setContacts(piDangerousGoods.getHazardousGoodsContacts().getContact().stream().filter(Objects::nonNull)
                        .map(piContact -> Contact.builder().name(piContact.getName()).phones(Collections.singletonList(piContact.getPhone())).build())
                        .filter(Objects::nonNull).collect(Collectors.toList()));
            }

            if(piDangerousGoods.getRadioactivityMeasure() != null) {
                dangerousGoods.setRadioactivity(RadioactivityMeasure.builder()
                        .value(piDangerousGoods.getRadioactivityMeasure().getValue().toPlainString())
                        .type(EnumMapper.getInstance().getEnumObject(piDangerousGoods.getRadioactivityMeasure().getUOM()))
                        .build());
            }

            if(piDangerousGoods.getAcidConcentration() != null) {
                dangerousGoods.setAcidConcentration(AcidConcentration.builder()
                        .value(piDangerousGoods.getAcidConcentration().getValue().toPlainString())
                        .type(EnumMapper.getInstance().getEnumObject(piDangerousGoods.getAcidConcentration().getUOM()))
                        .build());
            }

            return dangerousGoods;

        }
        return null;
    }

    public static Leg getTransportLeg(PIBCCarriageType pibcCarriage) {
        if(pibcCarriage != null) {
            return Leg.builder()
                    .stage(EnumMapper.getInstance().getEnumObject(pibcCarriage.getTransportStage()))
                    .mode(EnumMapper.getInstance().getEnumObject(pibcCarriage.getMode()))
                    .means(EnumMapper.getInstance().getEnumObject(pibcCarriage.getMeans()))
                    .sequenceNumber(pibcCarriage.getSequenceNo())
                    .conveyanceNumber(pibcCarriage.getConveyanceNumber())
                    .vesselName(pibcCarriage.getVessel() != null ? pibcCarriage.getVessel().getVesselName(): null)
                    .lloydsCode(pibcCarriage.getVessel() != null ? pibcCarriage.getVessel().getLloydsCode() : null)
                    .vesselFlagCountry(pibcCarriage.getVessel() != null ? Utils.getCountry(pibcCarriage.getVessel().getVesselFlagCountryCode()) : null)
                    .carrierScac(pibcCarriage.getCarrierSCAC())
                    .startLocation(pibcCarriage.getLocations() != null ? getLocation(pibcCarriage.getLocations().getStartLocation(), LocationType.PlaceOfLoad) : null)
                    .endLocation(pibcCarriage.getLocations() != null ? getLocation(pibcCarriage.getLocations().getEndLocation(), LocationType.PlaceOfDischarge) : null)
                    .build();
        }
        return null;
    }

    public static TransactionParty getHeaderParty(PIBCHdrPartyType pibcHdrParty) {
        if(pibcHdrParty != null && pibcHdrParty.getRole() != null) {
            return Utils.getTransactionParty(
                    pibcHdrParty.getRole().value()
                    ,pibcHdrParty.getPartyIdentifier()
                    ,pibcHdrParty.getPartyName()
                    ,pibcHdrParty.getDUNSNumber()
                    ,pibcHdrParty.getPassThroughCode()
                    ,pibcHdrParty.getAddress()
                    ,pibcHdrParty.getContacts()
                    ,null);
        }

        return null;
    }

    public static BCCharge getCharge(PIBCChargeType piCharge) {
        if(piCharge != null) {
            BCCharge bcCharge = new BCCharge();
            bcCharge.setChargeNote(piCharge.getChargeNote());
            bcCharge.setChargeType(EnumMapper.getInstance().getEnumObject(piCharge.getChargeType()));
            return bcCharge;
        }
        return null;
    }

    public static Location getLocation(PIBCLocationDetailsType piLocation, LocationType locationType) {
        if(piLocation != null) {
            List<LocationDate> locationDates = new ArrayList<>();

            if(piLocation.getDates() != null)  {
                locationDates.addAll(piLocation.getDates().stream().filter(Objects::nonNull).filter(lDate -> lDate.getType() != null)
                        .map(lDate -> Utils.getLocationDate(EnumMapper.getInstance().getEnumObject(lDate.getType()), lDate.getValue(), lDate.getFormat()))
                        .filter(Objects::nonNull).collect(Collectors.toList()));
            }

            return Utils.getLocation(locationType, piLocation.getLocationIdentifier(), piLocation.getCity(), piLocation.getSubDivision(),
                    piLocation.getLocationSystemLiteral(), Utils.getCountry(piLocation.getCountry()), locationDates);
        }
        return null;
    }

    public static Location getLocation(PIBCHdrLocationType piHdrLocation) {
        if(piHdrLocation.getLocation() != null) {
            PIBKLocationType piLocation = piHdrLocation.getLocation();
            LocationType locationType = EnumMapper.getInstance().getEnumObject(piHdrLocation.getLocationType());
            LocationDate locationDate = null;

            if(piHdrLocation.getLocationDate() != null && piHdrLocation.getLocationDate().getType() != null) {
                locationDate = Utils.getLocationDate(EnumMapper.getInstance().getEnumObject(piHdrLocation.getLocationDate().getType()),
                        piHdrLocation.getLocationDate().getValue(), piHdrLocation.getLocationDate().getFormat());
            }

            return Utils.getLocation(locationType, piLocation.getLocationIdentifier(), piLocation.getCity(), piLocation.getSubDivision()
                    , piLocation.getLocationSystemLiteral(), Utils.getCountry(piLocation.getCountry()), Collections.singletonList(locationDate));
        }
        return null;
    }

    public static Date getBookingDate(List<PIBCHdrDateDetailsType> transactionDateList, PIBCHdrDateTypeValues dateType) {
        if(transactionDateList != null && !transactionDateList.isEmpty()) {
            return transactionDateList.stream().filter(date -> dateType.equals(date.getType())).filter(Objects::nonNull)
                    .map(date -> Date.builder().dateValue(date.getValue()).dateFormat(DateFormat.valueOf(date.getFormat().value())).build())
                    .findFirst().orElse(null);
        }
        return null;
    }

    public static String getInttraReferenceNumber(PIBCHdrReferencesType references) {
        if(references != null && references.getReference() != null) {
            return references.getReference().stream().filter(Objects::nonNull).filter(x -> PIBCHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER.equals(x.getType()))
                    .map(PIBCHdrReferenceType::getValue).findFirst().orElse("");
        }
        return null;
    }

    public static List<BCReference> getDistinctReferences(List<BCReference> bcReferenceList) {
        if(bcReferenceList != null) {
            return bcReferenceList.stream().collect(Collectors.toSet()).stream().collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
