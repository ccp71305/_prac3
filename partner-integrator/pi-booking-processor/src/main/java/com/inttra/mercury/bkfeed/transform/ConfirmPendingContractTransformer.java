package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.transform.mapping.LocationTypeMapper;
import com.inttra.mercury.bkfeed.transform.mapping.ReferenceTypeMapper;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConfirmPendingContractTransformer implements ContractTransformer {

    private ConfirmPendingMessage confirmPendingMessage;
    private ExportBCPartInt exportBCPartInt;

    public ConfirmPendingContractTransformer(Object exportBCPartInt) throws Exception {
        if(exportBCPartInt instanceof ExportBCPartInt) {
            this.exportBCPartInt = (ExportBCPartInt) exportBCPartInt;
        }
        else {
            throw new Exception("Invalid ExportBRPartInt message");
        }
    }

    @Override
    public BookingDetail getBookingMessage() {
        confirmPendingMessage = new ConfirmPendingMessage();

        if(exportBCPartInt.getHeader() != null) {
            setHeaderValues(exportBCPartInt.getHeader());
        }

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
}
