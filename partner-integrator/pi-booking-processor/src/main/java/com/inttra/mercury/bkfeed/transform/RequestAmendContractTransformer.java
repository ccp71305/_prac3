package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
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




    private Location getLocation(PIBRHdrLocationType piLocation) {
        if(piLocation.getLocation() != null && piLocation.getLocation().getLocationIdentifier() != null) {
            Location bkLocation = Utils.getPartialLocation(piLocation.getLocation());
            bkLocation.setLocationType(getLocationType(piLocation.getLocationType()));
            LocationDate locationDate = getLocationDate(piLocation.getLocationDate());
            if(locationDate != null) {
                bkLocation.setLocationDates(Collections.singletonList(locationDate));
            }
            return bkLocation;
        }
        return null;
    }

    private LocationDate getLocationDate(PIBRHdrLocDateDetailsType piLocationDate) {
        if(piLocationDate != null && piLocationDate.getFormat() != null) {
            return new LocationDate(getLocationDateType(piLocationDate.getType()), piLocationDate.getValue(), DateFormat.valueOf(piLocationDate.getFormat().value()));
        }
        return null;
    }

    private LocationDateType getLocationDateType(PIBRHdrLocDateTypeValues dateType) {
        switch (dateType) {
            case BL_RELEASE_DATE:
                return LocationDateType.BLReleaseDate;
            case LATEST_DELIVERY_DATE:
                return LocationDateType.LatestDeliveryDate;
            case EARLIEST_DEPARTURE_DATE:
                return LocationDateType.EarliestDepartureDate;
                default:
                    return null;

        }
    }


    private LocationType getLocationType(PIBRHdrLocationTypeValues headerLocationType) {
        switch (headerLocationType) {
            case BL_RELEASE_OFFICE:
                return LocationType.BLReleaseOffice;
            case PLACE_OF_PAYMENT:
                return LocationType.PlaceOfPayment;
            case GOODS_ORIGIN:
                return LocationType.GoodsOrigin;
            case BOOKING_OFFICE:
                return LocationType.BookingOffice;
            case PLACE_OF_DELIVERY:
                return LocationType.PlaceOfDelivery;
            case PLACE_OF_RECEIPT:
                return LocationType.PlaceOfReceipt;
            case PROHIBITED_TRANSSHIPMENT_LOCATION:
                return LocationType.ProhibitedTransshipmentLocation;
            case REQUESTED_TRANSSHIPMENT_LOCATION:
                return LocationType.RequestedTransshipmentLocation;
                default:
                    return null;
        }
    }

}
