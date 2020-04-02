package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.Marshaller;
import javax.xml.namespace.QName;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RequestTransaformer {
    public static final String COMPANY_CODE = "INTTRA";
    public static final String USER_ID = "INTTRA_ADMIN";

    public CARGOSCREENINGINBOUNDV1 requestTransform(BookingDetail bookingDetail) throws Exception {
        CARGOSCREENINGINBOUNDV1 cargoScreeningInbound = buildRequest(bookingDetail);
        //String response = callService(cargoScreeningInbound);
        return cargoScreeningInbound;
    }

    private static CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL buildIntegrationMessageControl(String txId) {
        CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL integrationMessageControl = new CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL();
        integrationMessageControl.setACTION("FULL_UPDATE");
        integrationMessageControl.setCOMPANYCODE(COMPANY_CODE);
        integrationMessageControl.setORGCODE(COMPANY_CODE);
        integrationMessageControl.setMESSAGETYPE("INBOUND_ENTITY_INTEGRATION");
        integrationMessageControl.setUSERID(USER_ID);
        integrationMessageControl.setRECEIVER(new JAXBElement<>(new QName("RECEIVER"),
                String.class, "TA"));
        CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL.BUSKEY busKey = new CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL.BUSKEY();
        busKey.setORGCODE(COMPANY_CODE);
        busKey.setTXID(txId);
        busKey.setTXTYPE("EXPORT_SHIPMENT");
        integrationMessageControl.setBUSKEY(busKey);
        return integrationMessageControl;
    }


    private static List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION> buildTransactionHeaderLocations(Contract request) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION>
                transactionHeaderLocations = new ArrayList<>();

        for (Location location : request.getTransactionLocations()) {
            TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION transactionHeaderLocation = new TRANSACTIONHEADERTYPE.TRANSACTIONHEADERLOCATION();
            transactionHeaderLocation.setLOCATIONNAME(location.getFormattedLocation());
            transactionHeaderLocations.add(transactionHeaderLocation);
        }
        return transactionHeaderLocations;
    }


    private static String getPlaceOfReceiptCountryCode(Contract request) {
        for (Location location : request.getTransactionLocations()) {
            if (LocationType.PlaceOfReceipt == location.getLocationType()) {
                return location.getCountry().getCountryCodeValue();
            }
        }
        return null;
    }

    private static String getSailDate(Contract request) {
        return request.getTransactionLocations()
                .stream()
                .filter(location -> LocationType.PlaceOfReceipt == location.getLocationType())
                .map(x -> x.getLocationDates())
                .flatMap(x -> x.stream())
                .filter(y -> y.getType()== LocationDateType.EstimatedDepartureDate)
                .map(z -> z.getDateValue()).findFirst().orElse(LocalDate.now().format(DateTimeFormatter.ISO_DATE));
    }


    private static String getPlaceOfDeliveryCountryCode(Contract request) {
        for (Location location : request.getTransactionLocations()) {
            if (LocationType.PlaceOfDelivery == location.getLocationType()) {
                return location.getCountry().getCountryCodeValue();
            }

        }
        return null;
    }

    private static TRANSACTIONHEADERTYPE buildTransactionHeaderType(Contract request) {
        TRANSACTIONHEADERTYPE transactionHeaderType = new TRANSACTIONHEADERTYPE();
        transactionHeaderType.getTRANSACTIONHEADERLOCATION().addAll(buildTransactionHeaderLocations(request));

        transactionHeaderType.setCTRYOFEXPORT(new JAXBElement<>(new QName("CTRY_OF_EXPORT"), String.class, getPlaceOfReceiptCountryCode(request)));
        transactionHeaderType.setCTRYOFIMPORT(new JAXBElement<>(new QName("CTRY_OF_IMPORT"), String.class, getPlaceOfDeliveryCountryCode(request)));

        transactionHeaderType.setISACTIVE(new JAXBElement<>(new QName("IS_ACTIVE"), String.class, "Y"));
        transactionHeaderType.setORGCODE(COMPANY_CODE);
        transactionHeaderType.setSHIPDATE(new JAXBElement(new QName("SHIP_DATE"), String.class, getSailDate(request)));
        transactionHeaderType.setTXID(request.getInttraReference());
        transactionHeaderType.setTXSTATE(new JAXBElement<>(new QName("TX_STATE"), String.class, "OPEN"));
        transactionHeaderType.setTXTYPE("EXPORT_SHIPMENT");
        return transactionHeaderType;
    }


    private static CARGOSCREENINGINBOUNDV1 buildRequest(BookingDetail bookingDetail ) throws Exception {
        Contract contract = (Contract)bookingDetail.getPayload();
        CARGOSCREENINGINBOUNDV1 cargoScreeningInbound = new CARGOSCREENINGINBOUNDV1();
        cargoScreeningInbound.setINTEGRATIONMESSAGECONTROL(buildIntegrationMessageControl(contract.getInttraReference()));
        TRANSACTIONHEADERTYPE aa = buildTransactionHeaderType(contract);
        cargoScreeningInbound.getTRANSACTIONHEADER().add(aa);


        JAXBContext context = JAXBContext.newInstance(CARGOSCREENINGINBOUNDV1.class);
        Marshaller mar = context.createMarshaller();
        mar.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        StringWriter payloadWriter = new StringWriter();
        mar.marshal(cargoScreeningInbound, payloadWriter);
        System.out.println(payloadWriter.toString());
        return cargoScreeningInbound;
    }


}

