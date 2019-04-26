package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.transform.mapping.LocationTypeMapper;
import com.inttra.mercury.bkfeed.transform.mapping.ReferenceTypeMapper;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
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
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.StowageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PartyTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKSpecialServicesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCargoType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargePartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRTransportType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlTotalsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISOServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import org.apache.commons.lang3.StringUtils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class RequestAmendContractTransformer  implements  ContractTransformer{

    private BookingRequestContract bookingRequestContract;
    private ExportBRPartInt exportBRPartInt;

    public RequestAmendContractTransformer(Object exportBRPartInt) throws Exception {
        if(exportBRPartInt instanceof ExportBRPartInt) {
            this.exportBRPartInt = (ExportBRPartInt)exportBRPartInt;
        }
        else {
            throw new Exception("Invalid ExportBRPartInt message");
        }
    }

    @Override
    public BookingDetail getBookingMessage() {
        bookingRequestContract = new BookingRequestContract();

        if(exportBRPartInt.getHeader() != null) {
            setHeaderValues(exportBRPartInt.getHeader());
        }

        if(exportBRPartInt.getTransactions() != null && exportBRPartInt.getTransactions().getTransaction() != null
                && exportBRPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBRContentType content = exportBRPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBRPropertiesType properties = content.getProperties();

                // set booking state
                setBookingState(properties.getBRTransactionState());

                // set Booking Identifiers (Contract Verion & InttraReferenceNumber)
                setBookingIdentifiers(properties.getBRTransactionIdentifiers());

                // set Booking Dates
                setBookingDates(properties.getBRTransactionDate());

                //  setTotals
                setTotals(properties.getControlTotals());

                // set cargo indicators
                setCargoTypeIndicators(properties.getNatureOfCargo());

                // set ServiceType
                setServiceType(properties.getServiceType());

                // set MoveType
                setMoveType(properties.getMoveType());

                // set general comments
                setGeneralComments(properties.getComments());

                // set Transaction Contact
                setTransactionContact(properties.getBRTransactionContact());

                // set header locations
                setHeaderLocations(properties.getLocations());

                // set complaince details
                setComplainceDetails(properties.getComplianceDetails());

                // set charge(party)
                setCharges(properties.getCharges());

            }

            if(content.getDetails() != null) {
                PIBRDetailsType details = content.getDetails();

                // set references
                setReferences(details.getReferences());

                // set header Party
                setHeaderParties(details.getParties());

                // set TransportLegs
                setTransportLegs(details.getTransport());

                // set PackageDetails
                setPackageDetails(details.getCargo());

                // set Equipments
                setEquipments(details.getEquipments());
            }


        }


        return Utils.getBookingDetail(bookingRequestContract);
    }

    private void setHeaderValues(ExportCoreHeaderType exportCoreHeaderType) {
        bookingRequestContract.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        bookingRequestContract.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState(PIBRMessageStateTypeValues stateTypeValues) {
        if(stateTypeValues != null) {
            switch (stateTypeValues) {
                case BOOKING_REQUEST:
                    bookingRequestContract.setBookingState(BookingState.REQUEST);
                    break;

                case BOOKING_AMENDMENT:
                    bookingRequestContract.setBookingState(BookingState.AMEND);
                    break;

                default:
                    break;
            }
        }
    }

    private void setBookingIdentifiers(List<PITransactionIdentifiersType> transactionIdentifiers) {
        bookingRequestContract.setInttraReference(Strings.nullToEmpty(Utils.getInttraReferenceNumber(transactionIdentifiers)));
        bookingRequestContract.setContractVersion(Strings.nullToEmpty(Utils.getCurrentVersionIdentifier(transactionIdentifiers)));
    }


    private void setBookingDates(List<PIHdrDateDetailsType> transactionDateList) {
        bookingRequestContract.setCreationDate(Utils.getBookingDate(transactionDateList, PISIHdrDateTypeValues.CREATION_DATE));
        bookingRequestContract.setMessageDate(Utils.getBookingDate(transactionDateList, PISIHdrDateTypeValues.MESSAGE_DATE));
    }

    private void setGeneralComments(PIBRPropertiesType.Comments comments) {
        if(comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            List<String> commentList = comments.getComment().stream().filter(cmt -> PIBRHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                                       .filter(Objects::nonNull).map(PIBRHdrCommentType::getValue).collect(Collectors.toList());
            bookingRequestContract.setGeneralComments(commentList);
        }

    }

    private void setTransactionContact(PIContactType contact) {
        bookingRequestContract.setTransactionContact(Utils.getTransactionContact(contact));
    }


    private void setHeaderLocations(PIBRHdrLocationsType headerLocations) {
        if(headerLocations != null && headerLocations.getLocationDetails() != null && !headerLocations.getLocationDetails().isEmpty()) {
            List<Location> hLocationList =  headerLocations.getLocationDetails().stream().filter(Objects::nonNull)
                    .map(piLocation -> getLocation(piLocation)).collect(Collectors.toList());
            bookingRequestContract.setTransactionLocations(hLocationList);
        }
    }

    private void setTotals(PIControlTotalsType piControlTotals) {
        if(piControlTotals != null) {
            bookingRequestContract.setTotalEquipmentCount(piControlTotals.getTotalEquipmentCount() != null  ? BigInteger.valueOf(piControlTotals.getTotalEquipmentCount()) : null);

            bookingRequestContract.setTotalGrossVolume(Utils.getVolume(piControlTotals.getTotalGrossVolume()));

            bookingRequestContract.setTotalGrossWeight(Utils.getWeight(piControlTotals.getTotalGrossWeight()));

            bookingRequestContract.setTotalPackageCount(piControlTotals.getTotalPackageCount() != null  ?  BigInteger.valueOf(piControlTotals.getTotalPackageCount()) : null);
        }
    }

    private void setCargoTypeIndicators(PIBKCargoNatureType cargoNaturTypeIndicators) {
        if(cargoNaturTypeIndicators != null) {
            bookingRequestContract.setCargoHazardousIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getHazardousIndicator()));

            bookingRequestContract.setCargoControlledEnvironmentIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getControlledEnvironmentIndicator()));

            bookingRequestContract.setCargoEnvironmentalPollutantIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getEnvironmentalPollutantIndicator()));

            bookingRequestContract.setCargoOutofGaugeIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getOutofGaugeIndicator()));
        }
    }


    private void setMoveType(MoveTypeValues moveType) {
        bookingRequestContract.setMoveType(EnumMapper.getInstance().getEnumObject(moveType));
    }

    private void setServiceType(PISOServiceTypeValues serviceType) {
        bookingRequestContract.setServiceType(EnumMapper.getInstance().getEnumObject(serviceType));
    }

    private void setComplainceDetails(PIBKComplianceDetailsType pibkComplianceDetails) {
        bookingRequestContract.setComplianceDetails(Utils.getManifestFiler(pibkComplianceDetails));
    }

    private void setCharges(PIBRPropertiesType.Charges charges) {
        if(charges != null && charges.getCharge() != null && !charges.getCharge().isEmpty()) {
         charges.getCharge().stream().filter(Objects::nonNull).forEach(piCharge -> {
             TransactionParty party = getChargeParty(piCharge.getChargeParty());
             Charge ch = getCharge(piCharge);
             if(ch != null) {
                 party.setCharges(Collections.singletonList(ch));
             }
             bookingRequestContract.addTransactionParty(party);
         });
        }
    }

    private void setReferences(PIBRHdrReferencesType references) {
        if(references != null && references.getReference() != null) {
            references.getReference().stream().filter(Objects::nonNull).forEach(piReference -> {
                if(piReference != null  && piReference.getType() != null) {
                    ReferenceType referenceType = ReferenceTypeMapper.getInstance().getReferenceType(piReference.getType().value());
                    if(referenceType != null) {
                        BRReference reference = BRReference.builder()
                                .referenceType(BRReferenceType.valueOf(referenceType.toString()))
                                .referenceValue(piReference.getValue())
                                .dateFormat(Utils.getDateFormat(piReference.getDateFormat()))
                                .expiryDate(piReference.getExpiryDate())
                                .issueDate(piReference.getIssueDate())
                                .build();
                        bookingRequestContract.addReference(reference);
                    }
                }
            });
        }
    }

    private void setHeaderParties(PIBRHdrPartiesType parties) {
        if(parties != null && parties.getParty() != null) {
            parties.getParty().forEach(hdrParty  -> {
                if(hdrParty != null) {
                    TransactionParty transactionParty = getHeaderParty(hdrParty);
                    if(transactionParty != null) {
                        bookingRequestContract.addTransactionParty(transactionParty);
                    }
                }
            });
        }
    }

    private void setTransportLegs(PIBRTransportType transport) {
        if(transport != null && transport.getLeg() != null) {
            transport.getLeg().forEach(carriageLeg -> {
                if(carriageLeg != null) {
                    bookingRequestContract.addTransportLeg(getTransportLeg(carriageLeg));
                }
            });
        }
    }

    private void setPackageDetails(PIBRCargoType pibrCargoType) {
        if(pibrCargoType != null && pibrCargoType.getCargoLine() != null) {
            List<PackageDetails> packageDetails = new ArrayList<>();
            pibrCargoType.getCargoLine().forEach(piCargo -> {
                if(piCargo.getOuterPackage() != null && piCargo.getOuterPackage() != null) {

                    PIBRPackageDetailsType outerPackage = piCargo.getOuterPackage().getPackageDetails();
                    if(outerPackage != null) {
                        packageDetails.add(getPackageDetails(outerPackage, PackageType.OUTER, piCargo.getLineNumber()));
                    }

                    List<PIBRInnerPackageType> innerPackages = piCargo.getOuterPackage().getInnerPackage();
                    if(innerPackages != null) {
                        innerPackages.forEach(innerPackage -> {
                            if(innerPackage != null && innerPackage.getPackageDetails() != null) {
                                packageDetails.add(getPackageDetails(innerPackage.getPackageDetails(), PackageType.INNER, piCargo.getLineNumber()));

                                List<PIBRInnerInnerPackageType> innerInnerPackages = innerPackage.getInnerInnerPackage();
                                if(innerInnerPackages != null) {
                                    innerInnerPackages.forEach(innerinnerPackage -> {
                                        if(innerinnerPackage != null && innerinnerPackage.getPackageDetails() != null) {
                                            packageDetails.add(getPackageDetails(innerinnerPackage.getPackageDetails(), PackageType.INNERINNER, piCargo.getLineNumber()));
                                        }
                                    });
                                }
                            }
                        });
                    }
                }
            });

            bookingRequestContract.setPackageDetails(packageDetails.stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
    }

    private void setEquipments(PIBREquipmentsType pibrEquipments) {
        if(pibrEquipments != null && pibrEquipments.getEquipment() != null) {
           bookingRequestContract.setEquipments(pibrEquipments.getEquipment().stream().filter(Objects::nonNull)
                   .map(piEquipment -> getEquipment(piEquipment))
                   .filter(Objects::nonNull)
                   .collect(Collectors.toList()));
        }
    }


    private Equipment getEquipment(PIBREquipmentType pibrEquipment) {
        if(pibrEquipment != null) {
            Equipment equipment = new Equipment();
            equipment.setCount(pibrEquipment.getEquipmentCount());

            if(pibrEquipment.getEquipmentIdentifier() != null) {
                equipment.setIdentifierIsActual(Utils.getBooleanFromIndicatorValues(pibrEquipment.getEquipmentIdentifier().getActual()));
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
            equipment.setFullIndicator(Utils.getBooleanFromIndicatorValues(pibrEquipment.getFullIndicator()));
            equipment.setNetWeight(Utils.getWeight(pibrEquipment.getEquipmentNetWeight()));
            equipment.setNetVolume(Utils.getVolume(pibrEquipment.getEquipmentNetVolume()));

            if(pibrEquipment.getReeferDetails() != null) {
                PIBREquipReeferDetailsType piReeferDetails = pibrEquipment.getReeferDetails();
                if(piReeferDetails.getAirFlow() != null) {
                    AirFlow airFlow = new AirFlow();
                    airFlow.setType(EnumMapper.getInstance().getAirFlowType(piReeferDetails.getAirFlow().getUOM()));
                    airFlow.setValue(piReeferDetails.getAirFlow().getValue() != null ? piReeferDetails.getAirFlow().getValue().doubleValue() : null);
                    equipment.setAirFlow(airFlow);
                }

                if(piReeferDetails.getControlledAtmosphereSettings() != null) {
                    List<Atmosphere> atmosphereList = new ArrayList<>();
                    piReeferDetails.getControlledAtmosphereSettings().forEach(piAtmosphere -> {
                        Atmosphere atmosphere = new Atmosphere();
                        atmosphere.setAtmosphereSettingType(EnumMapper.getInstance().getAtmosphericSettingType(piAtmosphere.getUOM()));
                        atmosphere.setGasType(EnumMapper.getInstance().getGasType(piAtmosphere.getGas()));
                        atmosphere.setSettingValue(piAtmosphere.getValue().toPlainString());
                        atmosphereList.add(atmosphere);
                    });
                    equipment.setAtmosphere(atmosphereList);
                }

                equipment.setNonActiveReefer(Utils.getBooleanFromIndicatorValues(piReeferDetails.getInactiveReeferIndicator()));
                equipment.setTemperature(Utils.getTemperature(piReeferDetails.getTemperature()));
                equipment.setReeferHandling(getReeferHandling(piReeferDetails));
            }

            if(pibrEquipment.getEquipmentReferences() != null && pibrEquipment.getEquipmentReferences().getReference() != null) {
                List<EquipmentReference> equipmentReferenceList = new ArrayList<>();
                pibrEquipment.getEquipmentReferences().getReference().forEach(piEquipmentReference -> {
                    EquipmentReference equipmentReference = new EquipmentReference();
                    equipmentReference.setEquipmentReferenceValue(piEquipmentReference.getValue());
                    equipmentReference.setEquipmentReferenceType(EnumMapper.getInstance().getEquipmentReferenceType(piEquipmentReference.getType()).name());
                    equipmentReferenceList.add(equipmentReference);
                });
                equipment.setReferences(equipmentReferenceList);
            }

            equipment.setComments(pibrEquipment.getComments() != null ? Collections.singletonList(pibrEquipment.getComments().getValue()) : null);
            equipment.setSpecialServices(getSpecialService(pibrEquipment.getSpecialServices()));
            equipment.setEquipmentOutOfGaugeDetails(Utils.getOutOfGaugeDetails(pibrEquipment.getEquipmentOutOfGaugeDetails()));


            if(pibrEquipment.getEquipmentHaulage() != null) {
                EquipmentHaulage haulage = new EquipmentHaulage();
                HaulageArrangementType haulageArrangementType = EnumMapper.getInstance().getHaulageArrangementType(pibrEquipment.getEquipmentHaulage().getHaulageArrangement());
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
                                        HaulageDateType hDateType = EnumMapper.getInstance().getHaulageDateType(piHaulageDate.getType());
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
            return equipment;

        }
        return null;
    }



    private SpecialServices getSpecialService(PIBKSpecialServicesType pibkSpecialServices) {
        if(pibkSpecialServices != null) {
            SpecialServices splServices = new SpecialServices();
            StowageType stowageType = EnumMapper.getInstance().getStowageType(pibkSpecialServices.getStowage());
            splServices.setStowage(stowageType != null ? stowageType.name() : null);
            splServices.setFoodGradeEquipmentRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getFoodGradeEquipmentRequested()));
            splServices.setFumigationRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getFumigationRequested()));
            splServices.setGarmentOnHangersRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getGarmentOnHangersRequested()));
            splServices.setHeavyWeightTestedRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getHeavyWeightTestedRequested()));
            splServices.setSweptEquipmentRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getSweptEquipmentRequested()));
            splServices.setCleanEquipmentRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getCleanEquipmentRequested()));
            splServices.setEquipmentSubstituted(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getEquipmentSubstituted()));
            return splServices;
        }
        return null;
    }



    private ReeferHandling getReeferHandling(PIBREquipReeferDetailsType piReeferDetails) {

        if(piReeferDetails != null) {
            ReeferHandling reeferHandling = new ReeferHandling();
            reeferHandling.setComments(null); // Todo: needs correction
            reeferHandling.setEquipmentControlledAtmosphere(piReeferDetails.getControlledAtmosphereSettings() != null && !piReeferDetails.getControlledAtmosphereSettings().isEmpty());
            reeferHandling.setSuperFreezerService(Utils.getBooleanFromIndicatorValues(piReeferDetails.getSuperFreezerRequested()));
            reeferHandling.setGenSetRequired(Utils.getBooleanFromIndicatorValues(piReeferDetails.getGensetRequested()));
            reeferHandling.setHumidity(Utils.getBooleanFromIndicatorValues(piReeferDetails.getHumidificationRequested()));
            reeferHandling.setNumberOfUSDProbesForIctService(StringUtils.isNumeric(piReeferDetails.getUSDProbesCount()) ? Integer.parseInt(piReeferDetails.getUSDProbesCount()) : null);
            reeferHandling.setInTransitColdSterilization(Utils.getBooleanFromIndicatorValues(piReeferDetails.getIntransitColdSterilizationRequested()));
            reeferHandling.setNumberOfTemperatureProbesRequested(StringUtils.isNumeric(piReeferDetails.getReeferProbesCount())
                    ? Integer.parseInt(piReeferDetails.getReeferProbesCount()) : null); // Todo: Needs validation
            reeferHandling.setTemperatureVariance(piReeferDetails.getTemperatureVariance());

            if(piReeferDetails.getVentSetting() != null) {
                reeferHandling.setVentClosed(VentSettingValues.CLOSED.equals(piReeferDetails.getVentSetting()));
                reeferHandling.setVentOpened(VentSettingValues.OPEN.equals(piReeferDetails.getVentSetting()));
            }
            return reeferHandling;
        }
        return null;
    }



    private PackageDetails getPackageDetails(PIBRPackageDetailsType piPackageDetails, PackageType packageType, Integer lineNumber) {
        if(piPackageDetails != null) {
            PackageDetails pkgDetail = new PackageDetails();
            pkgDetail.setPackageType(packageType);
            pkgDetail.setLineNumber(lineNumber);
            pkgDetail.setGoodsDescription(piPackageDetails.getGoodsDescription());

            if(piPackageDetails.getGoodsClassification() != null && piPackageDetails.getGoodsClassification().getClassification() != null
                && !piPackageDetails.getGoodsClassification().getClassification().isEmpty()) {
                PIBKClassificationType pibkClassification = piPackageDetails.getGoodsClassification().getClassification().get(0);
                pkgDetail.setGoodsClassificationType(EnumMapper.getInstance().getGoodsClassificationType(pibkClassification.getType()));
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
                    pkgDetail.setTypeCode(piPackageDetails.getPackageType() != null ? piPackageDetails.getPackageType().getCode() : null);
                    pkgDetail.setTypeValue(piPackageDetails.getPackageType() != null ? piPackageDetails.getPackageType().getValue() : null);
                    break;

                case INNER:
                    pkgDetail.setInCount(piPackageDetails.getPackageCount());
                    pkgDetail.setInTypeCode(piPackageDetails.getPackageType() != null ? piPackageDetails.getPackageType().getCode() : null);
                    pkgDetail.setInTypeValue(piPackageDetails.getPackageType() != null ? piPackageDetails.getPackageType().getValue() : null);
                    break;

                case INNERINNER:
                    pkgDetail.setInInCount(piPackageDetails.getPackageCount());
                    pkgDetail.setInInTypeCode(piPackageDetails.getPackageType() != null ? piPackageDetails.getPackageType().getCode() : null);
                    pkgDetail.setInInTypeValue(piPackageDetails.getPackageType() != null ? piPackageDetails.getPackageType().getValue() : null);
                    break;

                    default:
                        break;
            }

            return pkgDetail;
        }
        return null;
    }

    private DangerousGoods getDangerousGoods(PIBRHazardousGoodsType piDangerousGoods) {
        if(piDangerousGoods != null) {
            DangerousGoods dangerousGoods = new DangerousGoods();
            if(piDangerousGoods.getIMOClassCode() != null) {
                dangerousGoods.setCode(piDangerousGoods.getIMOClassCode().size() > 0 ? piDangerousGoods.getIMOClassCode().get(0) : null);
                dangerousGoods.setImoCode1(piDangerousGoods.getIMOClassCode().size() > 0 ? piDangerousGoods.getIMOClassCode().get(0) : null);
                dangerousGoods.setImoCode2(piDangerousGoods.getIMOClassCode().size() > 1 ? piDangerousGoods.getIMOClassCode().get(1) : null);
            }

            dangerousGoods.setSubstanceNumber(piDangerousGoods.getIMDGPageNumber()); // Todo: Needs Validation
            dangerousGoods.setVersionNumber(piDangerousGoods.getIMDGVersionNumber());
            dangerousGoods.setUndgNumber(piDangerousGoods.getUNDGNumber() != null ? piDangerousGoods.getUNDGNumber().toString() : null);

            if(piDangerousGoods.getFlashpointTemperature() != null) {
                dangerousGoods.setShipmentFlashPointType(EnumMapper.getInstance().getTemperatureType(piDangerousGoods.getFlashpointTemperature().getUOM()));
                dangerousGoods.setShipmentFlashpoint(piDangerousGoods.getFlashpointTemperature().getValue().toPlainString());
            }

            dangerousGoods.setPackageDangerType(EnumMapper.getInstance().getDangerType(piDangerousGoods.getPackingGroupCode()));
            dangerousGoods.setEmsNumber(piDangerousGoods.getEMSNumber());
            dangerousGoods.setTermCardNumber(piDangerousGoods.getTremCardNumber());
            dangerousGoods.setAdditionalInformation(null); // Todo: Needs Correction
            dangerousGoods.setRadioActiveAdditionalInformation(piDangerousGoods.getRadioactiveGoodsInformation());
            dangerousGoods.setHazardInformation(piDangerousGoods.getHazardousGoodsComments()); // Todo: needs validation
            dangerousGoods.setRegulatoryInformation(piDangerousGoods.getRegulatoryInformation());
            dangerousGoods.setPackagingInformation(piDangerousGoods.getIBCPackageCode());
            dangerousGoods.setEmptyUncleanedReceptacle(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getEmptyUncleanReceptacleIndicator()));
            dangerousGoods.setSubstanceType(EnumMapper.getInstance().getHazMatSubstanceType(piDangerousGoods.getAggregationState()));
            dangerousGoods.setInhalantHazard(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getInhalantHazardIndicator()));
            dangerousGoods.setMarinePollutant(EnumMapper.getInstance().getMarinePollutantType(piDangerousGoods.getMarinePollutantStatus()));
            dangerousGoods.setShippingName(piDangerousGoods.getProperShippingName()); // Todo: needs validation
            dangerousGoods.setLimitedQuantities(Utils.getBooleanFromIndicatorValues(piDangerousGoods.getTransportInLimitedQuantitiesIndicator()));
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
                        .type(EnumMapper.getInstance().getRadioActivityType(piDangerousGoods.getRadioactivityMeasure().getUOM()))
                        .build());
            }

            if(piDangerousGoods.getAcidConcentration() != null) {
                dangerousGoods.setAcidConcentration(AcidConcentration.builder()
                        .value(piDangerousGoods.getAcidConcentration().getValue().toPlainString())
                        .type(EnumMapper.getInstance().getAcidConcentrationType(piDangerousGoods.getAcidConcentration().getUOM()))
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

    private Leg getTransportLeg(PIBRCarriageType pibrCarriage) {
        if(pibrCarriage != null) {
            return Leg.builder()
                    .stage(EnumMapper.getInstance().getTransportStageType(pibrCarriage.getTransportStage()))
                    .mode(EnumMapper.getInstance().getTransportModeType(pibrCarriage.getMode()))
                    .means(EnumMapper.getInstance().getTransportMeanType(pibrCarriage.getMeans()))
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

    private Location getLocation(PIBRLocationDetailsType piLocation, LocationType locationType) {
        if(piLocation != null) {
            LocationDate locationDate = null;

            if(piLocation.getDates() != null && piLocation.getDates().getType() != null) {
                locationDate = Utils.getLocationDate(piLocation.getDates().getType().value(),
                        piLocation.getDates().getValue(), piLocation.getDates().getFormat());
            }

            return Utils.getLocation(locationType, piLocation.getLocationIdentifier(), piLocation.getCity(), piLocation.getSubDivision(),
                    piLocation.getLocationSystemLiteral(), Utils.getCountry(piLocation.getCountry()), Collections.singletonList(locationDate));
        }
        return null;
    }

    private Location getLocation(PIBRHdrLocationType piHdrLocation) {
        if(piHdrLocation.getLocation() != null) {
            PIBKLocationType piLocation = piHdrLocation.getLocation();
            LocationType locationType = LocationTypeMapper.getInstance().getLocationType(piHdrLocation.getLocationType().value());
            LocationDate locationDate = null;

            if(piHdrLocation.getLocationDate() != null && piHdrLocation.getLocationDate().getType() != null) {
                locationDate = Utils.getLocationDate(piHdrLocation.getLocationDate().getType().value(),
                        piHdrLocation.getLocationDate().getValue(), piHdrLocation.getLocationDate().getFormat());
            }

            return Utils.getLocation(locationType, piLocation.getLocationIdentifier(), piLocation.getCity(), piLocation.getSubDivision()
                    , piLocation.getLocationSystemLiteral(), Utils.getCountry(piLocation.getCountry()), Collections.singletonList(locationDate));
        }
        return null;
    }





    private TransactionParty getChargeParty(PIBRChargePartyType chargeParty) {
        if(chargeParty != null && chargeParty.getRole() != null) {
            return Utils.getTransactionParty(
                    chargeParty.getRole().value()
                    ,chargeParty.getPartyIdentifier()
                    ,chargeParty.getPartyName()
                    ,chargeParty.getDUNSNumber()
                    ,chargeParty.getPassThroughCode()
                    ,chargeParty.getAddress()
                    ,chargeParty.getContacts()
                    ,null);
        }

        return null;
    }

    private TransactionParty getHeaderParty(PIBRHdrPartyType pibrHdrParty) {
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

    private Charge getCharge(PIBRChargeType piCharge) {
        if(piCharge != null) {
            return Charge.builder()
                    .chargeType(Utils.getChargeType(piCharge.getChargeType()))
                    .paymentTerm(Utils.getPaymentTermType(piCharge.getPaymentTerm()))
                    .chargeLocation(getChargeLocation(piCharge.getChargeLocation()))
                    .build();
        }
        return null;
    }

    private Location getChargeLocation(PIBRChargeLocationType pichargeLocation) {
        if(pichargeLocation != null && pichargeLocation.getLocationIdentifier() != null) {
            return Location.builder()
                    .identifierType(LocationIdentifierType.valueOf(pichargeLocation.getLocationIdentifier().getType().value()))
                    .identifierValue(pichargeLocation.getLocationIdentifier().getValue())
                    .locationType(LocationTypeMapper.getInstance().getLocationType(pichargeLocation.getLocationType().value()))
                    .city(pichargeLocation.getCity())
                    .subdivision(pichargeLocation.getSubDivision())
                    .country(Utils.getCountry(pichargeLocation.getCountry()))
                    .locationSystemLiteral(pichargeLocation.getLocationSystemLiteral())
                    .build();
        }
        return null;
    }



}
