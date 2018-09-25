package com.inttra.mercury.shipment.mapper;

import com.inttra.mercury.shipment.client.rto.CarrierData;
import com.inttra.mercury.shipment.model.BookingCargoModel;
import com.inttra.mercury.shipment.model.BookingContainerModel;
import com.inttra.mercury.shipment.model.BookingLegModel;
import com.inttra.mercury.shipment.model.BookingLocationModel;
import com.inttra.mercury.shipment.model.DynamoDBShipmentBooking;
import com.inttra.mercury.shipment.model.DynamoDBShipmentSi;
import com.inttra.mercury.shipment.model.SiCargoModel;
import com.inttra.mercury.shipment.model.SiContainerModel;
import com.inttra.mercury.shipment.model.SiLegModel;
import com.inttra.mercury.shipment.model.SiLocationModel;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.rto.BookingContainer;
import com.inttra.mercury.shipment.rto.BookingLeg;
import com.inttra.mercury.shipment.rto.BookingLocationDetail;
import com.inttra.mercury.shipment.rto.Cargo;
import com.inttra.mercury.shipment.rto.Shipment;
import com.inttra.mercury.shipment.rto.Si;
import com.inttra.mercury.shipment.rto.SiContainer;
import com.inttra.mercury.shipment.rto.SiLeg;
import com.inttra.mercury.shipment.rto.SiLocationDetail;
import static com.inttra.mercury.shipment.source.DataSourceType.MIXED;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

/**
 *
 *
 */
public class RestMapper {

    private static final String BOOKING_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String SI_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_DEFAULT_ZONE = "UTC";

    public static Shipment mapBaseShipmentAttributes(CarrierData carrierData, String billOfLadingNumber, String source) {
        Shipment shipment = new Shipment();
        shipment.setBillOfLadingNumber(billOfLadingNumber);
        if (source == null) {
            shipment.setSource(MIXED.getType());
        } else {
            shipment.setSource(source);
        }
        shipment.setScac(carrierData.getScac());
        shipment.setCarrierName(carrierData.getCarrierName());
        return shipment;
    }

    public static List<Booking> mapBookingData(List<DynamoDBShipmentBooking> dynamoDBShipmentBookingData) {
        if (dynamoDBShipmentBookingData != null) {
            return dynamoDBShipmentBookingData.stream()
                    .map((DynamoDBShipmentBooking dynamoDBShipmentBooking) -> {
                        return mapBookingData(dynamoDBShipmentBooking);
                    }).filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public static List<Si> mapSiData(List<DynamoDBShipmentSi> dynamoDBShipmentSiData) {
        if (dynamoDBShipmentSiData != null) {
            return dynamoDBShipmentSiData.stream()
                    .map((DynamoDBShipmentSi dynamoDBShipmentSi) -> {
                        return mapSiData(dynamoDBShipmentSi);
                    }).filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public static Booking mapBookingData(DynamoDBShipmentBooking dynamoDBShipmentBooking) {
        if (dynamoDBShipmentBooking == null) {
            return null;
        }
        Booking booking = new Booking();
        booking.setCurrentStatus(dynamoDBShipmentBooking.getCurrentStatus());
        booking.setCreationDate(parseToZonedDateTime(dynamoDBShipmentBooking.getCreationDate(), BOOKING_DATE_PATTERN));
        booking.setOcbnNumber(dynamoDBShipmentBooking.getOcbnNumber());
        booking.setVersionDate(parseToZonedDateTime(dynamoDBShipmentBooking.getVersionDate(), BOOKING_DATE_PATTERN));
        booking.setMoveType(dynamoDBShipmentBooking.getMoveType());
        booking.setPlaceOfReceipt(mapBookingLocationDetail(dynamoDBShipmentBooking.getPlaceOfReceipt()));
        booking.setPlaceOfDelivery(mapBookingLocationDetail(dynamoDBShipmentBooking.getPlaceOfDelivery()));
        booking.setLegs(mapBookingLegs(dynamoDBShipmentBooking.getLegs()));
        booking.setContainers(mapBookingContainers(dynamoDBShipmentBooking.getContainers()));
        booking.setCargo(mapBookingCargo(dynamoDBShipmentBooking.getCargos()));
        return booking;
    }

    public static Si mapSiData(DynamoDBShipmentSi dynamoDBShipmentSi) {
        if (dynamoDBShipmentSi == null) {
            return null;
        }
        Si si = new Si();
        si.setCurrentStatus(dynamoDBShipmentSi.getCurrentStatus());
        si.setOcbnNumber(dynamoDBShipmentSi.getOcbnNumber());
        si.setVersionDate(parseToZonedDateTime(dynamoDBShipmentSi.getVersionDate(), SI_DATE_PATTERN));
        si.setMoveType(dynamoDBShipmentSi.getMoveType());
        si.setPlaceOfReceipt(mapSiLocationDetail(dynamoDBShipmentSi.getPlaceOfReceipt()));
        si.setPlaceOfDelivery(mapSiLocationDetail(dynamoDBShipmentSi.getPlaceOfDelivery()));
        si.setLegs(mapSiLegs(dynamoDBShipmentSi.getLegs()));
        si.setContainers(mapSiContainers(dynamoDBShipmentSi.getContainers()));
        return si;
    }

    public static List<BookingLeg> mapBookingLegs(List<BookingLegModel> legs) {
        if (legs == null) {
            return Collections.emptyList();
        }
        List<BookingLeg> bookingLegs =  legs.stream().map((BookingLegModel bookingLegModel) -> {
            return mapLeg(bookingLegModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
        Collections.sort(bookingLegs, Comparator.comparingInt(BookingLeg::getSequenceNumber));
        return bookingLegs;
    }

    public static List<SiLeg> mapSiLegs(List<SiLegModel> legs) {
        if (legs == null) {
            return Collections.emptyList();
        }
        return legs.stream().map((SiLegModel siLegModel) -> {
            return mapLeg(siLegModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static BookingLeg mapLeg(BookingLegModel bookingLegModel) {
        if (bookingLegModel == null) {
            return null;
        }
        BookingLeg bookingLeg = new BookingLeg();
        bookingLeg.setSequenceNumber(mapStringToInteger(bookingLegModel.getSequenceNumber()));
        bookingLeg.setConveyanceNumber(bookingLegModel.getConveyanceReferenceNumber());
        bookingLeg.setImoNumber(bookingLegModel.getLloydsNumber());
        bookingLeg.setMeans(bookingLegModel.getMeans());
        bookingLeg.setMode(bookingLegModel.getMode());
        bookingLeg.setTransportName(bookingLegModel.getTransportName());
        bookingLeg.setStageType(bookingLegModel.getStageType());
        bookingLeg.setDeparture(mapBookingLocationDetail(bookingLegModel.getDeparture()));
        bookingLeg.setArrival(mapBookingLocationDetail(bookingLegModel.getArrival()));
        return bookingLeg;
    }

    public static SiLeg mapLeg(SiLegModel siLegModel) {
        if (siLegModel == null) {
            return null;
        }
        SiLeg siLeg = new SiLeg();
        siLeg.setConveyanceNumber(siLegModel.getConveyanceReferenceNumber());
        siLeg.setImoNumber(siLegModel.getLloydsNumber());
        siLeg.setTransportName(siLegModel.getTransportName());
        siLeg.setDeparture(mapSiLocationDetail(siLegModel.getDeparture()));
        siLeg.setArrival(mapSiLocationDetail(siLegModel.getArrival()));
        return siLeg;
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

    public static SiLocationDetail mapSiLocationDetail(SiLocationModel siLocationModel) {
        if (siLocationModel == null) {
            return null;
        }
        SiLocationDetail siLocationDetail = new SiLocationDetail();
        siLocationDetail.setUnlocode(siLocationModel.getUnlocCode());
        siLocationDetail.setCityName(siLocationModel.getCityName());
        siLocationDetail.setCountryName(siLocationModel.getCountryName());
        return siLocationDetail;
    }

    public static List<BookingContainer> mapBookingContainers(List<BookingContainerModel> containers) {
        if (containers == null) {
            return Collections.emptyList();
        }
        return containers.stream().map((BookingContainerModel bookingContainerModel) -> {
            return mapContainer(bookingContainerModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static List<SiContainer> mapSiContainers(List<SiContainerModel> containers) {
        if (containers == null) {
            return Collections.emptyList();
        }
        return containers.stream().map((SiContainerModel siContainerModel) -> {
            return mapContainer(siContainerModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static BookingContainer mapContainer(BookingContainerModel bookingContainerModel) {
        if (bookingContainerModel == null) {
            return null;
        }
        BookingContainer bookingContainer = new BookingContainer();
        bookingContainer.setContainerNumber(bookingContainerModel.getContainerNumber());
        bookingContainer.setContainerProfileCode(bookingContainerModel.getContainerProfileCode());
        return bookingContainer;
    }

    public static SiContainer mapContainer(SiContainerModel siContainerModel) {
        if (siContainerModel == null) {
            return null;
        }
        SiContainer siContainer = new SiContainer();
        siContainer.setContainerNumber(siContainerModel.getContainerNumber());
        siContainer.setContainerProfileCode(siContainerModel.getContainerProfileCode());
        siContainer.setCargo(mapSiCargo(siContainerModel.getCargo()));
        return siContainer;
    }

    public static List<Cargo> mapBookingCargo(List<BookingCargoModel> cargo) {
        if (cargo == null) {
            return Collections.emptyList();
        }
        return cargo.stream().map((BookingCargoModel bookingCargoModel) -> {
            return mapCargo(bookingCargoModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static List<Cargo> mapSiCargo(List<SiCargoModel> cargo) {
        if (cargo == null) {
            return Collections.emptyList();
        }
        return cargo.stream().map((SiCargoModel siCargoModel) -> {
            return mapCargo(siCargoModel);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static Cargo mapCargo(BookingCargoModel bookingCargoModel) {
        if (bookingCargoModel == null) {
            return null;
        }
        Cargo cargo = new Cargo();
        cargo.setDescription(bookingCargoModel.getDescription());
        cargo.setPackageCount(mapStringToInteger(bookingCargoModel.getPackageCount()));
        cargo.setPackageType(bookingCargoModel.getPackageType());
        return cargo;
    }

    public static Cargo mapCargo(SiCargoModel siCargoModel) {
        if (siCargoModel == null) {
            return null;
        }
        Cargo cargo = new Cargo();
        cargo.setDescription(siCargoModel.getDescription());
        cargo.setPackageCount(mapStringToInteger(siCargoModel.getPackageCount()));
        cargo.setPackageType(siCargoModel.getPackageType());
        return cargo;
    }

    private static Integer mapStringToInteger(String stringToMap) throws NumberFormatException {
        if (!StringUtils.isBlank(stringToMap)) {
            return Integer.parseInt(stringToMap);
        }
        return null;
    }

    private static ZonedDateTime parseToZonedDateTime(String dateString, String datePattern) {
        if (dateString == null || datePattern == null) {
            return null;
        }
        return ZonedDateTime.parse(dateString, DateTimeFormatter.ofPattern(datePattern).withZone(ZoneId.of(DATE_DEFAULT_ZONE)));
    }
}
