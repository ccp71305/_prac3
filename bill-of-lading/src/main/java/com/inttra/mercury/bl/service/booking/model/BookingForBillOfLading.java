package com.inttra.mercury.bl.service.booking.model;

import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.validator.constraints.Length;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import static com.inttra.mercury.bl.service.booking.model.BookingContract.REFERENCE_TYPE_CARRIER_BOOKING_NUMBER;
import static com.inttra.mercury.bl.service.booking.model.BookingContract.REFERENCE_TYPE_FORWARDER_REFERENCE_NUMBER;
import static com.inttra.mercury.bl.service.booking.model.BookingContract.REFERENCE_TYPE_SHIPPER_REFERENCE_NUMBER;

@AllArgsConstructor
@Builder
public class BookingForBillOfLading {

    @Length(min = 0, max = 2)
    private List<BookingDetail> bookingDetailList;

    public boolean isCoreBooking() {
        return Stream.of(getCarrierVersion(), getCustomerVersion())
                     .flatMap(Optional::stream)
                     .map(BookingDetail::getCoreBooking)
                     .findFirst()
                     .orElse(false);
    }

    public Optional<String> getInttraReference() {
        return getCarrierVersion().map(BookingDetail::getInttraReferenceNumber);
    }

    /**
     * Retrieves the shipper reference numbers from the booking details.
     *
     * @return a list of shipper reference numbers
     */
    public List<String> getShipperReferenceNumbers() {
        return getReferenceNumbers(REFERENCE_TYPE_SHIPPER_REFERENCE_NUMBER);
    }

    /**
     * Retrieves the forwarder reference numbers from the booking details.
     *
     * @return a list of forwarder reference numbers
     */
    public List<String> getForwarderReferenceNumbers() {
        return getReferenceNumbers(REFERENCE_TYPE_FORWARDER_REFERENCE_NUMBER);
    }

    /**
     * Retrieves the carrier booking numbers from the booking details.
     *
     * @return a list of carrier booking numbers
     */
    public List<String> getCarrierBookingNumbers() {
        return getReferenceNumbers(REFERENCE_TYPE_CARRIER_BOOKING_NUMBER);
    }

   public Optional<String> getCustomerShipmentId() {
        return Stream.of(getCarrierVersion(), getCustomerVersion())
                .flatMap(Optional::stream)
                .map(BookingDetail::getPayload)
                .map(BookingContract::getShipmentId)
                .filter(shipmentId -> !Strings.isNullOrEmpty(shipmentId))
                .findFirst();
    }

    /**
     * Retrieves the origin location for the booking.
     * It first checks the place of receipt, and if not found, checks the port of load.
     *
     * @return an Optional containing the origin location if present, otherwise an empty Optional
     */
    public Optional<Location> getOrigin() {
        return this.getPlaceOfReceipt().or(() -> this.getPortOfLoad());
    }/**
     * Retrieves the destination location for the booking.
     * It first checks the place of delivery, and if not found, checks the port of discharge.
     *
     * @return an Optional containing the destination location if present, otherwise an empty Optional
     */
    public Optional<Location> getDestination() {
        return this.getPlaceOfDelivery().or(() -> this.getPortOfDischarge());
    }

   /**
     * Retrieves the customer version of the booking detail.
     * It filters the booking details to find the one without carrier status.
     *
     * @return an Optional containing the customer version of the booking detail if present, otherwise an empty Optional
     */
    private Optional<BookingDetail> getCustomerVersion() {
        return Optional.ofNullable(this.bookingDetailList).orElseGet(() -> Collections.emptyList())
                .stream()
                .filter(Objects::nonNull)
                .filter(bookingDetail -> !bookingDetail.getState().isCarrierStatus())
                .findFirst();
    }

   /**
    * Retrieves the carrier version of the booking detail.
    * It filters the booking details to find the one with carrier status.
    *
    * @return an Optional containing the carrier version of the booking detail if present, otherwise an empty Optional
    */
   private Optional<BookingDetail> getCarrierVersion() {
       return Optional.ofNullable(this.bookingDetailList).orElseGet(() -> Collections.emptyList())
               .stream()
               .filter(Objects::nonNull)
               .filter(bookingDetail -> bookingDetail.getState().isCarrierStatus())
               .findFirst();
   }

    /**
     * Retrieves the place of receipt location from the booking details.
     * It first checks the carrier version, and if not found, checks the customer version.
     *
     * @return an Optional containing the place of receipt location if present, otherwise an empty Optional
     */
    private Optional<Location> getPlaceOfReceipt() {
        return getCarrierVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPlaceOfReceipt)
                .filter(Objects::nonNull)
                .or(() -> getCustomerVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPlaceOfReceipt)
                        .filter(Objects::nonNull));
    }

    /**
     * Retrieves the place of delivery location from the booking details.
     * It first checks the carrier version, and if not found, checks the customer version.
     *
     * @return an Optional containing the place of delivery location if present, otherwise an empty Optional
     */
    private Optional<Location> getPlaceOfDelivery() {
        return getCarrierVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPlaceOfDelivery)
                .filter(Objects::nonNull)
                .or(() -> getCustomerVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPlaceOfDelivery)
                .filter(Objects::nonNull));
    }

    /**
     * Retrieves the port of load location from the booking details.
     * It first checks the carrier version, and if not found, checks the customer version.
     *
     * @return an Optional containing the port of load location if present, otherwise an empty Optional
     */
    private Optional<Location> getPortOfLoad() {
        return getCarrierVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPortOfLoad)
                .filter(Objects::nonNull)
                .or(() -> getCustomerVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPortOfLoad)
                .filter(Objects::nonNull));
    }

    /**
     * Retrieves the port of discharge location from the booking details.
     * It first checks the carrier version, and if not found, checks the customer version.
     *
     * @return an Optional containing the port of discharge location if present, otherwise an empty Optional
     */
    private Optional<Location> getPortOfDischarge() {
        return getCarrierVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPortOfDischarge)
                .filter(Objects::nonNull)
                .or(() -> getCustomerVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPortOfDischarge)
                .filter(Objects::nonNull));
    }

    private List<String> getReferenceNumbers(String referenceType) {
        return Stream.of(getCarrierVersion(), getCustomerVersion())
                .flatMap(Optional::stream)
                .map(BookingDetail::getPayload)
                .map(bookingContract -> bookingContract.getReferenceValuesByType(referenceType))
                .filter(references -> !references.isEmpty())
                .findFirst()
                .orElseGet(Collections::emptyList);
    }

}
