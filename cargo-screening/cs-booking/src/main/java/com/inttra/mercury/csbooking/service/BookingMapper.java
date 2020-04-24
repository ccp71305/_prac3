package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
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
import java.time.Clock;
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

    private final Clock clock;

    public BookingMapper(Clock clock) {
        this.clock = clock;
    }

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
                    .orElse(LocalDateTime.now(clock));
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
            transactionHeaderLocations.add(buildLocation(location));
        }

        List<Leg> legs = getLegs(bookingDetail);

        for (Leg leg : legs) {
            if (leg.getStartLocation() != null)
                transactionHeaderLocations.add(buildLocation(leg.getStartLocation()));
            if (leg.getEndLocation() != null)
                transactionHeaderLocations.add(buildLocation(leg.getEndLocation()));
        }
        return transactionHeaderLocations;
    }

    private TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION buildLocation(Location location) {
        TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION transactionHeaderLocation = new TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION();
        transactionHeaderLocation.setLOCATIONNAME(location.getCity());
        return transactionHeaderLocation;
    }

    private List<Equipment> getEquipments(BookingDetail bookingDetail) {
        if (bookingDetail.getState() == BookingState.REQUEST || bookingDetail.getState() == BookingState.AMEND) {
            return ((BookingRequestContract) bookingDetail.getPayload()).getEquipments();
        } else if (bookingDetail.getState() == BookingState.CONFIRM || bookingDetail.getState() == BookingState.PENDING) {
            return ((ConfirmPendingMessage) bookingDetail.getPayload()).getEquipments();
        }
        throw new RuntimeException("Deactivating state.");
    }

    private List<PackageDetails> getPackageDetails(BookingDetail bookingDetail) {
        if (bookingDetail.getState() == BookingState.REQUEST || bookingDetail.getState() == BookingState.AMEND) {
            return ((BookingRequestContract) bookingDetail.getPayload()).getPackageDetails();
        } else if (bookingDetail.getState() == BookingState.CONFIRM || bookingDetail.getState() == BookingState.PENDING) {
            return ((ConfirmPendingMessage) bookingDetail.getPayload()).getPackageDetails();
        }
        throw new RuntimeException("Deactivating state.");
    }

    private List<Leg> getLegs(BookingDetail bookingDetail) {
        if (bookingDetail.getState() == BookingState.REQUEST || bookingDetail.getState() == BookingState.AMEND) {
            return ((BookingRequestContract) bookingDetail.getPayload()).getTransportLegs();
        } else if (bookingDetail.getState() == BookingState.CONFIRM || bookingDetail.getState() == BookingState.PENDING) {
            return ((ConfirmPendingMessage) bookingDetail.getPayload()).getTransportLegs();
        }
        throw new RuntimeException("Deactivating state.");
    }

    private List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER> buildTransactionHeaderPartners(BookingDetail bookingDetail) {
        List<Equipment> equipments = getEquipments(bookingDetail);
        List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER> transactionHeaderPartners = new ArrayList<>();
        int index = 0;

        for (Equipment equipment : equipments) {
            List<HaulagePoint> points = equipment.getHaulage().getPoints();
            for (HaulagePoint point : points) {
                if (point.getHaulageParty() != null)
                    transactionHeaderPartners.add(buildTransactionParty(point.getHaulageParty(), bookingDetail.getInttraReferenceNumber(), ++index));
            }
        }

        for (TransactionParty party : (bookingDetail.getPayload()).getTransactionParties()) {
            if (!("Booker".equals(party.getPartyRole()) || "Carrier".equals(party.getPartyRole())))
                transactionHeaderPartners.add(buildTransactionParty(party, bookingDetail.getInttraReferenceNumber(), ++index));
        }
        return transactionHeaderPartners;
    }

    private TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER buildTransactionParty(TransactionParty party, String inttraRef, int index) {
        TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER transactionHeaderPartner = new TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER();
        transactionHeaderPartner.setISACTIVE(new JAXBElement<>(new QName(APIConstants.IS_ACTIVE),
                String.class, ACTIVE_Y));
        transactionHeaderPartner.setPTNRTYPE(party.getPartyRole());
        transactionHeaderPartner.setPTNRORGCODE(COMPANY_CODE);
        String partyId = party.getPartyId() != null ? party.getPartyId() : (inttraRef + PARTY_ID_STRING + (++index));
        transactionHeaderPartner.setPTNRID(partyId);
        transactionHeaderPartner.setFREETEXT(new JAXBElement<>(new QName(APIConstants.FREE_TEXT),
                String.class, buildPartyFreeText(party)));
        return transactionHeaderPartner;
    }

    private String buildPartyFreeText(TransactionParty party) {
        String freeText = "";

        if (party.getPartyName() != null) {
            freeText = freeText + party.getPartyName();
        }

        if (party.getAddress() != null) {
            if (party.getAddress().getUnstructuredAddress01() != null)
                freeText = freeText + party.getAddress().getUnstructuredAddress01();
            if (party.getAddress().getUnstructuredAddress02() != null)
                freeText = freeText + " , " + party.getAddress().getUnstructuredAddress02();
            if (party.getAddress().getUnstructuredAddress03() != null)
                freeText = freeText + " , " + party.getAddress().getUnstructuredAddress03();
            if (party.getAddress().getUnstructuredAddress04() != null)
                freeText = freeText + " , " + party.getAddress().getUnstructuredAddress04();
            if (party.getAddress().getStreet01() != null)
                freeText = freeText + party.getAddress().getStreet01();
            if (party.getAddress().getStreet02() != null)
                freeText = freeText + " , " + party.getAddress().getStreet01();
            if (party.getAddress().getCity() != null)
                freeText = freeText + "," + party.getAddress().getCity();
            if (party.getAddress().getCountry() != null)
                freeText = freeText + "," + party.getAddress().getCountry().getCountryName();
            if (party.getAddress().getPostalCode() != null)
                freeText = freeText + "," + party.getAddress().getPostalCode();
            if (party.getAddress().getState() != null)
                freeText = freeText + "," + party.getAddress().getState();
        }

        String contacts = Optional.ofNullable(party.getContacts())
                .orElseGet(Collections::emptyList)
                .stream()
                .map(Contact::getName)
                .collect(Collectors.joining(","));

        freeText = freeText + " " + contacts;
        return freeText;
    }

    private String getCountryOfOriginConfirm(BookingDetail bookingDetail) {
        ConfirmPendingMessage confirm = (ConfirmPendingMessage) bookingDetail.getPayload();
        if (confirm.getTransportLegs() != null && !confirm.getTransportLegs().isEmpty()) {
            Location location = confirm.getTransportLegs().get(0).getStartLocation();
            if (location != null) {
                if (location.getCountry() != null) {
                    return location.getCountry().getCountryCodeValue();
                }

            }
        }
        return null;
    }

    private List<TRANSACTIONHEADERTYPE.TRANSACTIONLINE> buildTransactionLine(BookingDetail bookingDetail) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONLINE> transactionlines = new ArrayList<>();

        Contract request = bookingDetail.getPayload();
        List<PackageDetails> packageDetails;
        String countryOfOrigin = null;
        packageDetails = getPackageDetails(bookingDetail);
        if (request.getBookingStateValue() == BookingState.REQUEST | request.getBookingStateValue() == BookingState.AMEND) {
            countryOfOrigin = getLocationCountryCode(bookingDetail, LocationType.PlaceOfReceipt);
        } else if (request.getBookingStateValue() == BookingState.CONFIRM) {
            countryOfOrigin = getCountryOfOriginConfirm(bookingDetail);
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
        log.info(JAXBUtil.getString(cargoScreeningInbound));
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