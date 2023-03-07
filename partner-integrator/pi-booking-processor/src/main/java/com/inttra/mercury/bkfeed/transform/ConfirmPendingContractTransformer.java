package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.dao.BookingSupplementDao;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.confirmation.types.SplitReason;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCCargoType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPendingDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCSplitDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCSplitReasonTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCTransportType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class ConfirmPendingContractTransformer implements ContractTransformer {

    private EnrichmentService enrichmentService;
    private BookingLocator bookingLocator;
    private BookingSupplementDao bookingSupplementDao;

    @Inject
    public ConfirmPendingContractTransformer(EnrichmentService enrichmentService,
                                             BookingLocator bookingLocator,
                                             BookingSupplementDao bookingSupplementDao) throws Exception {
        this.enrichmentService = enrichmentService;
        this.bookingLocator = bookingLocator;
        this.bookingSupplementDao = bookingSupplementDao;
    }

    @Override
    public BookingDetail getBookingMessage(CBookingVO bookingVO) throws Exception {

        if (bookingVO == null || bookingVO.getPartnerObj() == null || !(bookingVO.getPartnerObj() instanceof ExportBCPartInt)) {
            throw new Exception("Invalid ExportBCPartInt message");
        }

        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        ValidateAdditionalSync harmObj = bookingVO.getHarmObj();
        ExportBCPartInt exportBCPartInt = (ExportBCPartInt) bookingVO.getPartnerObj();

        if (exportBCPartInt.getHeader() != null) {
            setHeaderValues(confirmPendingMessage, exportBCPartInt.getHeader());
        }

        setChannel(confirmPendingMessage, harmObj);
        String originalInttraReferenceNumber = null;
        boolean isCarrierSplit = false;
        boolean nonInttraBooking = false;
        if (exportBCPartInt.getTransactions() != null && exportBCPartInt.getTransactions().getTransaction() != null
                && exportBCPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();

            if (content.getDetails() != null) {
                PIBCDetailsType details = content.getDetails();

                // set references
                setReferences(confirmPendingMessage, details.getReferences());

                //set carrierReferenceNumber
                setCarrierReferenceNumber(confirmPendingMessage, details.getReferences());

                // set inttrareference number
                setBookingIdentifiers(confirmPendingMessage, details.getReferences());

                // set header Party
                setHeaderParties(confirmPendingMessage, details.getParties());

                // set TransportLegs
                setTransportLegs(confirmPendingMessage, details.getTransport());

                // set PackageDetails
                setPackageDetails(confirmPendingMessage, details.getCargo());

                // set Equipments
                setEquipments(confirmPendingMessage, details.getEquipments());
            }

            if (content.getProperties() != null) {

                PIBCPropertiesType properties = content.getProperties();

                // set booking state
                setBookingState(confirmPendingMessage, properties.getBCTransactionState());

                // set Booking Dates
                setBookingDates(confirmPendingMessage, properties.getBCTransactionDate());

                // set Booking Response
                setBookingResponseType(confirmPendingMessage, properties.getBCResponseType());

                // set cargo indicators
                setCargoTypeIndicators(confirmPendingMessage, properties.getNatureOfCargo());

                // set MoveType
                setMoveType(confirmPendingMessage, properties.getMoveType());

                // set comments
                setComments(confirmPendingMessage, properties.getComments());

                // set Transaction Contact
                setTransactionContact(confirmPendingMessage, properties.getBCTransactionContact());

                // set header locations
                setHeaderLocations(confirmPendingMessage, properties.getLocations());

                // set complaince details
                setComplainceDetails(confirmPendingMessage, properties.getComplianceDetails());

                // set charge(party)
                setCharges(confirmPendingMessage, properties.getAcknowledgedCharges());

                // setReason
                setReason(confirmPendingMessage, properties.getBCPendingDetails());

                // set split
                setSplit(confirmPendingMessage, properties.getBCSplitDetails());
                if(properties.getBCSplitDetails()!=null &&
                        StringUtils.isNotBlank(properties.getBCSplitDetails().getParentInttraReference())){
                    isCarrierSplit = true;
                    originalInttraReferenceNumber = properties.getBCSplitDetails().getParentInttraReference();

                }
            }
        }

        supplementBookingContract(confirmPendingMessage, bookingVO);
        BookingDetail latestVersion = bookingLocator.getLastestVersion(confirmPendingMessage.getInttraReference());
        String bookingId = latestVersion != null ? latestVersion.getBookingId() : Utils.getNewBookingId();
        EnrichedAttributes enrichedAttributes = enrichmentService.getEnrichedAttributes(confirmPendingMessage);
       //ION-3172 - split bookings rds requirement start
        // boolean nonInttraBooking = latestVersion != null ? latestVersion.isNonInttraBooking() : true;
        if(latestVersion != null){
            nonInttraBooking = latestVersion.isNonInttraBooking();
        }else if(isCarrierSplit && StringUtils.isNotBlank(originalInttraReferenceNumber)){
            //determine if its inttra bk or standalone bk from the parent bk
            BookingDetail latestParentVersion = bookingLocator.getLastestVersion(originalInttraReferenceNumber);
            if(latestParentVersion != null){
                nonInttraBooking = latestParentVersion.isNonInttraBooking();
            }
        }else{
            nonInttraBooking = true;
        }
        //ION-3172 - split bookings rds requirement end
        BookingDetail bookingDetail = Utils.getBookingDetail(bookingId, confirmPendingMessage, enrichedAttributes, nonInttraBooking);
        log.info("Original Inttra Reference :"+originalInttraReferenceNumber);
        if(StringUtils.isNotBlank(originalInttraReferenceNumber)) {
            bookingDetail.setOriginalInttraReferenceNumber(originalInttraReferenceNumber);
        }
        return bookingDetail;
    }

    private void setCarrierReferenceNumber(ConfirmPendingMessage confirmPendingMessage, PIBCHdrReferencesType references) {
        confirmPendingMessage.setCarrierReferenceNumber(ExportBCHelper.getNamedReferenceValue(references, PIBCHdrReferenceTypeValues.BOOKING_NUMBER));
    }

    private void setReason(ConfirmPendingMessage confirmPendingMessage, PIBCPendingDetailsType bcPendingDetails) {
        if (bcPendingDetails != null && bcPendingDetails.getPendingReason() != null) {
            List<BCPendingReasonType> bcPendingReasonTypeList = new ArrayList<>();
            bcPendingDetails.getPendingReason().forEach(piBCPendingReasonType -> {
                bcPendingReasonTypeList.add(EnumMapper.getInstance().getEnumObject(piBCPendingReasonType));
            });
            confirmPendingMessage.setPendingReason(bcPendingReasonTypeList.stream().filter(Objects::nonNull).collect(Collectors.toList()));
            confirmPendingMessage.setPendingDescription(bcPendingDetails.getPendingDescription());
        }

    }

    private void setBookingIdentifiers(ConfirmPendingMessage confirmPendingMessage, PIBCHdrReferencesType references) {
        confirmPendingMessage.setInttraReference(Strings.nullToEmpty(ExportBCHelper.getInttraReferenceNumber(references)));
    }

    private void setChannel(ConfirmPendingMessage confirmPendingMessage, ValidateAdditionalSync harmObj) {
        confirmPendingMessage.setChannel(Utils.getMessageChannel(harmObj));
    }

    private void setBookingResponseType(ConfirmPendingMessage confirmPendingMessage, PIBCResponseTypeValues piResponseTypeValue) {
        confirmPendingMessage.setBookingResponseType(EnumMapper.getInstance().getEnumObject(piResponseTypeValue));
    }

    private void setHeaderValues(ConfirmPendingMessage confirmPendingMessage, ExportCoreHeaderType exportCoreHeaderType) {
        confirmPendingMessage.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        confirmPendingMessage.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState(ConfirmPendingMessage confirmPendingMessage, PIBCMessageStateTypeValues stateTypeValues) {
        confirmPendingMessage.setBookingState(EnumMapper.getInstance().getEnumObject(stateTypeValues));
    }

    private void setBookingDates(ConfirmPendingMessage confirmPendingMessage, List<PIBCHdrDateDetailsType> transactionDateList) {
        confirmPendingMessage.setMessageDate(ExportBCHelper.getBookingDate(transactionDateList, PIBCHdrDateTypeValues.MESSAGE_DATE));
        confirmPendingMessage.setSiDueDate(ExportBCHelper.getBookingDate(transactionDateList, PIBCHdrDateTypeValues.SI_DUE_DATE));
    }

    private void setComments(ConfirmPendingMessage confirmPendingMessage, PIBCPropertiesType.Comments comments) {
        if (comments != null && comments.getComment() != null && !comments.getComment().isEmpty()) {
            confirmPendingMessage.setGeneralComments(comments.getComment().stream().filter(cmt ->
                    PIBCHdrCommentTypeValues.GENERAL_COMMENTS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList()));

            confirmPendingMessage.setCarrierCommoditySummary(comments.getComment().stream().filter(cmt ->
                    PIBCHdrCommentTypeValues.CARRIER_COMMODITY_SUMMARY.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList()));

            confirmPendingMessage.setCarrierHazardousSummary(comments.getComment().stream().filter(cmt ->
                    PIBCHdrCommentTypeValues.CARRIER_HAZARDOUS_SUMMARY.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList()));

            confirmPendingMessage.setVesselRateOfExchange(comments.getComment().stream().filter(cmt ->
                    PIBCHdrCommentTypeValues.VESSEL_RATE_OF_EXCHANGE.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList()));

            confirmPendingMessage.setCarrierTermsAndConditions(comments.getComment().stream().filter(cmt ->
                    PIBCHdrCommentTypeValues.CARRIER_TERMS_AND_CONDITIONS.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList()));

            confirmPendingMessage.setCarrierReasonForChange(comments.getComment().stream().filter(cmt ->
                    PIBCHdrCommentTypeValues.CARRIER_REASON_FOR_CHANGE.equals(cmt.getType()))
                    .filter(Objects::nonNull).map(PIBCHdrCommentType::getValue).collect(Collectors.toList()));
        }

    }

    private void setTransactionContact(ConfirmPendingMessage confirmPendingMessage, PIContactType contact) {
        confirmPendingMessage.setTransactionContact(Utils.getTransactionContact(contact));
    }

    private void setCargoTypeIndicators(ConfirmPendingMessage confirmPendingMessage, PIBKCargoNatureType cargoNaturTypeIndicators) {
        if (cargoNaturTypeIndicators != null) {
            confirmPendingMessage.setCargoHazardousIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getHazardousIndicator()));

            confirmPendingMessage.setCargoControlledEnvironmentIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getControlledEnvironmentIndicator()));

            confirmPendingMessage.setCargoEnvironmentalPollutantIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getEnvironmentalPollutantIndicator()));

            confirmPendingMessage.setCargoOutofGaugeIndicator(Utils.getBooleanFromIndicatorValues(cargoNaturTypeIndicators.getOutofGaugeIndicator()));
        }
    }

    private void setMoveType(ConfirmPendingMessage confirmPendingMessage, MoveTypeValues moveType) {
        confirmPendingMessage.setMoveType(EnumMapper.getInstance().getEnumObject(moveType));
    }


    private void setComplainceDetails(ConfirmPendingMessage confirmPendingMessage, PIBKComplianceDetailsType pibkComplianceDetails) {
        confirmPendingMessage.setComplianceDetails(Utils.getManifestFiler(pibkComplianceDetails));
    }

    private void setHeaderLocations(ConfirmPendingMessage confirmPendingMessage, PIBCHdrLocationsType headerLocations) {
        if (headerLocations != null && headerLocations.getLocationDetails() != null && !headerLocations.getLocationDetails().isEmpty()) {
            List<Location> hLocationList = headerLocations.getLocationDetails().stream().filter(Objects::nonNull)
                    .map(piLocation -> ExportBCHelper.getLocation(piLocation)).collect(Collectors.toList());
            confirmPendingMessage.setTransactionLocations(hLocationList);
        }
    }

    private void setCharges(ConfirmPendingMessage confirmPendingMessage, PIBCPropertiesType.AcknowledgedCharges charges) {
        if (charges != null && charges.getCharge() != null && !charges.getCharge().isEmpty()) {
            List<BCCharge> bcChargeList = charges.getCharge().stream().filter(Objects::nonNull)
                    .map(piCharge -> ExportBCHelper.getCharge(piCharge)).collect(Collectors.toList());
            confirmPendingMessage.setAcknowledgedCharges(bcChargeList);
        }
    }

    private void setReferences(ConfirmPendingMessage confirmPendingMessage, PIBCHdrReferencesType references) {
        if (references != null && references.getReference() != null) {
            references.getReference().stream().filter(Objects::nonNull).forEach(piReference -> {
                if (piReference != null && piReference.getType() != null &&
                        !PIBCHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER.equals(piReference.getType())) {
                    ReferenceType referenceType = EnumMapper.getInstance().getEnumObject(piReference.getType());
                    if (referenceType != null) {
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

        confirmPendingMessage.setReferences(ExportBCHelper.getDistinctReferences(confirmPendingMessage.getReferences()));
    }

    private void setHeaderParties(ConfirmPendingMessage confirmPendingMessage, PIBCHdrPartiesType parties) {
        if (parties != null && parties.getParty() != null) {
            parties.getParty().forEach(hdrParty -> {
                if (hdrParty != null) {
                    TransactionParty transactionParty = ExportBCHelper.getHeaderParty(hdrParty);
                    if (transactionParty != null) {
                        confirmPendingMessage.addTransactionParty(transactionParty);
                    }
                }
            });
        }
    }


    private void setTransportLegs(ConfirmPendingMessage confirmPendingMessage, PIBCTransportType transport) {
        if (transport != null && transport.getLeg() != null) {
            transport.getLeg().forEach(carriageLeg -> {
                if (carriageLeg != null) {
                    confirmPendingMessage.addTransportLeg(ExportBCHelper.getTransportLeg(carriageLeg));
                }
            });
        }
    }


    private void setPackageDetails(ConfirmPendingMessage confirmPendingMessage, PIBCCargoType pibcCargoType) {
        if (pibcCargoType != null && pibcCargoType.getCargoLine() != null) {
            List<PackageDetails> packageDetails = new ArrayList<>();
            pibcCargoType.getCargoLine().forEach(piCargo -> {
                if (piCargo.getOuterPackage() != null && piCargo.getOuterPackage() != null) {

                    PIBCPackageDetailsType outerPackage = piCargo.getOuterPackage().getPackageDetails();
                    if (outerPackage != null) {
                        packageDetails.add(ExportBCHelper.getPackageDetails(outerPackage, PackageType.OUTER, piCargo.getLineNumber()));
                    }

                    List<PIBCInnerPackageType> innerPackages = piCargo.getOuterPackage().getInnerPackage();
                    if (innerPackages != null) {
                        innerPackages.forEach(innerPackage -> {
                            if (innerPackage != null && innerPackage.getPackageDetails() != null) {
                                packageDetails.add(ExportBCHelper.getPackageDetails(innerPackage.getPackageDetails(),
                                        PackageType.INNER, piCargo.getLineNumber()));

                                List<PIBCInnerInnerPackageType> innerInnerPackages = innerPackage.getInnerInnerPackage();
                                if (innerInnerPackages != null) {
                                    innerInnerPackages.forEach(innerinnerPackage -> {
                                        if (innerinnerPackage != null && innerinnerPackage.getPackageDetails() != null) {
                                            packageDetails.add(ExportBCHelper.getPackageDetails(innerinnerPackage.getPackageDetails(),
                                                    PackageType.INNERINNER, piCargo.getLineNumber()));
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

    private void setEquipments(ConfirmPendingMessage confirmPendingMessage, PIBCEquipmentsType pibcEquipments) {
        if (pibcEquipments != null && pibcEquipments.getEquipment() != null) {
            confirmPendingMessage.setEquipments(pibcEquipments.getEquipment().stream().filter(Objects::nonNull)
                    .map(piEquipment -> ExportBCHelper.getEquipment(piEquipment))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
        }
    }

    private void supplementBookingContract(ConfirmPendingMessage contract, CBookingVO bookingVO) {
        BookingSupplementDetails supplementDetails = bookingSupplementDao.getBookingSupplementDetails(bookingVO);
        if (supplementDetails != null) {
            if (Strings.isNullOrEmpty(contract.getCarrierReferenceNumber()) ||
                    Strings.isNullOrEmpty(contract.getShipmentId()) ||
                    contract.calcVgmDueDate() == null) {

                if (Strings.isNullOrEmpty(contract.getCarrierReferenceNumber()) && !Strings.isNullOrEmpty(supplementDetails.getCarrierReferenceNumber())) {
                    contract.setCarrierReferenceNumber(supplementDetails.getCarrierReferenceNumber());
                    contract.addReference(new BCReference(BCReferenceType.BookingNumber, supplementDetails.getCarrierReferenceNumber()));
                }

                if (Strings.isNullOrEmpty(contract.getShipmentId()) &&  !Strings.isNullOrEmpty(supplementDetails.getShipmentId())) {
                    contract.addReference(new BCReference(BCReferenceType.ShipmentID, supplementDetails.getShipmentId()));
                }

                if (contract.calcVgmDueDate() == null && supplementDetails.getVgmCutOffDate() != null) {
                    contract.setVgmDueDate(new Date(supplementDetails.getVgmCutOffDate().atStartOfDay()));
                }
            }
            if (supplementDetails.getVersionDate() != null) {
                contract.setCreationDate(new Date(supplementDetails.getVersionDate()));
            }

        }
    }

    private void setSplit(ConfirmPendingMessage contract, PIBCSplitDetailsType pibcSplitDetailsType) {
        if (pibcSplitDetailsType != null) {
            Split split = new Split();
            split.setComments(pibcSplitDetailsType.getSplitSpecifics());
            split.setDescription(pibcSplitDetailsType.getSplitDescription());
            contract.setSplit(true);
            List<PIBCSplitReasonTypeValues> pibcSplitReasonTypeValuesList = pibcSplitDetailsType.getSplitReason();
            if (pibcSplitReasonTypeValuesList != null && !pibcSplitReasonTypeValuesList.isEmpty()) {
                List<SplitReason> splitReasonList = new ArrayList<>();
                for (PIBCSplitReasonTypeValues pibcSplitReasonTypeValues : pibcSplitReasonTypeValuesList ) {
                    SplitReason splitReason = null;
                    if (pibcSplitReasonTypeValues == PIBCSplitReasonTypeValues.DOCUMENTATION) {
                        splitReason = SplitReason.Documentation;
                    }
                    if (pibcSplitReasonTypeValues == PIBCSplitReasonTypeValues.CONTAINERS_ROLLED) {
                        splitReason = SplitReason.ContainersRolled;
                    }
                    if (pibcSplitReasonTypeValues == PIBCSplitReasonTypeValues.PER_CONTAINER_RELEASE) {
                        splitReason = SplitReason.PerContainerRelease;
                    }
                    if (splitReason != null) {
                        splitReasonList.add(splitReason);
                    }
                }
                if (!splitReasonList.isEmpty()) {
                    split.setSplitReason(splitReasonList);
                }
            }
            contract.setSplitDetails(split);

        }
    }
}
