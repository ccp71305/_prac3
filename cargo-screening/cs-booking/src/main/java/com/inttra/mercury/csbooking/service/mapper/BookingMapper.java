package com.inttra.mercury.csbooking.service.mapper;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.csbooking.service.APIConstants;
import com.inttra.mercury.csbooking.service.RequiredFieldException;
import lombok.extern.slf4j.Slf4j;

import javax.xml.bind.JAXBElement;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static com.inttra.mercury.csbooking.service.APIConstants.ACTIVE_Y;
import static com.inttra.mercury.csbooking.service.APIConstants.COMPANY_CODE;
import static com.inttra.mercury.csbooking.service.mapper.Util.getCountryOfOrigin;

@Slf4j
public class BookingMapper extends BaseMapper {

    private final Clock clock;
    private final LocationMapper locationMapper;
    private final PartnerMapper partnerMapper;
    private final LineMapper lineMapper;

    public BookingMapper(LocationMapper locationMapper,
                         PartnerMapper partnerMapper,
                         LineMapper lineMapper,
                         Clock clock) {
        this.locationMapper = locationMapper;
        this.partnerMapper = partnerMapper;
        this.lineMapper = lineMapper;
        this.clock = clock;
    }

    public XMLGregorianCalendar getShipDate(BookingDetail bookingDetail) {
        try {
            LocalDateTime localDateTime;
            if (Util.isCustomerActiveStates(bookingDetail)) {
                localDateTime = bookingDetail.getPayload().getTransactionLocations()
                        .stream()
                        .filter(location -> LocationType.PlaceOfReceipt == location.getLocationType())
                        .map(Location::getLocationDates)
                        .filter(Objects::nonNull)
                        .flatMap(Collection::stream)
                        .filter(Objects::nonNull)
                        .filter(locationDate -> locationDate.getType() == LocationDateType.EstimatedDepartureDate)
                        .map(Date::getLocalDateTime)
                        .findFirst()
                        .orElse(LocalDateTime.now(clock));
            } else {
                List<TransportLeg> transportLegs = bookingDetail.getPayload().calcTrasnportLegs();
                localDateTime = transportLegs.stream()
                        .findFirst()
                        .map(TransportLeg::getStartLocation)
                        .map(Location::getLocationDates)
                        .stream()
                        .flatMap(List::stream)
                        .filter(location -> location.getType() == LocationDateType.EstimatedDepartureDate)
                        .map(Date::getLocalDateTime)
                        .findFirst()
                        .orElse(LocalDateTime.now(clock));
            }
            String localDateTimeStr = localDateTime.toString();
            if (localDateTime.getSecond() == 0 && localDateTime.getNano() == 0) {
                localDateTimeStr += ":00";
            }
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(localDateTimeStr);
        } catch (DatatypeConfigurationException e) {
            log.error("Error in getSailDate", e);
        }
        return null;
    }

    public CARGOSCREENINGINBOUNDV1 buildRequest(BookingDetail bookingDetail) {
        CARGOSCREENINGINBOUNDV1 cargoScreeningInbound = new CARGOSCREENINGINBOUNDV1();
        cargoScreeningInbound.setINTEGRATIONMESSAGECONTROL(buildIntegrationMessageControl(bookingDetail.getInttraReferenceNumber()));
        cargoScreeningInbound.getTRANSACTIONHEADER().add(buildTransactionHeader(bookingDetail));
        return cargoScreeningInbound;
    }

    private TRANSACTIONHEADERTYPE buildTransactionHeader(BookingDetail bookingDetail) {
        TRANSACTIONHEADERTYPE transactionHeaderType = buildTransactionHeaderType(bookingDetail);
        transactionHeaderType.getTRANSACTIONHEADERLOCATION().addAll(locationMapper.buildTransactionHeaderLocations(bookingDetail));
        transactionHeaderType.getTRANSACTIONHEADERPARTNER().addAll(partnerMapper.buildTransactionHeaderPartners(
                bookingDetail.getInttraReferenceNumber(),
                bookingDetail.getPayload().calcEquipment(),
                bookingDetail.getPayload().getTransactionParties()
        ));
        transactionHeaderType.getTRANSACTIONLINE().addAll(lineMapper
                .buildTransactionLine(bookingDetail.getPayload().calcPackageDetails(), getCountryOfOrigin(bookingDetail)));
        return transactionHeaderType;
    }

    private TRANSACTIONHEADERTYPE buildTransactionHeaderType(BookingDetail bookingDetail) {
        TRANSACTIONHEADERTYPE transactionHeaderType = new TRANSACTIONHEADERTYPE();
        transactionHeaderType.setCTRYOFEXPORT(new JAXBElement<>(new QName(APIConstants.COUNTRY_OF_EXPORT),
                String.class,
                Util.getCountryOfExport(bookingDetail).orElseThrow(() -> new RequiredFieldException("Required Field"))));
        transactionHeaderType.setCTRYOFIMPORT(new JAXBElement<>(new QName(APIConstants.COUNTRY_OF_IMPORT),
                String.class,
                Util.getCountryOfImport(bookingDetail).orElseThrow(() -> new RequiredFieldException("Required Field"))));
        transactionHeaderType.setISACTIVE(new JAXBElement<>(new QName(APIConstants.IS_ACTIVE),
                String.class, ACTIVE_Y));
        transactionHeaderType.setORGCODE(COMPANY_CODE);
        transactionHeaderType.setSHIPDATE(new JAXBElement(new QName(APIConstants.SHIP_DATE),
                String.class, getShipDate(bookingDetail)));
        transactionHeaderType.setSOURCETXSTATE(new JAXBElement<>(new QName(APIConstants.SOURCE_TX_STATE),
                String.class, bookingDetail.getState().toString()));
        transactionHeaderType.setTXID(bookingDetail.getInttraReferenceNumber());

        if (bookingDetail.getAudit() != null && bookingDetail.getAudit().getCreatedDateUtc() != null) {
            try {
                XMLGregorianCalendar xmlGregorianCalendar = Util.convertToXMLGregorianCalendar(bookingDetail.getAudit().getCreatedDateUtc().toLocalDateTime());
                transactionHeaderType.setTXDATE(new JAXBElement(new QName(APIConstants.TX_DATE),
                        String.class, xmlGregorianCalendar));
            } catch (DatatypeConfigurationException e) {
                log.error("Error in setting TX_DATE", e);
            }
        }

        transactionHeaderType.setTXSTATE(new JAXBElement<>(new QName(APIConstants.TX_STATE),
                String.class, APIConstants.STATE_OPEN));
        transactionHeaderType.setTXTYPE(APIConstants.EXPORT_SHIPMENT);
        transactionHeaderType.setBULKDESCRIPTION(new JAXBElement(new QName(APIConstants.BULK_DESCRIPTION),
                String.class, bookingDetail.getPayload().calcEquipment().stream().mapToInt(Equipment::getCount).sum()));
        return transactionHeaderType;
    }
}