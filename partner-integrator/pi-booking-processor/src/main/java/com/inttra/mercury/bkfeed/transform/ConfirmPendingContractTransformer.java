package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.transform.mapping.LocationTypeMapper;
import com.inttra.mercury.bkfeed.transform.mapping.ReferenceTypeMapper;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingDetail;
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
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.StowageType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentIdentifierType;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PartyTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCCargoType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCTransportType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKSpecialServicesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConfirmPendingContractTransformer implements ContractTransformer {

    private ConfirmPendingMessage confirmPendingMessage;
    private ValidateAdditionalSync harmObj;
    private ExportBCPartInt exportBCPartInt;

    public ConfirmPendingContractTransformer(CBookingVO bookingVO) throws Exception {
        if(bookingVO != null && bookingVO.getPartnerObj() != null && bookingVO.getPartnerObj() instanceof ExportBCPartInt) {
            this.exportBCPartInt = (ExportBCPartInt) bookingVO.getPartnerObj();
        }
        else {
            throw new Exception("Invalid ExportBCPartInt message");
        }
    }

    @Override
    public BookingDetail getBookingMessage() {
        confirmPendingMessage = new ConfirmPendingMessage();

        if(exportBCPartInt.getHeader() != null) {
            setHeaderValues(exportBCPartInt.getHeader());
        }

        setChannel(harmObj);

        if(exportBCPartInt.getTransactions() != null && exportBCPartInt.getTransactions().getTransaction() != null
                && exportBCPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {

                PIBCPropertiesType properties = content.getProperties();

                // set booking state
                setBookingState(properties.getBCTransactionState());

                // set Booking Identifiers (Contract Verion & InttraReferenceNumber)
                setBookingIdentifiers(properties.getBCTransactionIdentifiers());

                // set Booking Dates
                setBookingDates(properties.getBCTransactionDate());

                // set Booking Response
                setBookingResponseType(properties.getBCResponseType());

                // set cargo indicators
                setCargoTypeIndicators(properties.getNatureOfCargo());

                // set MoveType
                setMoveType(properties.getMoveType());

                // set general comments
                setGeneralComments(properties.getComments());

                // set Transaction Contact
                setTransactionContact(properties.getBCTransactionContact());

                // set header locations
                setHeaderLocations(properties.getLocations());

                // set complaince details
                setComplainceDetails(properties.getComplianceDetails());

                // set charge(party)
                setCharges(properties.getAcknowledgedCharges());

            }

            if(content.getDetails() != null) {
                PIBCDetailsType details = content.getDetails();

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

        return Utils.getBookingDetail(confirmPendingMessage);
    }

    private void setChannel(ValidateAdditionalSync harmObj) {
        confirmPendingMessage.setChannel(Utils.getMessageChannel(harmObj));
    }

    private void setBookingResponseType(PIBCResponseTypeValues piResponseTypeValue) {
        confirmPendingMessage.setBookingResponseType(EnumMapper.getInstance().getEnumObject(piResponseTypeValue));
    }

    private void setHeaderValues(ExportCoreHeaderType exportCoreHeaderType) {
        confirmPendingMessage.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        confirmPendingMessage.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState(PIBCMessageStateTypeValues stateTypeValues) {
       confirmPendingMessage.setBookingState(EnumMapper.getInstance().getEnumObject(stateTypeValues));
    }

    private void setBookingIdentifiers(List<PITransactionIdentifiersType> transactionIdentifiers) {
        confirmPendingMessage.setInttraReference(Strings.nullToEmpty(Utils.getInttraReferenceNumber(transactionIdentifiers)));
    }


    private void setBookingDates(List<PIBCHdrDateDetailsType> transactionDateList) {
        confirmPendingMessage.setCreationDate(getBookingDate(transactionDateList, PIBCHdrDateTypeValues.CREATION_DATE));
        confirmPendingMessage.setMessageDate(getBookingDate(transactionDateList, PIBCHdrDateTypeValues.MESSAGE_DATE));
    }

    public Date getBookingDate(List<PIBCHdrDateDetailsType> transactionDateList, PIBCHdrDateTypeValues dateType) {
        if(transactionDateList != null && !transactionDateList.isEmpty()) {
            return transactionDateList.stream().filter(date -> dateType.equals(date.getType())).filter(Objects::nonNull)
                    .map(date -> Date.builder().dateValue(date.getValue()).dateFormat(DateFormat.valueOf(date.getFormat().value())).build())
                    .findFirst().orElse(null);
        }
        return null;
    }

    private void setGeneralComments(PIBCPropertiesType.Comments comments) {
        if(comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            List<String> commentList = comments.getComment().stream().filter(cmt -> PIBCHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList());
            confirmPendingMessage.setGeneralComments(commentList);
        }

    }

    private void setTransactionContact(PIContactType contact) {
        confirmPendingMessage.setTransactionContact(Utils.getTransactionContact(contact));
    }

    private void setCargoTypeIndicators(PIBKCargoNatureType cargoNaturTypeIndicators) {
        if(cargoNaturTypeIndicators != null) {
            confirmPendingMessage.setCargoHazardousIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getHazardousIndicator()));

            confirmPendingMessage.setCargoControlledEnvironmentIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getControlledEnvironmentIndicator()));

            confirmPendingMessage.setCargoEnvironmentalPollutantIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getEnvironmentalPollutantIndicator()));

            confirmPendingMessage.setCargoOutofGaugeIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getOutofGaugeIndicator()));
        }
    }

    private void setMoveType(MoveTypeValues moveType) {
        confirmPendingMessage.setMoveType(EnumMapper.getInstance().getEnumObject(moveType));
    }


    private void setComplainceDetails(PIBKComplianceDetailsType pibkComplianceDetails) {
        confirmPendingMessage.setComplianceDetails(Utils.getManifestFiler(pibkComplianceDetails));
    }

    private void setHeaderLocations(PIBCHdrLocationsType headerLocations) {
        if(headerLocations != null && headerLocations.getLocationDetails() != null && !headerLocations.getLocationDetails().isEmpty()) {
            List<Location> hLocationList =  headerLocations.getLocationDetails().stream().filter(Objects::nonNull)
                    .map(piLocation -> getLocation(piLocation)).collect(Collectors.toList());
            confirmPendingMessage.setTransactionLocations(hLocationList);
        }
    }

    private void setCharges(PIBCPropertiesType.AcknowledgedCharges charges) {
        if(charges != null && charges.getCharge() != null && !charges.getCharge().isEmpty()) {
            List<BCCharge> bcChargeList = charges.getCharge().stream().filter(Objects::nonNull)
                    .map(piCharge -> getCharge(piCharge)).collect(Collectors.toList());
            confirmPendingMessage.setAcknowledgedCharges(bcChargeList);
        }
    }

    private void setReferences(PIBCHdrReferencesType references) {
        if(references != null && references.getReference() != null) {
            references.getReference().stream().filter(Objects::nonNull).forEach(piReference -> {
                if(piReference != null  && piReference.getType() != null) {
                    ReferenceType referenceType = ReferenceTypeMapper.getInstance().getReferenceType(piReference.getType().value());
                    if(referenceType != null) {
                        BCReference reference = BCReference.builder()
                                .referenceType(BCReferenceType.valueOf(referenceType.toString()))
                                .referenceValue(piReference.getValue())
                                .dateFormat(Utils.getDateFormat(piReference.getDateFormat()))
                                .expiryDate(piReference.getExpiryDate())
                                .issueDate(piReference.getIssueDate())
                                .build();
                        confirmPendingMessage.addReference(reference);
                    }
                }
            });
        }
    }


    private BCCharge getCharge(PIBCChargeType piCharge) {
        if(piCharge != null) {
            BCCharge bcCharge = new BCCharge();
            bcCharge.setChargeNote(piCharge.getChargeNote());
            bcCharge.setChargeType(EnumMapper.getInstance().getEnumObject(piCharge.getChargeType()));
            return bcCharge;
        }
        return null;
    }

    private Location getLocation(PIBCLocationDetailsType piLocation, LocationType locationType) {
        if(piLocation != null) {
            List<LocationDate> locationDates = new ArrayList<>();

            if(piLocation.getDates() != null)  {
                locationDates.addAll(piLocation.getDates().stream().filter(Objects::nonNull).filter(lDate -> lDate.getType() != null)
                        .map(lDate -> Utils.getLocationDate(lDate.getType().value(), lDate.getValue(), lDate.getFormat()))
                        .filter(Objects::nonNull).collect(Collectors.toList()));
            }

            return Utils.getLocation(locationType, piLocation.getLocationIdentifier(), piLocation.getCity(), piLocation.getSubDivision(),
                    piLocation.getLocationSystemLiteral(), Utils.getCountry(piLocation.getCountry()), locationDates);
        }
        return null;
    }

    private Location getLocation(PIBCHdrLocationType piHdrLocation) {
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

    private void setHeaderParties(PIBCHdrPartiesType parties) {
        if(parties != null && parties.getParty() != null) {
            parties.getParty().forEach(hdrParty  -> {
                if(hdrParty != null) {
                    TransactionParty transactionParty = getHeaderParty(hdrParty);
                    if(transactionParty != null) {
                        confirmPendingMessage.addTransactionParty(transactionParty);
                    }
                }
            });
        }
    }

    private TransactionParty getHeaderParty(PIBCHdrPartyType pibcHdrParty) {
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

    private void setTransportLegs(PIBCTransportType transport) {
        if(transport != null && transport.getLeg() != null) {
            transport.getLeg().forEach(carriageLeg -> {
                if(carriageLeg != null) {
                    confirmPendingMessage.addTransportLeg(getTransportLeg(carriageLeg));
                }
            });
        }
    }

    private Leg getTransportLeg(PIBCCarriageType pibcCarriage) {
        if(pibcCarriage != null) {
            return Leg.builder()
                    .stage(EnumMapper.getInstance().getTransportStageType(pibcCarriage.getTransportStage()))
                    .mode(EnumMapper.getInstance().getTransportModeType(pibcCarriage.getMode()))
                    .means(EnumMapper.getInstance().getTransportMeanType(pibcCarriage.getMeans()))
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

    private void setPackageDetails(PIBCCargoType pibcCargoType) {
        if(pibcCargoType != null && pibcCargoType.getCargoLine() != null) {
            List<PackageDetails> packageDetails = new ArrayList<>();
            pibcCargoType.getCargoLine().forEach(piCargo -> {
                if(piCargo.getOuterPackage() != null && piCargo.getOuterPackage() != null) {

                    PIBCPackageDetailsType outerPackage = piCargo.getOuterPackage().getPackageDetails();
                    if(outerPackage != null) {
                        packageDetails.add(getPackageDetails(outerPackage, PackageType.OUTER, piCargo.getLineNumber()));
                    }

                    List<PIBCInnerPackageType> innerPackages = piCargo.getOuterPackage().getInnerPackage();
                    if(innerPackages != null) {
                        innerPackages.forEach(innerPackage -> {
                            if(innerPackage != null && innerPackage.getPackageDetails() != null) {
                                packageDetails.add(getPackageDetails(innerPackage.getPackageDetails(), PackageType.INNER, piCargo.getLineNumber()));

                                List<PIBCInnerInnerPackageType> innerInnerPackages = innerPackage.getInnerInnerPackage();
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

            confirmPendingMessage.setPackageDetails(packageDetails.stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
    }

    private PackageDetails getPackageDetails(PIBCPackageDetailsType piPackageDetails, PackageType packageType, Integer lineNumber) {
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

    private DangerousGoods getDangerousGoods(PIBCHazardousGoodsType piDangerousGoods) {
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

            return dangerousGoods;

        }
        return null;
    }

    private void setEquipments(PIBCEquipmentsType pibcEquipments) {
        if(pibcEquipments != null && pibcEquipments.getEquipment() != null) {
            confirmPendingMessage.setEquipments(pibcEquipments.getEquipment().stream().filter(Objects::nonNull)
                    .map(this::getEquipment)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
        }
    }


    private Equipment getEquipment(PIBCEquipmentType pibcEquipment) {
        if(pibcEquipment != null) {
            Equipment equipment = new Equipment();
            equipment.setCount(pibcEquipment.getEquipmentCount());

            if(pibcEquipment.getEquipmentIdentifier() != null && !pibcEquipment.getEquipmentIdentifier().isEmpty()) {
                EquipmentIdentifierType equipmentIdentifier = pibcEquipment.getEquipmentIdentifier().stream().findFirst().orElse(null);
                if(equipmentIdentifier != null) {
                    equipment.setIdentifierIsActual(Utils.getBooleanFromIndicatorValues(equipmentIdentifier.getActual()));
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
            equipment.setFullIndicator(Utils.getBooleanFromIndicatorValues(pibcEquipment.getFullIndicator()));
            equipment.setNetWeight(Utils.getWeight(pibcEquipment.getEquipmentNetWeight()));
            equipment.setNetVolume(Utils.getVolume(pibcEquipment.getEquipmentNetVolume()));

            if(pibcEquipment.getReeferDetails() != null) {
                PIBCEquipReeferDetailsType piReeferDetails = pibcEquipment.getReeferDetails();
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

            if(pibcEquipment.getEquipmentReferences() != null && pibcEquipment.getEquipmentReferences().getReference() != null) {
                List<EquipmentReference> equipmentReferenceList = new ArrayList<>();
                for (PIBCEquipReferenceType piEquipmentReference : pibcEquipment.getEquipmentReferences().getReference()) {
                    EquipmentReference equipmentReference = new EquipmentReference();
                    equipmentReference.setEquipmentReferenceValue(piEquipmentReference.getValue());
                    equipmentReference.setEquipmentReferenceType(EnumMapper.getInstance().getEnumObject(piEquipmentReference.getType()));
                    equipmentReferenceList.add(equipmentReference);
                }
                equipment.setReferences(equipmentReferenceList);
            }

            equipment.setComments(pibcEquipment.getComments() != null ? Collections.singletonList(pibcEquipment.getComments().getValue()) : null);
            equipment.setSpecialServices(getSpecialService(pibcEquipment.getSpecialServices()));
            equipment.setEquipmentOutOfGaugeDetails(Utils.getOutOfGaugeDetails(pibcEquipment.getEquipmentOutOfGaugeDetails()));


            if(pibcEquipment.getEquipmentHaulage() != null) {
                EquipmentHaulage haulage = new EquipmentHaulage();
                HaulageArrangementType haulageArrangementType = EnumMapper.getInstance().getHaulageArrangementType(pibcEquipment.getEquipmentHaulage().getHaulageArrangement());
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



    private ReeferHandling getReeferHandling(PIBCEquipReeferDetailsType piReeferDetails) {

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

}
