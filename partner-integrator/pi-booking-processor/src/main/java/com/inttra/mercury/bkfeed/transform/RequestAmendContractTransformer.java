package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.dao.BookingSupplementDao;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.model.SOBookingRequestContract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCargoType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRTransportType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlTotalsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISOServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class RequestAmendContractTransformer implements ContractTransformer {

    private EnrichmentService enrichmentService;
    private BookingLocator bookingLocator;
    private BookingSupplementDao bookingSupplementDao;

    @Inject
    public RequestAmendContractTransformer(EnrichmentService enrichmentService,
                                           BookingLocator bookingLocator,
                                           BookingSupplementDao bookingSupplementDao) throws Exception {
        this.enrichmentService = enrichmentService;
        this.bookingLocator = bookingLocator;
        this.bookingSupplementDao = bookingSupplementDao;

    }

    @Override
    public BookingDetail getBookingMessage(CBookingVO bookingVO) throws Exception {
        BookingRequestContract requestAmendContract = getBookingRequestContract(bookingVO);
        String bookingId = null;
        if (bookingVO.getProceesorType() == NDataFeedSubType.SO_CUSTOMER) {
            SOBookingRequestContract soBookingRequestContract = getSOBookingRequestContract(requestAmendContract);
            soBookingRequestContract.setXmlPayload(Utils.marshalAnnotatedObject(bookingVO.getPartnerObj()));

            if (BookingState.REQUEST.equals(soBookingRequestContract.getBookingState())) {
                bookingId = Utils.getNewBookingId();
            } else if (BookingState.AMEND.equals(soBookingRequestContract.getBookingState())) {
                //Booking existingBooking = bookingLocator.getBookingId(soBookingRequestContract);
                bookingId = bookingLocator.getBookingId(soBookingRequestContract.getInttraReference()) != null ?
                        bookingLocator.getBookingId(soBookingRequestContract.getInttraReference()) : Utils.getNewBookingId();
            }

            return Utils.getBookingDetail(bookingId, soBookingRequestContract,
                    enrichmentService.getEnrichedAttributes(requestAmendContract), false);
        } else {
            if (BookingState.REQUEST.equals(requestAmendContract.getBookingState())) {
                bookingId = Utils.getNewBookingId();
            } else if (BookingState.AMEND.equals(requestAmendContract.getBookingState())) {
                bookingId = bookingLocator.getBookingId(requestAmendContract.getInttraReference()) != null ?
                        bookingLocator.getBookingId(requestAmendContract.getInttraReference()) : Utils.getNewBookingId();

            }
            return Utils.getBookingDetail(bookingId, requestAmendContract,
                    enrichmentService.getEnrichedAttributes(requestAmendContract), false);
        }
    }

    public BookingRequestContract getBookingRequestContract(CBookingVO bookingVO) throws Exception {
        try {
            if (bookingVO == null || bookingVO.getPartnerObj() == null || !(bookingVO.getPartnerObj() instanceof ExportBRPartInt)) {
                throw new Exception("Invalid ExportBRPartInt message");
            }

            log.info("Transformation started : BookingRequest");
            BookingRequestContract bookingRequestContract = new BookingRequestContract();
            ValidateAdditionalSync harmObj = bookingVO.getHarmObj();
            StringAttributeTypeType msgIdentifier = getMessageIdentifier(harmObj);
            if (msgIdentifier != null && "CustomerReference".equalsIgnoreCase(msgIdentifier.getType())) {
                bookingRequestContract.setShipmentId(msgIdentifier.getValue());
            }

            ExportBRPartInt exportBRPartInt = (ExportBRPartInt) bookingVO.getPartnerObj();

            if (exportBRPartInt.getHeader() != null) {
                setHeaderValues(bookingRequestContract, exportBRPartInt.getHeader());
            }

            setChannel(bookingRequestContract, harmObj);

            if (exportBRPartInt.getTransactions() != null && exportBRPartInt.getTransactions().getTransaction() != null
                    && exportBRPartInt.getTransactions().getTransaction().getContent() != null) {
                PIBRContentType content = exportBRPartInt.getTransactions().getTransaction().getContent();

                if (content.getDetails() != null) {
                    PIBRDetailsType details = content.getDetails();

                    // set references
                    setReferences(bookingRequestContract, details.getReferences());

                    // set inttrareferencenumber
                    setInttraReferenceNumber(bookingRequestContract, details.getReferences());

                    // set carrier reference number
                    setCarrierReferenceNumber(bookingRequestContract, details.getReferences());

                    // set header Party
                    setHeaderParties(bookingRequestContract, details.getParties());

                    // set TransportLegs
                    setTransportLegs(bookingRequestContract, details.getTransport());

                    // set PackageDetails
                    setPackageDetails(bookingRequestContract, details.getCargo());

                    // set Equipments
                    setEquipments(bookingRequestContract, details.getEquipments());
                }

                if (content.getProperties() != null) {
                    PIBRPropertiesType properties = content.getProperties();

                    // set booking state
                    setBookingState(bookingRequestContract, properties.getBRTransactionState());

                    // set Booking Identifiers (Contract Verion )
                    setBookingIdentifiers(bookingRequestContract, properties.getBRTransactionIdentifiers());

                    // set Booking Dates
                    setBookingDates(bookingRequestContract, properties.getBRTransactionDate());

                    //  setTotals
                    setTotals(bookingRequestContract, properties.getControlTotals());

                    // set cargo indicators
                    setCargoTypeIndicators(bookingRequestContract, properties.getNatureOfCargo());

                    // set ServiceType
                    setServiceType(bookingRequestContract, properties.getServiceType());

                    // set MoveType
                    setMoveType(bookingRequestContract, properties.getMoveType());

                    // set general comments
                    setGeneralComments(bookingRequestContract, properties.getComments());

                    // set Transaction Contact
                    setTransactionContact(bookingRequestContract, properties.getBRTransactionContact());

                    // set header locations
                    setHeaderLocations(bookingRequestContract, properties.getLocations());

                    // set complaince details
                    setComplainceDetails(bookingRequestContract, properties.getComplianceDetails());

                    // set charge(party)
                    setCharges(bookingRequestContract, properties.getCharges());

                }


            }
            supplementBookingContract(bookingRequestContract, bookingVO);
            return bookingRequestContract;
        } catch (Exception ex) {
            log.error("Error during transformation: ", ex);
            throw ex;
        }
    }

    private SOBookingRequestContract getSOBookingRequestContract(BookingRequestContract bookingRequestContract) {
        SOBookingRequestContract soBookingRequestContract  = new SOBookingRequestContract();
        soBookingRequestContract.setBookingState(bookingRequestContract.getBookingState());
        soBookingRequestContract.setSenderID(bookingRequestContract.getSenderID());
        soBookingRequestContract.setPayloadID(bookingRequestContract.getPayloadID());
        soBookingRequestContract.setChannel(bookingRequestContract.getChannel());
        soBookingRequestContract.setMessageDate(bookingRequestContract.getMessageDate());
        soBookingRequestContract.setCreationDate(bookingRequestContract.getCreationDate());
        soBookingRequestContract.setInttraReference(bookingRequestContract.getInttraReference());
        soBookingRequestContract.setCarrierReferenceNumber(bookingRequestContract.getCarrierReferenceNumber());
        soBookingRequestContract.setShipmentId(bookingRequestContract.getShipmentId());
        soBookingRequestContract.setTransactionContact(bookingRequestContract.getTransactionContact());
        soBookingRequestContract.setCargoHazardousIndicator(bookingRequestContract.getCargoHazardousIndicator());
        soBookingRequestContract.setCargoControlledEnvironmentIndicator(bookingRequestContract.getCargoControlledEnvironmentIndicator());
        soBookingRequestContract.setCargoEnvironmentalPollutantIndicator(bookingRequestContract.getCargoEnvironmentalPollutantIndicator());
        soBookingRequestContract.setCargoOutofGaugeIndicator(bookingRequestContract.getCargoOutofGaugeIndicator());
        soBookingRequestContract.setMoveType(bookingRequestContract.getMoveType());
        soBookingRequestContract.setServiceType(bookingRequestContract.getServiceType());
        soBookingRequestContract.setComplianceDetails(bookingRequestContract.getComplianceDetails());
        soBookingRequestContract.setGeneralComments(bookingRequestContract.getGeneralComments());
        soBookingRequestContract.setCustomerChangeSummary(bookingRequestContract.getCustomerChangeSummary());
        soBookingRequestContract.setTransactionLocations(bookingRequestContract.getTransactionLocations());
        soBookingRequestContract.setReferences(bookingRequestContract.getReferences());
        soBookingRequestContract.setParties(bookingRequestContract.getParties());
        soBookingRequestContract.setTransportLegs(bookingRequestContract.getTransportLegs());
        soBookingRequestContract.setGlobalId(bookingRequestContract.getGlobalId());
        soBookingRequestContract.setSpotRateId(bookingRequestContract.getSpotRateId());
        soBookingRequestContract.setSenderID(bookingRequestContract.getSenderID());
        soBookingRequestContract.setPackageDetails(bookingRequestContract.getPackageDetails());
        soBookingRequestContract.setEquipments(bookingRequestContract.getEquipments());
        soBookingRequestContract.setRoutingInstructions(bookingRequestContract.getRoutingInstructions());
        return  soBookingRequestContract;
    }

    private void setInttraReferenceNumber(BookingRequestContract bookingRequestContract, PIBRHdrReferencesType references) {
        bookingRequestContract.setInttraReference(ExportBRHelper.getInttraReferenceNumber(references));
    }

    private void setCarrierReferenceNumber(BookingRequestContract bookingRequestContract, PIBRHdrReferencesType references) {
        bookingRequestContract.setCarrierReferenceNumber(ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.BOOKING_NUMBER));
    }

    private void setShipmentId(BookingRequestContract bookingRequestContract, PIBRHdrReferencesType references) {
        bookingRequestContract.setShipmentId(ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.SHIPMENT_ID));
    }

    private void setChannel(BookingRequestContract bookingRequestContract, ValidateAdditionalSync harmObj) {
        bookingRequestContract.setChannel(Utils.getMessageChannel(harmObj));
    }

    private void setHeaderValues(BookingRequestContract bookingRequestContract, ExportCoreHeaderType exportCoreHeaderType) {
        bookingRequestContract.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        bookingRequestContract.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState(BookingRequestContract bookingRequestContract, PIBRMessageStateTypeValues stateTypeValues) {
        if (stateTypeValues != null) {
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

    private void setBookingIdentifiers(BookingRequestContract bookingRequestContract, List<PITransactionIdentifiersType> transactionIdentifiers) {
        bookingRequestContract.setContractVersion(Strings.nullToEmpty(Utils.getCurrentVersionIdentifier(transactionIdentifiers)));
    }


    private void setBookingDates(BookingRequestContract bookingRequestContract, List<PIHdrDateDetailsType> transactionDateList) {
        bookingRequestContract.setMessageDate(Utils.getBookingDate(transactionDateList, PISIHdrDateTypeValues.MESSAGE_DATE));
    }

    private void setGeneralComments(BookingRequestContract bookingRequestContract, PIBRPropertiesType.Comments comments) {
        if (comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            List<String> commentList = comments.getComment().stream().filter(cmt -> PIBRHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBRHdrCommentType::getValue).collect(Collectors.toList());
            bookingRequestContract.setGeneralComments(commentList);

            List<String> customerChangeSummaryList = comments.getComment().stream().filter(cmt -> PIBRHdrCommentTypeValues.CUSTOMER_CHANGE_SUMMARY.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBRHdrCommentType::getValue).collect(Collectors.toList());
            bookingRequestContract.setCustomerChangeSummary(customerChangeSummaryList);

            //ION-3091 start
            List<String> routingInstructions = comments.getComment().stream().filter(cmt -> PIBRHdrCommentTypeValues.ROUTING_INSTRUCTIONS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBRHdrCommentType::getValue).collect(Collectors.toList());
            bookingRequestContract.setRoutingInstructions(routingInstructions);
            //ION-3091 end
        }

    }

    private void setTransactionContact(BookingRequestContract bookingRequestContract, PIContactType contact) {
        bookingRequestContract.setTransactionContact(Utils.getTransactionContact(contact));
    }


    private void setHeaderLocations(BookingRequestContract bookingRequestContract, PIBRHdrLocationsType headerLocations) {
        if (headerLocations != null && headerLocations.getLocationDetails() != null && !headerLocations.getLocationDetails().isEmpty()) {
            List<Location> hLocationList = headerLocations.getLocationDetails().stream().filter(Objects::nonNull)
                    .map(piLocation -> ExportBRHelper.getLocation(piLocation)).collect(Collectors.toList());
            bookingRequestContract.setTransactionLocations(hLocationList);
        }
    }

    private void setTotals(BookingRequestContract bookingRequestContract, PIControlTotalsType piControlTotals) {
        if (piControlTotals != null) {
            bookingRequestContract.setTotalEquipmentCount(piControlTotals.getTotalEquipmentCount() != null ? BigInteger.valueOf(piControlTotals.getTotalEquipmentCount()) : null);

            bookingRequestContract.setTotalGrossVolume(Utils.getVolume(piControlTotals.getTotalGrossVolume()));

            bookingRequestContract.setTotalGrossWeight(Utils.getWeight(piControlTotals.getTotalGrossWeight()));

            bookingRequestContract.setTotalPackageCount(piControlTotals.getTotalPackageCount() != null ? BigInteger.valueOf(piControlTotals.getTotalPackageCount()) : null);
        }
    }

    private void setCargoTypeIndicators(BookingRequestContract bookingRequestContract, PIBKCargoNatureType cargoNaturTypeIndicators) {
        if (cargoNaturTypeIndicators != null) {
            bookingRequestContract.setCargoHazardousIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getHazardousIndicator()));

            bookingRequestContract.setCargoControlledEnvironmentIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getControlledEnvironmentIndicator()));

            bookingRequestContract.setCargoEnvironmentalPollutantIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getEnvironmentalPollutantIndicator()));

            bookingRequestContract.setCargoOutofGaugeIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getOutofGaugeIndicator()));
        }
    }


    private void setMoveType(BookingRequestContract bookingRequestContract, MoveTypeValues moveType) {
        bookingRequestContract.setMoveType(EnumMapper.getInstance().getEnumObject(moveType));
    }

    private void setServiceType(BookingRequestContract bookingRequestContract, PISOServiceTypeValues serviceType) {
        bookingRequestContract.setServiceType(EnumMapper.getInstance().getEnumObject(serviceType));
    }

    private void setComplainceDetails(BookingRequestContract bookingRequestContract, PIBKComplianceDetailsType pibkComplianceDetails) {
        bookingRequestContract.setComplianceDetails(Utils.getManifestFiler(pibkComplianceDetails));
    }

    private void setCharges(BookingRequestContract bookingRequestContract, PIBRPropertiesType.Charges charges) {
        if (charges != null && charges.getCharge() != null && !charges.getCharge().isEmpty()) {
            charges.getCharge().stream().filter(Objects::nonNull).forEach(piCharge -> {
                if (piCharge != null && piCharge.getChargeParty() != null && piCharge.getChargeParty().getRole() != null) {
                    PartyRole bookingContractPartyRole = EnumMapper.getInstance().getEnumObject(piCharge.getChargeParty().getRole());
                    if (bookingContractPartyRole != null) {
                        // booking parties are already mapped and charge parties must be the subset of header parties
                        TransactionParty party = bookingRequestContract.getParty(bookingContractPartyRole);
                        Charge ch = ExportBRHelper.getCharge(piCharge);

                        if (party != null && ch != null) {
                            if (party.getCharges() == null) {
                                party.setCharges(Arrays.asList(ch));
                            } else {
                                party.getCharges().add(ch);
                            }
                        }
                    }
                }
            });
        }
    }

    private void setReferences(BookingRequestContract bookingRequestContract, PIBRHdrReferencesType references) {
        if (references != null && references.getReference() != null) {
            references.getReference().stream().filter(Objects::nonNull).forEach(piReference -> {
                if (piReference != null && piReference.getType() != null &&
                        !PIBRHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER.equals(piReference.getType())) {
                    ReferenceType referenceType = EnumMapper.getInstance().getEnumObject(piReference.getType());
                    if (referenceType != null) {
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

        bookingRequestContract.setReferences(ExportBRHelper.getDistinctReferences(bookingRequestContract.getReferences()));
    }

    private void setHeaderParties(BookingRequestContract bookingRequestContract, PIBRHdrPartiesType parties) {
        ExportBRHelper.getHeaderParties(parties).forEach(hdrPaty -> {
            bookingRequestContract.addTransactionParty(hdrPaty);
        });
    }

    private void setTransportLegs(BookingRequestContract bookingRequestContract, PIBRTransportType transport) {
        if (transport != null && transport.getLeg() != null) {
            transport.getLeg().forEach(carriageLeg -> {
                if (carriageLeg != null) {
                    bookingRequestContract.addTransportLeg(ExportBRHelper.getTransportLeg(carriageLeg));
                }
            });
        }
    }

    private void setPackageDetails(BookingRequestContract bookingRequestContract, PIBRCargoType pibrCargoType) {
        if (pibrCargoType != null && pibrCargoType.getCargoLine() != null) {
            List<PackageDetails> packageDetails = new ArrayList<>();
            pibrCargoType.getCargoLine().forEach(piCargo -> {
                if (piCargo.getOuterPackage() != null && piCargo.getOuterPackage() != null) {

                    PIBRPackageDetailsType outerPackage = piCargo.getOuterPackage().getPackageDetails();
                    if (outerPackage != null) {
                        packageDetails.add(ExportBRHelper.getPackageDetails(outerPackage, PackageType.OUTER, piCargo.getLineNumber()));
                    }

                    List<PIBRInnerPackageType> innerPackages = piCargo.getOuterPackage().getInnerPackage();
                    if (innerPackages != null) {
                        innerPackages.forEach(innerPackage -> {
                            if (innerPackage != null && innerPackage.getPackageDetails() != null) {
                                packageDetails.add(ExportBRHelper.getPackageDetails(innerPackage.getPackageDetails(),
                                        PackageType.INNER, piCargo.getLineNumber()));

                                List<PIBRInnerInnerPackageType> innerInnerPackages = innerPackage.getInnerInnerPackage();
                                if (innerInnerPackages != null) {
                                    innerInnerPackages.forEach(innerinnerPackage -> {
                                        if (innerinnerPackage != null && innerinnerPackage.getPackageDetails() != null) {
                                            packageDetails.add(ExportBRHelper.getPackageDetails(innerinnerPackage.getPackageDetails(),
                                                    PackageType.INNERINNER, piCargo.getLineNumber()));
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

    private void setEquipments(BookingRequestContract bookingRequestContract, PIBREquipmentsType pibrEquipments) {
        if (pibrEquipments != null && pibrEquipments.getEquipment() != null) {
            bookingRequestContract.setEquipments(pibrEquipments.getEquipment().stream().filter(Objects::nonNull)
                    .map(piEquipment -> ExportBRHelper.getEquipment(piEquipment))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
        }
    }

    private StringAttributeTypeType getMessageIdentifier(ValidateAdditionalSync harmObj) {
        if (harmObj.getIPayloadBody() != null)
            return harmObj.getIPayloadBody().getTransactions().getTransaction().get(0).getContent().getProperties().getMessageIdentifier();
        return null;
    }

    private void supplementBookingContract(BookingRequestContract contract, CBookingVO bookingVO) {
        BookingSupplementDetails supplementDetails = bookingSupplementDao.getBookingSupplementDetails(bookingVO);
        if (supplementDetails != null) {
            if (Strings.isNullOrEmpty(contract.getCarrierReferenceNumber()) ||
                    Strings.isNullOrEmpty(contract.getShipmentId())) {

                if (Strings.isNullOrEmpty(contract.getCarrierReferenceNumber()) && !Strings.isNullOrEmpty(supplementDetails.getCarrierReferenceNumber())) {
                    contract.setCarrierReferenceNumber(supplementDetails.getCarrierReferenceNumber());
                    contract.addReference(new BRReference(BRReferenceType.BookingNumber, supplementDetails.getCarrierReferenceNumber()));
                }
                if (Strings.isNullOrEmpty(contract.getShipmentId()) && !Strings.isNullOrEmpty(supplementDetails.getShipmentId())) {
                    contract.setShipmentId(supplementDetails.getShipmentId());
                    contract.addReference(new BRReference(BRReferenceType.ShipmentID, supplementDetails.getShipmentId()));
                }
            }

            if (supplementDetails.getVersionDate() != null) {
                contract.setCreationDate(new Date(supplementDetails.getVersionDate()));
            }
        }
    }
}
