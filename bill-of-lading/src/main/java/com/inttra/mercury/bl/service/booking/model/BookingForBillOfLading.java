package com.inttra.mercury.bl.service.booking.model;

import lombok.AllArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class BookingForBillOfLading {

    @Length(min = 1, max = 2)
    private List<BookingDetail> bookingDetailList;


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
                .or(() -> getCustomerVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPlaceOfReceipt));
    }

    /**
     * Retrieves the place of delivery location from the booking details.
     * It first checks the carrier version, and if not found, checks the customer version.
     *
     * @return an Optional containing the place of delivery location if present, otherwise an empty Optional
     */
    private Optional<Location> getPlaceOfDelivery() {
        return getCarrierVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPlaceOfDelivery)
                .or(() -> getCustomerVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPlaceOfDelivery));
    }

    /**
     * Retrieves the port of load location from the booking details.
     * It first checks the carrier version, and if not found, checks the customer version.
     *
     * @return an Optional containing the port of load location if present, otherwise an empty Optional
     */
    private Optional<Location> getPortOfLoad() {
        return getCarrierVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPortOfLoad)
                .or(() -> getCustomerVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPortOfLoad));
    }

    /**
     * Retrieves the port of discharge location from the booking details.
     * It first checks the carrier version, and if not found, checks the customer version.
     *
     * @return an Optional containing the port of discharge location if present, otherwise an empty Optional
     */
    private Optional<Location> getPortOfDischarge() {
        return getCarrierVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPortOfDischarge)
                .or(() -> getCustomerVersion().map(BookingDetail::getPayload).flatMap(BookingContract::getPortOfDischarge));
    }

}
