package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import lombok.extern.slf4j.Slf4j;

import javax.xml.bind.JAXBElement;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.csbooking.service.APIConstants.*;

@Slf4j
public class BookingMapper extends BaseMapper {

    private String getLocationCountryCode(BookingDetail bookingDetail, LocationType locationType) {
        return bookingDetail.getPayload().getTransactionLocations()
                .stream()
                .filter(location -> locationType == location.getLocationType())
                .map(location -> location.getCountry().getCountryCodeValue())
                .findFirst()
                .orElse(null);
    }

    private XMLGregorianCalendar getSailDate(BookingDetail bookingDetail) {
        try {
            LocalDateTime localDateTime = bookingDetail.getPayload().getTransactionLocations()
                    .stream()
                    .filter(location -> LocationType.PlaceOfReceipt == location.getLocationType())
                    .map(Location::getLocationDates)
                    .flatMap(Collection::stream)
                    .filter(location -> location.getType() == LocationDateType.EstimatedDepartureDate)
                    .map(Date::getLocalDateTime)
                    .findFirst()
                    .orElse(LocalDateTime.now());
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(localDateTime.toString());
        } catch (DatatypeConfigurationException e) {
            log.error("Error in getSailDate", e);
        }
        return null;
    }

    private TRANSACTIONHEADERTYPE buildTransactionHeaderType(BookingDetail bookingDetail) {
        TRANSACTIONHEADERTYPE transactionHeaderType = new TRANSACTIONHEADERTYPE();
        transactionHeaderType.setCTRYOFEXPORT(new JAXBElement<>(new QName(APIConstants.COUNTRY_OF_EXPORT),
                String.class, getLocationCountryCode(bookingDetail, LocationType.PlaceOfReceipt)));
        transactionHeaderType.setCTRYOFIMPORT(new JAXBElement<>(new QName(APIConstants.COUNTRY_OF_IMPORT),
                String.class, getLocationCountryCode(bookingDetail, LocationType.PlaceOfDelivery)));
        transactionHeaderType.setISACTIVE(new JAXBElement<>(new QName(APIConstants.IS_ACTIVE),
                String.class, ACTIVE_Y));
        transactionHeaderType.setORGCODE(COMPANY_CODE);
        transactionHeaderType.setSHIPDATE(new JAXBElement(new QName(APIConstants.SHIP_DATE),
                String.class, getSailDate(bookingDetail)));
        transactionHeaderType.setTXID(bookingDetail.getInttraReferenceNumber());
        transactionHeaderType.setTXSTATE(new JAXBElement<>(new QName(APIConstants.TX_STATE),
                String.class, APIConstants.STATE_OPEN));
        transactionHeaderType.setTXTYPE(APIConstants.EXPORT_SHIPMENT);
        return transactionHeaderType;
    }

    private List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION> buildTransactionHeaderLocations(BookingDetail bookingDetail) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION>
                transactionHeaderLocations = new ArrayList<>();

        for (Location location : bookingDetail.getPayload().getTransactionLocations()) {
            TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION transactionHeaderLocation = new TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION();
            transactionHeaderLocation.setLOCATIONNAME(location.getCity());
            transactionHeaderLocations.add(transactionHeaderLocation);
        }
        return transactionHeaderLocations;
    }

    private List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER> buildTransactionHeaderPartners(BookingDetail bookingDetail) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER> transactionHeaderPartners = new ArrayList<>();
        int index = 0;
        for (TransactionParty party : bookingDetail.getEnrichedAttributes().getTransactionPartyList()) {
            TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER transactionHeaderPartner = new TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER();
            transactionHeaderPartner.setISACTIVE(new JAXBElement<>(new QName(APIConstants.IS_ACTIVE),
                    String.class, ACTIVE_Y));
            transactionHeaderPartner.setPTNRTYPE(party.getPartyRole());
            transactionHeaderPartner.setPTNRORGCODE(COMPANY_CODE);
            transactionHeaderPartner.setPTNRID(bookingDetail.getInttraReferenceNumber() + PARTY_ID_STRING + (++index));
            transactionHeaderPartner.setFREETEXT(new JAXBElement<>(new QName(APIConstants.FREE_TEXT),
                    String.class, buildPartyDetails(party)));
            transactionHeaderPartners.add(transactionHeaderPartner);
        }
        return transactionHeaderPartners;
    }

    private String buildPartyDetails(TransactionParty party) {
        String address = "";
        if (party.getAddress() == null) {
            return address;
        }

        if (party.getAddress().getStreet01() != null) {
            address = address + party.getAddress().getStreet01();
            if (party.getAddress().getStreet02() != null) {
                address = address + " , " + party.getAddress().getStreet01();
            }
        } else if (party.getAddress().getUnstructuredAddress01() != null) {
            address = address + party.getAddress().getUnstructuredAddress01();
            if (party.getAddress().getUnstructuredAddress02() != null) {
                address = address + " , " + party.getAddress().getUnstructuredAddress02();
            }
            if (party.getAddress().getUnstructuredAddress03() != null) {
                address = address + " , " + party.getAddress().getUnstructuredAddress03();
            }
            if (party.getAddress().getUnstructuredAddress04() != null) {
                address = address + " , " + party.getAddress().getUnstructuredAddress04();
            }
        }

        if (party.getAddress().getCity() != null) {
            address = address + "," + party.getAddress().getCity();
        }

        if (party.getAddress().getCountry() != null) {
            address = address + "," + party.getAddress().getCountry().getCountryName();
        }

        if (party.getAddress().getPostalCode() != null) {
            address = address + "," + party.getAddress().getPostalCode();
        }

        if (party.getAddress().getState() != null) {
            address = address + "," + party.getAddress().getState();
        }

        String contacts = Optional.ofNullable(party.getContacts())
                .orElseGet(Collections::emptyList)
                .stream()
                .map(Contact::getName)
                .collect(Collectors.joining(","));

        address = address + "," + contacts;
        return address;
    }

    private List<TRANSACTIONHEADERTYPE.TRANSACTIONLINE> buildTransactionLine(BookingDetail bookingDetail) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONLINE> transactionlines = new ArrayList<>();

        Contract request = bookingDetail.getPayload();
        List<PackageDetails> packageDetails = null;
        String countryOfOrigin = null;
        if (request.getBookingStateValue() == BookingState.REQUEST | request.getBookingStateValue() == BookingState.AMEND) {
            packageDetails = ((BookingRequestContract) request).getPackageDetails();
            countryOfOrigin = getLocationCountryCode(bookingDetail, LocationType.PlaceOfReceipt);
        } else if (request.getBookingStateValue() == BookingState.CONFIRM) {
            packageDetails = ((ConfirmPendingMessage) request).getPackageDetails();
            countryOfOrigin = null;//TODO
        }

        if (packageDetails != null) {
            for (PackageDetails pd : packageDetails) {
                TRANSACTIONHEADERTYPE.TRANSACTIONLINE transactionLine = new TRANSACTIONHEADERTYPE.TRANSACTIONLINE();
                transactionLine.setCTRYOFORIGIN(new JAXBElement<>(new QName(APIConstants.CTRY_OF_ORIGIN),
                        String.class, countryOfOrigin));
                transactionLine.setPRODDESCRIPTION(pd.getGoodsDescription());
                transactionLine.setLINEID(pd.getLineNumber().toString());
                transactionLine.setPRODID(pd.getLineNumber().toString());
                transactionLine.setLINETYPE(LINE_TYPE_MAIN);
                transactionLine.setPRODORGCODE(COMPANY_CODE);
                transactionLine.setISACTIVE(new JAXBElement<>(new QName(APIConstants.IS_ACTIVE),
                        String.class, ACTIVE_Y));
                transactionlines.add(transactionLine);
            }
        }
        return transactionlines;
    }

    public CARGOSCREENINGINBOUNDV1 buildRequest(BookingDetail bookingDetail) {
        CARGOSCREENINGINBOUNDV1 cargoScreeningInbound = new CARGOSCREENINGINBOUNDV1();
        cargoScreeningInbound.setINTEGRATIONMESSAGECONTROL(buildIntegrationMessageControl(bookingDetail.getInttraReferenceNumber()));
        cargoScreeningInbound.getTRANSACTIONHEADER().add(buildTransactionHeader(bookingDetail));

        print(cargoScreeningInbound);
        return cargoScreeningInbound;
    }

    private TRANSACTIONHEADERTYPE buildTransactionHeader(BookingDetail bookingDetail) {
        TRANSACTIONHEADERTYPE transactionHeaderType = buildTransactionHeaderType(bookingDetail);
        transactionHeaderType.getTRANSACTIONHEADERLOCATION().addAll(buildTransactionHeaderLocations(bookingDetail));
        transactionHeaderType.getTRANSACTIONHEADERPARTNER().addAll(buildTransactionHeaderPartners(bookingDetail));
        transactionHeaderType.getTRANSACTIONLINE().addAll(buildTransactionLine(bookingDetail));
        return transactionHeaderType;
    }
}

