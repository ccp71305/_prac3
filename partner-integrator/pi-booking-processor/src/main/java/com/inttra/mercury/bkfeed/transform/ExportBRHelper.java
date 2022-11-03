package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioactivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.common.schema.visibility.core.v1.PartyTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.bkfeed.transform.Utils.PACKAGE_TYPE_EDI;

public class ExportBRHelper {

    public static String getNamedReferenceValue(PIBRHdrReferencesType references, PIBRHdrReferenceTypeValues referenceType) {
        if(references != null && references.getReference() != null) {
            return references.getReference().stream().filter(Objects::nonNull).filter(piReference -> referenceType.equals(piReference.getType()))
                    .map(PIBRHdrReferenceType::getValue).findFirst().orElse(null);
        }
        return null;
    }

    public static List<TransactionParty> getHeaderParties(PIBRHdrPartiesType parties) {
        if(parties != null && parties.getParty() != null) {
            return parties.getParty().stream().filter(Objects::nonNull).map(piParty -> getHeaderParty(piParty))
                    .filter(Objects::nonNull).collect(Collectors.toList());

        }
        return Collections.emptyList();
    }

    private static TransactionParty getHeaderParty(PIBRHdrPartyType pibrHdrParty) {
        if(pibrHdrParty != null && pibrHdrParty.getRole() != null) {
            return Utils.getTransactionParty(
                    pibrHdrParty.getRole().value()
                    ,pibrHdrParty.getPartyIdentifier()
                    ,pibrHdrParty.getPartyName()
                    ,pibrHdrParty.getDUNSNumber()
                    ,pibrHdrParty.getPassThroughCode()
                    ,pibrHdrParty.getAddress()
                    ,pibrHdrParty.getContacts()
                    ,pibrHdrParty.getRequestedDocuments());
        }

        return null;
    }

    public static DangerousGoods getDangerousGoods(PIBRHazardousGoodsType piDangerousGoods) {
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
            dangerousGoods.setAdditionalInformation(piDangerousGoods.getHazardousGoodsComments());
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

            if(piDangerousGoods.getSplitHazardousGoodsDetails() != null) {
                List<SplitGoodsDetails> splitGoodsDetails = piDangerousGoods.getSplitHazardousGoodsDetails().stream().filter(Objects::nonNull)
                        .map(splitGoods -> Utils.getSplitGoodDetails(splitGoods.getEquipmentIdentifier()
                                ,splitGoods.getPackageCount()
                                ,Utils.getWeight(splitGoods.getNetNetWeight())
                                ,Utils.getVolume(splitGoods.getNetVolume())))
                        .filter(Objects::nonNull).collect(Collectors.toList());
                dangerousGoods.setSplitGoodsDetails(splitGoodsDetails);
            }

            return dangerousGoods;

        }
        return null;
    }

    public static Leg getTransportLeg(PIBRCarriageType pibrCarriage) {
        if(pibrCarriage != null) {
            return Leg.builder()
                    .stage(EnumMapper.getInstance().getEnumObject(pibrCarriage.getTransportStage()))
                    .mode(EnumMapper.getInstance().getEnumObject(pibrCarriage.getMode()))
                    .means(EnumMapper.getInstance().getEnumObject(pibrCarriage.getMeans()))
                    .sequenceNumber(pibrCarriage.getSequenceNo())
                    .conveyanceNumber(pibrCarriage.getConveyanceNumber())
                    .vesselName(pibrCarriage.getVessel() != null ? pibrCarriage.getVessel().getVesselName(): null)
                    .lloydsCode(pibrCarriage.getVessel() != null ? pibrCarriage.getVessel().getLloydsCode() : null)
                    .vesselFlagCountry(pibrCarriage.getVessel() != null ? Utils.getCountry(pibrCarriage.getVessel().getVesselFlagCountryCode()) : null)
                    .serviceName(pibrCarriage.getServiceName())
                    .carrierScac(pibrCarriage.getCarrierSCAC())
                    .startLocation(pibrCarriage.getLocations() != null ? getLocation(pibrCarriage.getLocations().getStartLocation(), LocationType.PlaceOfLoad) : null)
                    .endLocation(pibrCarriage.getLocations() != null ? getLocation(pibrCarriage.getLocations().getEndLocation(), LocationType.PlaceOfDischarge) : null)
                    .build();
        }
        return null;
    }

    public static Location getLocation(PIBRLocationDetailsType piLocation, LocationType locationType) {
        if(piLocation != null) {
            LocationDate locationDate = null;

            if(piLocation.getDates() != null && piLocation.getDates().getType() != null) {
                LocationDateType locationDateType = EnumMapper.getInstance().getEnumObject(piLocation.getDates().getType());
                locationDate = Utils.getLocationDate(locationDateType, piLocation.getDates().getValue(), piLocation.getDates().getFormat());
            }

            return Utils.getLocation(locationType, piLocation.getLocationIdentifier(), piLocation.getCity(), piLocation.getSubDivision(),
                    piLocation.getLocationSystemLiteral(), Utils.getCountry(piLocation.getCountry()), Collections.singletonList(locationDate));
        }
        return null;
    }

    public static Location getLocation(PIBRHdrLocationType piHdrLocation) {
        if(piHdrLocation.getLocation() != null) {
            PIBKLocationType piLocation = piHdrLocation.getLocation();
            LocationType locationType = EnumMapper.getInstance().getEnumObject(piHdrLocation.getLocationType());
            LocationDate locationDate = null;

            if(piHdrLocation.getLocationDate() != null && piHdrLocation.getLocationDate().getType() != null) {
                LocationDateType locationDateType = EnumMapper.getInstance().getEnumObject(piHdrLocation.getLocationDate().getType());
                locationDate = Utils.getLocationDate(locationDateType, piHdrLocation.getLocationDate().getValue(), piHdrLocation.getLocationDate().getFormat());
            }

            return Utils.getLocation(locationType, piLocation.getLocationIdentifier(), piLocation.getCity(), piLocation.getSubDivision()
                    , piLocation.getLocationSystemLiteral(), Utils.getCountry(piLocation.getCountry()), Collections.singletonList(locationDate));
        }
        return null;
    }

    public static Charge getCharge(PIBRChargeType piCharge) {
        if(piCharge != null) {
            return Charge.builder()
                    .chargeType(Utils.getChargeType(piCharge.getChargeType()))
                    .paymentTerm(Utils.getPaymentTermType(piCharge.getPaymentTerm()))
                    .chargeLocation(getChargeLocation(piCharge.getChargeLocation()))
                    .build();
        }
        return null;
    }

    public static Location getChargeLocation(PIBRChargeLocationType pichargeLocation) {
        if(pichargeLocation != null && pichargeLocation.getLocationIdentifier() != null) {
            return Location.builder()
                    .identifierType(LocationIdentifierType.valueOf(pichargeLocation.getLocationIdentifier().getType().value()))
                    .identifierValue(pichargeLocation.getLocationIdentifier().getValue())
                    .locationType(EnumMapper.getInstance().getEnumObject(pichargeLocation.getLocationType().value()))
                    .city(pichargeLocation.getCity())
                    .subdivision(pichargeLocation.getSubDivision())
                    .country(Utils.getCountry(pichargeLocation.getCountry()))
                    .locationSystemLiteral(pichargeLocation.getLocationSystemLiteral())
                    .build();
        }
        return null;
    }

    public static Equipment getEquipment(PIBREquipmentType pibrEquipment) {
        if(pibrEquipment != null) {
            Equipment equipment = new Equipment();
            equipment.setCount(pibrEquipment.getEquipmentCount());

            if(pibrEquipment.getEquipmentIdentifier() != null) {

                if(Utils.getBooleanFromIndicatorValues(pibrEquipment.getEquipmentIdentifier().getActual()) != null) {
                    equipment.setIdentifierIsActual(Utils.getBooleanFromIndicatorValues(pibrEquipment.getEquipmentIdentifier().getActual()));
                }

                equipment.setIdentifierValue(pibrEquipment.getEquipmentIdentifier().getValue());
            }

            if(pibrEquipment.getEquipmentSizeType() != null) {
                PIEquipmentTypeType equipmentTypeType = pibrEquipment.getEquipmentSizeType();

                equipment.setEquipmentSizeCode(EquipmentSizeCode.builder()
                        .sizeCodeDescription(equipmentTypeType.getDescription())
                        .sizeCodeType(equipmentTypeType.getCode() != null && equipmentTypeType.getCode().getType() != null ? equipmentTypeType.getCode().getType().value() : null)
                        .sizeCodeValue(equipmentTypeType.getCode() != null ? equipmentTypeType.getCode().getValue() : null)
                        .build());
            }

            equipment.setSupplierType(pibrEquipment.getEquipmentSupplier() != null ? pibrEquipment.getEquipmentSupplier().value() : null);
            equipment.setServiceType(pibrEquipment.getServiceType() != null ? pibrEquipment.getServiceType().value() : null);

            if(Utils.getBooleanFromIndicatorValues(pibrEquipment.getFullIndicator()) != null) {
                equipment.setFullIndicator(Utils.getBooleanFromIndicatorValues(pibrEquipment.getFullIndicator()));
            }

            equipment.setNetWeight(Utils.getWeight(pibrEquipment.getEquipmentNetWeight()));
            equipment.setNetVolume(Utils.getVolume(pibrEquipment.getEquipmentNetVolume()));

            if(pibrEquipment.getReeferDetails() != null) {
                PIBREquipReeferDetailsType piReeferDetails = pibrEquipment.getReeferDetails();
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

            if(pibrEquipment.getEquipmentReferences() != null && pibrEquipment.getEquipmentReferences().getReference() != null) {
                List<EquipmentReference> equipmentReferenceList = new ArrayList<>();
                pibrEquipment.getEquipmentReferences().getReference().forEach(piEquipmentReference -> {
                    EquipmentReference equipmentReference = new EquipmentReference();
                    equipmentReference.setEquipmentReferenceValue(piEquipmentReference.getValue());
                    EquipmentReferenceType referenceType = EnumMapper.getInstance().getEnumObject(piEquipmentReference.getType());
                    equipmentReference.setEquipmentReferenceType(referenceType != null ? referenceType.name() : null);
                    equipmentReferenceList.add(equipmentReference);
                });
                equipment.setReferences(equipmentReferenceList);
            }

            equipment.setComments(pibrEquipment.getComments() != null ? Collections.singletonList(pibrEquipment.getComments().getValue()) : null);
            equipment.setSpecialServices(Utils.getSpecialService(pibrEquipment.getSpecialServices()));
            equipment.setEquipmentOutOfGaugeDetails(Utils.getOutOfGaugeDetails(pibrEquipment.getEquipmentOutOfGaugeDetails()));


            if(pibrEquipment.getEquipmentHaulage() != null) {
                EquipmentHaulage haulage = new EquipmentHaulage();
                HaulageArrangementType haulageArrangementType = EnumMapper.getInstance().getEnumObject(pibrEquipment.getEquipmentHaulage().getHaulageArrangement());
                haulage.setArrangement(haulageArrangementType != null ? haulageArrangementType.name() : null);

                List<HaulagePoint> haulagePointList = new ArrayList<>();
                if(pibrEquipment.getEquipmentHaulage().getHaulagePoint() != null) {
                    pibrEquipment.getEquipmentHaulage().getHaulagePoint().forEach(piHaulagePoint -> {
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

                                if(piHaulagePoint.getHaulageAddress().getContacts() != null && piHaulagePoint.getHaulageAddress().getContacts().getContact() != null) {
                                    PIEquipmentContactType piContact = piHaulagePoint.getHaulageAddress().getContacts().getContact();
                                    Contact contact = Contact.builder()
                                            .name(piContact.getName())
                                            .contactType(ContactType.EquipmentContact)
                                            .phones(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getPhone() : null)
                                            .emails(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getEmail() : null)
                                            .faxes(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getFax() : null)
                                            .build();
                                    haulageparty.setContacts(Collections.singletonList(contact));
                                }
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

            if(pibrEquipment.getReeferDetails() != null && pibrEquipment.getReeferDetails().getReeferParties() != null &&
            pibrEquipment.getReeferDetails().getReeferParties().getParty() != null) {
                PIBRReeferPartyType reeferParty = pibrEquipment.getReeferDetails().getReeferParties().getParty();
                TransactionParty reeferTransactionParty = Utils.getTransactionParty(reeferParty.getRole().value()
                        , reeferParty.getPartyIdentifier()
                        , reeferParty.getPartyName()
                        , reeferParty.getDUNSNumber()
                        , reeferParty.getPassThroughCode()
                        , reeferParty.getAddress()
                        , null
                        , null);

                if(reeferParty.getContacts() != null && reeferParty.getContacts().getContact() != null) {
                    PIEquipmentContactType piContact = reeferParty.getContacts().getContact();
                    Contact contact = Contact.builder()
                            .name(piContact.getName())
                            .contactType(ContactType.EquipmentContact)
                            .phones(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getPhone() : null)
                            .emails(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getEmail() : null)
                            .faxes(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getFax() : null)
                            .build();
                    reeferTransactionParty.setContacts(Collections.singletonList(contact));
                }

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

    public static ReeferHandling getReeferHandling(PIBREquipReeferDetailsType piReeferDetails) {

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



    public static PackageDetails getPackageDetails(PIBRPackageDetailsType piPackageDetails, PackageType packageType, Integer lineNumber) {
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

            if(piPackageDetails.getSplitGoodsDetails() != null && piPackageDetails.getSplitGoodsDetails().getSplitGoods() != null) {
                piPackageDetails.getSplitGoodsDetails().getSplitGoods().forEach(piSplitGoods -> {
                    if(piSplitGoods != null) {
                        SplitGoodsDetails splitGoodsDetails = new SplitGoodsDetails();
                        splitGoodsDetails.setEquipmentIdentifier(piSplitGoods.getEquipmentIdentifier());
                        splitGoodsDetails.setPackageCount(piSplitGoods.getPackageCount());
                        splitGoodsDetails.setGrossWeight(Utils.getWeight(piSplitGoods.getGrossWeight()));
                        splitGoodsDetails.setGrossVolume(Utils.getVolume(piSplitGoods.getGrossVolume()));
                        pkgDetail.addSplitGoodsDetail(splitGoodsDetails);
                    }
                });
            }
            pkgDetail.setMarks(piPackageDetails.getPackageMarks() != null ? piPackageDetails.getPackageMarks().getMarks() : null);

            List<DangerousGoods> dangerousGoodsList = new ArrayList<>();
            if(piPackageDetails.getHazardousDetails() != null) {
                piPackageDetails.getHazardousDetails().forEach(piHazardDetails -> {
                    if(piHazardDetails != null && piHazardDetails.getHazardousGoods() != null) {
                        piHazardDetails.getHazardousGoods().forEach(piHazardGoods -> {
                            if(piHazardGoods != null) {
                                dangerousGoodsList.add(ExportBRHelper.getDangerousGoods(piHazardGoods));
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

    public static String getInttraReferenceNumber(PIBRHdrReferencesType references) {
        if(references != null && references.getReference() != null) {
            return references.getReference().stream().filter(Objects::nonNull).filter(x -> PIBRHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER.equals(x.getType()))
                    .map(PIBRHdrReferenceType::getValue).findFirst().orElse("");
        }
        return null;
    }

    public static List<BRReference> getDistinctReferences(List<BRReference> brReferenceList) {
        if(brReferenceList != null) {
            return brReferenceList.stream().collect(Collectors.toSet()).stream().collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
