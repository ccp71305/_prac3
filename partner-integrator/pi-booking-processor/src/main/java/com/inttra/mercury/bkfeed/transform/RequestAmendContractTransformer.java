package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.transform.mapping.LocationTypeMapper;
import com.inttra.mercury.bkfeed.transform.mapping.ReferenceTypeMapper;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargePartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRTransportType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlTotalsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISOServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;

import java.math.BigInteger;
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
    public Contract getBookingContract() {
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
            }


        }


        return bookingRequestContract;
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
        bookingRequestContract.setMoveType(Utils.getMoveType(moveType));
    }

    private void setServiceType(PISOServiceTypeValues serviceType) {
        bookingRequestContract.setServiceType(Utils.getServiceType(serviceType));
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
