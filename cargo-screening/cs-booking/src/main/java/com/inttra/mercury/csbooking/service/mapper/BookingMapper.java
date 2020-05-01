package com.inttra.mercury.csbooking.service.mapper;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.csbooking.service.APIConstants;
import com.inttra.mercury.csbooking.service.JAXBUtil;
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

    private XMLGregorianCalendar getShipDate(BookingDetail bookingDetail) {
        try {
            LocalDateTime localDateTime = bookingDetail.getPayload().getTransactionLocations()
                    .stream()
                    .filter(location -> LocationType.PlaceOfReceipt == location.getLocationType())
                    .map(Location::getLocationDates)
                    .flatMap(Collection::stream)
                    .filter(Objects::nonNull)
                    .filter(location -> location.getType() == LocationDateType.EstimatedDepartureDate)
                    .map(Date::getLocalDateTime)
                    .findFirst()
                    .orElse(LocalDateTime.now(clock));
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(localDateTime.toString());
        } catch (DatatypeConfigurationException e) {
            log.error("Error in getSailDate", e);
        }
        return null;
    }

    private List<Equipment> getEquipments(BookingDetail bookingDetail) {
        if (bookingDetail.getState() == BookingState.REQUEST || bookingDetail.getState() == BookingState.AMEND) {
            BookingRequestContract requestContract = (BookingRequestContract) bookingDetail.getPayload();
            return requestContract.getEquipments();
        } else if (bookingDetail.getState() == BookingState.CONFIRM || bookingDetail.getState() == BookingState.PENDING) {
            ConfirmPendingMessage confirmContract = (ConfirmPendingMessage) bookingDetail.getPayload();
            return confirmContract.getEquipments();
        }
        throw new RuntimeException("Error in getEquipments");
    }

    private List<PackageDetails> getPackageDetails(BookingDetail bookingDetail) {
        if (bookingDetail.getState() == BookingState.REQUEST || bookingDetail.getState() == BookingState.AMEND) {
            return ((BookingRequestContract) bookingDetail.getPayload()).getPackageDetails();
        } else if (bookingDetail.getState() == BookingState.CONFIRM || bookingDetail.getState() == BookingState.PENDING) {
            return ((ConfirmPendingMessage) bookingDetail.getPayload()).getPackageDetails();
        }
        throw new RuntimeException("Error in getPackageDetails");
    }

    public CARGOSCREENINGINBOUNDV1 buildRequest(BookingDetail bookingDetail) {
        CARGOSCREENINGINBOUNDV1 cargoScreeningInbound = new CARGOSCREENINGINBOUNDV1();
        cargoScreeningInbound.setINTEGRATIONMESSAGECONTROL(buildIntegrationMessageControl(bookingDetail.getInttraReferenceNumber()));
        cargoScreeningInbound.getTRANSACTIONHEADER().add(buildTransactionHeader(bookingDetail));
        log.info(JAXBUtil.getString(cargoScreeningInbound));
        return cargoScreeningInbound;
    }

    private TRANSACTIONHEADERTYPE buildTransactionHeader(BookingDetail bookingDetail) {
        TRANSACTIONHEADERTYPE transactionHeaderType = buildTransactionHeaderType(bookingDetail);
        transactionHeaderType.getTRANSACTIONHEADERLOCATION().addAll(locationMapper.buildTransactionHeaderLocations(bookingDetail));
        transactionHeaderType.getTRANSACTIONHEADERPARTNER().addAll(partnerMapper.buildTransactionHeaderPartners(
                bookingDetail.getInttraReferenceNumber(),
                getEquipments(bookingDetail),
                bookingDetail.getPayload().getTransactionParties()
        ));
        transactionHeaderType.getTRANSACTIONLINE().addAll(lineMapper.buildTransactionLine(getPackageDetails(bookingDetail), getCountryOfOrigin(bookingDetail)));
        return transactionHeaderType;
    }

    private TRANSACTIONHEADERTYPE buildTransactionHeaderType(BookingDetail bookingDetail) {
        TRANSACTIONHEADERTYPE transactionHeaderType = new TRANSACTIONHEADERTYPE();
        transactionHeaderType.setCTRYOFEXPORT(new JAXBElement<>(new QName(APIConstants.COUNTRY_OF_EXPORT),
                String.class,
                Util.getCountryOfExport(bookingDetail).orElseThrow(() -> new RequiredFieldException("Required Field"))));
        transactionHeaderType.setCTRYOFIMPORT(new JAXBElement<>(new QName(APIConstants.COUNTRY_OF_IMPORT),
                String.class,
                Util.getCountryOfImport(bookingDetail)));
        transactionHeaderType.setISACTIVE(new JAXBElement<>(new QName(APIConstants.IS_ACTIVE),
                String.class, ACTIVE_Y));
        transactionHeaderType.setORGCODE(COMPANY_CODE);
        transactionHeaderType.setSHIPDATE(new JAXBElement(new QName(APIConstants.SHIP_DATE),
                String.class, getShipDate(bookingDetail)));
        transactionHeaderType.setTXID(bookingDetail.getInttraReferenceNumber());
        transactionHeaderType.setTXSTATE(new JAXBElement<>(new QName(APIConstants.TX_STATE),
                String.class, APIConstants.STATE_OPEN));
        transactionHeaderType.setTXTYPE(APIConstants.EXPORT_SHIPMENT);
        return transactionHeaderType;
    }
}