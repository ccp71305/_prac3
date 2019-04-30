package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.transform.mapping.ReferenceTypeMapper;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingDetail;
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
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCTransportType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConfirmPendingContractTransformer implements ContractTransformer {

    private ConfirmPendingMessage confirmPendingMessage;
    private ValidateAdditionalSync harmObj;
    private ExportBCPartInt exportBCPartInt;
    private EnrichmentService enrichmentService;

    public ConfirmPendingContractTransformer(CBookingVO bookingVO, EnrichmentService enrichmentService) throws Exception {
        if(bookingVO != null && bookingVO.getPartnerObj() != null && bookingVO.getPartnerObj() instanceof ExportBCPartInt) {
            this.exportBCPartInt = (ExportBCPartInt) bookingVO.getPartnerObj();
            this.harmObj = bookingVO.getHarmObj();
            this.enrichmentService = enrichmentService;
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

        EnrichedAttributes enrichedAttributes = enrichmentService.getEnrichedAttributes(confirmPendingMessage);
        return Utils.getBookingDetail(confirmPendingMessage, enrichedAttributes);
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
        confirmPendingMessage.setCreationDate(ExportBCHelper.getBookingDate(transactionDateList, PIBCHdrDateTypeValues.CREATION_DATE));
        confirmPendingMessage.setMessageDate(ExportBCHelper.getBookingDate(transactionDateList, PIBCHdrDateTypeValues.MESSAGE_DATE));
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
                    .map(piLocation -> ExportBCHelper.getLocation(piLocation)).collect(Collectors.toList());
            confirmPendingMessage.setTransactionLocations(hLocationList);
        }
    }

    private void setCharges(PIBCPropertiesType.AcknowledgedCharges charges) {
        if(charges != null && charges.getCharge() != null && !charges.getCharge().isEmpty()) {
            List<BCCharge> bcChargeList = charges.getCharge().stream().filter(Objects::nonNull)
                    .map(piCharge -> ExportBCHelper.getCharge(piCharge)).collect(Collectors.toList());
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

    private void setHeaderParties(PIBCHdrPartiesType parties) {
        if(parties != null && parties.getParty() != null) {
            parties.getParty().forEach(hdrParty  -> {
                if(hdrParty != null) {
                    TransactionParty transactionParty = ExportBCHelper.getHeaderParty(hdrParty);
                    if(transactionParty != null) {
                        confirmPendingMessage.addTransactionParty(transactionParty);
                    }
                }
            });
        }
    }


    private void setTransportLegs(PIBCTransportType transport) {
        if(transport != null && transport.getLeg() != null) {
            transport.getLeg().forEach(carriageLeg -> {
                if(carriageLeg != null) {
                    confirmPendingMessage.addTransportLeg(ExportBCHelper.getTransportLeg(carriageLeg));
                }
            });
        }
    }



    private void setPackageDetails(PIBCCargoType pibcCargoType) {
        if(pibcCargoType != null && pibcCargoType.getCargoLine() != null) {
            List<PackageDetails> packageDetails = new ArrayList<>();
            pibcCargoType.getCargoLine().forEach(piCargo -> {
                if(piCargo.getOuterPackage() != null && piCargo.getOuterPackage() != null) {

                    PIBCPackageDetailsType outerPackage = piCargo.getOuterPackage().getPackageDetails();
                    if(outerPackage != null) {
                        packageDetails.add(ExportBCHelper.getPackageDetails(outerPackage, PackageType.OUTER, piCargo.getLineNumber()));
                    }

                    List<PIBCInnerPackageType> innerPackages = piCargo.getOuterPackage().getInnerPackage();
                    if(innerPackages != null) {
                        innerPackages.forEach(innerPackage -> {
                            if(innerPackage != null && innerPackage.getPackageDetails() != null) {
                                packageDetails.add(ExportBCHelper.getPackageDetails(innerPackage.getPackageDetails(),
                                        PackageType.INNER, piCargo.getLineNumber()));

                                List<PIBCInnerInnerPackageType> innerInnerPackages = innerPackage.getInnerInnerPackage();
                                if(innerInnerPackages != null) {
                                    innerInnerPackages.forEach(innerinnerPackage -> {
                                        if(innerinnerPackage != null && innerinnerPackage.getPackageDetails() != null) {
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

    private void setEquipments(PIBCEquipmentsType pibcEquipments) {
        if(pibcEquipments != null && pibcEquipments.getEquipment() != null) {
            confirmPendingMessage.setEquipments(pibcEquipments.getEquipment().stream().filter(Objects::nonNull)
                    .map(piEquipment -> ExportBCHelper.getEquipment(piEquipment))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
        }
    }

}
