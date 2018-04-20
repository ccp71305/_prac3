package com.inttra.mercury.shipment.mapper;

import com.inttra.mercury.shipment.model.BookingCargoModel;
import com.inttra.mercury.shipment.model.BookingContainerModel;
import com.inttra.mercury.shipment.model.BookingLegModel;
import com.inttra.mercury.shipment.model.BookingLocationModel;
import com.inttra.mercury.shipment.model.DynamoDBShipmentBooking;
import com.inttra.mercury.shipment.model.DynamoDBShipmentSi;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.rto.BookingContainer;
import com.inttra.mercury.shipment.rto.BookingLeg;
import com.inttra.mercury.shipment.rto.BookingLocationDetail;
import com.inttra.mercury.shipment.rto.Cargo;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *
 *
 */
public class RestMapper {

    private static final String BOOKING_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss.SSSSSS";

    public static List<Booking> mapBookingData(List<DynamoDBShipmentBooking> dynamoDBShipmentBookingData) {
        if (dynamoDBShipmentBookingData != null) {
            return dynamoDBShipmentBookingData.stream()
                    .map((DynamoDBShipmentBooking dynamoDBShipmentBooking) -> {
                        return mapBooking(dynamoDBShipmentBooking);
                    }).filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public static List<Booking> mapSiData(List<DynamoDBShipmentSi> siData) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    public static Booking mapBooking(DynamoDBShipmentBooking dynamoDBShipmentBooking) {
        if (dynamoDBShipmentBooking == null) {
            return null;
        }
        Booking booking = new Booking();
        booking.setCurrentStatus(dynamoDBShipmentBooking.getCurrentStatus());
        booking.setCreationDate(parseToZonedDateTime(dynamoDBShipmentBooking.getCreationDate(), BOOKING_DATE_PATTERN));
        booking.setOcbnNumber(dynamoDBShipmentBooking.getOcbnNumber());
        booking.setVersionDate(parseToZonedDateTime(dynamoDBShipmentBooking.getVersionDate(), BOOKING_DATE_PATTERN));
        booking.setMoveType(dynamoDBShipmentBooking.getMoveType());
        booking.setLegs(mapLegs(dynamoDBShipmentBooking.getLegs()));
        booking.setContainers(mapContainers(dynamoDBShipmentBooking.getContainers()));
        booking.setCargo(mapCargo(dynamoDBShipmentBooking.getCargos()));
        return booking;
    }

    public static List<BookingContainer> mapContainers(List<BookingContainerModel> containers) {
        if (containers == null) {
            return Collections.emptyList();
        }
        return containers.stream().map((BookingContainerModel bookingContainerModel) -> {
            return mapContainer(bookingContainerModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static List<Cargo> mapCargo(List<BookingCargoModel> cargo) {
        if (cargo == null) {
            return Collections.emptyList();
        }
        return cargo.stream().map((BookingCargoModel bookingCargoModel) -> {
            return mapCargo(bookingCargoModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static BookingContainer mapContainer(BookingContainerModel bookingContainerModel) {
        if (bookingContainerModel == null) {
            return null;
        }
        BookingContainer bookingContainer = new BookingContainer();
        bookingContainer.setContainerNumber(bookingContainerModel.getContainerNumber());
        bookingContainer.setContainerProfileCode(bookingContainerModel.getContainerNumber());
        return bookingContainer;
    }

    public static Cargo mapCargo(BookingCargoModel bookingCargoModel) {
        if (bookingCargoModel == null) {
            return null;
        }
        Cargo cargo = new Cargo();
        cargo.setDescription(bookingCargoModel.getDescription());
        cargo.setPackageCount(bookingCargoModel.getPackageCount());
        cargo.setPackageType(bookingCargoModel.getPackageType());
        return cargo;
    }

    public static List<BookingLeg> mapLegs(List<BookingLegModel> legs) {
        if (legs == null) {
            return Collections.emptyList();
        }
        return legs.stream().map((BookingLegModel bookingLegModel) -> {
            return mapLeg(bookingLegModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static BookingLeg mapLeg(BookingLegModel bookingLegModel) {
        if (bookingLegModel == null) {
            return null;
        }
        BookingLeg bookingLeg = new BookingLeg();
        bookingLeg.setSequenceNumber(bookingLegModel.getSequenceNumber());
        bookingLeg.setConveyanceNumber(bookingLegModel.getConveyanceReferenceNumber());
        bookingLeg.setLloydsNumber(bookingLegModel.getLloydsNumber());
        bookingLeg.setMeans(bookingLegModel.getMeans());
        bookingLeg.setMode(bookingLegModel.getMode());
        bookingLeg.setStageType(bookingLegModel.getStageType());
        bookingLeg.setDeparture(mapBookingLocationDetail(bookingLegModel.getDeparture()));
        bookingLeg.setArrival(mapBookingLocationDetail(bookingLegModel.getArrival()));
        return bookingLeg;
    }

    public static BookingLocationDetail mapBookingLocationDetail(BookingLocationModel bookingLocationModel) {
        if (bookingLocationModel == null) {
            return null;
        }
        BookingLocationDetail bookingLocationDetail = new BookingLocationDetail();
        bookingLocationDetail.setUnlocode(bookingLocationModel.getUnlocCode());
        bookingLocationDetail.setCityName(bookingLocationModel.getCityName());
        bookingLocationDetail.setCountryName(bookingLocationModel.getCountryName());
        bookingLocationDetail.setEstimatedTime(parseToZonedDateTime(bookingLocationModel.getEstimatedTime(), BOOKING_DATE_PATTERN));
        return bookingLocationDetail;
    }

    private static ZonedDateTime parseToZonedDateTime(String dateString, String datePattern) {
        return ZonedDateTime.parse(dateString, DateTimeFormatter.ofPattern(datePattern).withZone(ZoneId.of("UTC")));
    }
}
