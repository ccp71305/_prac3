package com.inttra.mercury.csbooking.service;


import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.csbooking.dao.BookingDetailDao;
import com.inttra.mercury.csbooking.elasticsearch.Indexer;
import com.inttra.mercury.csbooking.lambda.HandlerSupport;
import com.inttra.mercury.module.JestModule;
import io.searchbox.client.JestClient;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.xml.sax.InputSource;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import java.io.StringReader;

import static com.inttra.mercury.csbooking.lambda.IndexerHandler.*;

public class CargoScreening {

    private final BookingDetailDao bookingDetailDao;
    private final Indexer indexer;
    private final RequestTransaformer requestTransformer;


    private int maxRetries = 5;
    private final static String CARGO_SCREEN_API_USER_ID = "INTTRA_ADMIN";
    private final static String CARGO_SCREEN_API_PASSWORD = "password";
    private final static String CARGO_SCREEN_API_URL = "https://e2opndev.amberroad.com/gtm/SyncIntegrationMessageLoader";

    public CargoScreening() {
        this(HandlerSupport.bookingDetailDao()
                , new Indexer(newJestClient())
                , new RequestTransaformer()
        );
    }

    static final JestClient newJestClient() {
        String endpointUrl = HandlerSupport.getenv(ELASTICSEARCH_ENDPOINT_URL_PROPERTY, x -> x);
        String region = HandlerSupport.getenv(AWS_DEFAULT_REGION_PROPERTY, x -> x);
        int connTimeoutMillis = HandlerSupport.getenv(CONN_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 5000);
        int readTimeoutMillis = HandlerSupport.getenv(READ_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 10000);
        return JestModule.newAwsSigningClient(endpointUrl, region, "es", connTimeoutMillis, readTimeoutMillis, null);
    }


    public CargoScreening(BookingDetailDao bookingDetailDao, Indexer indexer,
                          RequestTransaformer requestTransformer) {
        this.bookingDetailDao = bookingDetailDao;
        this.indexer = indexer;
        this.requestTransformer = requestTransformer;
        this.maxRetries = HandlerSupport.getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5);
    }

    public void process(String id, String sequence) throws Exception {
        BookingDetail bookingDetail = bookingDetailDao.findBookingDetail(id, sequence);
        com.amberroad.cargoscreening.
        CARGOSCREENINGINBOUNDV1 cargoScreeningInbound;
        if (bookingDetail.getState() == BookingState.REQUEST || bookingDetail.getState() == BookingState.AMEND) {
            cargoScreeningInbound = requestTransformer.requestTransform(bookingDetail);
        } else {
            cargoScreeningInbound = requestTransformer.requestTransform(bookingDetail);
        }
        String response = callService(cargoScreeningInbound);
        boolean status = evaluateCargoScreenStatus(response);
        System.out.println("Status -> " + status);
        indexer.updateCargoScreenStatus(bookingDetail.getInttraReferenceNumber(), status);
    }

    private boolean evaluateCargoScreenStatus(String response) {
        InputSource inputXML = new InputSource( new StringReader( response) );
        XPath xPath = XPathFactory.newInstance().newXPath();

        try {
            String status =  xPath.evaluate("/CARGO_SCREENING_OUTBOUND_V1/TRANSACTION_HEADER/EX_STATUS", inputXML);
            return "PASS".equals(status);
        } catch (XPathExpressionException e) {
            e.printStackTrace();
        }

        return false;
    }

    private String callService(CARGOSCREENINGINBOUNDV1 cargoScreeningInbound) {
        HttpAuthenticationFeature feature = HttpAuthenticationFeature.basic(CARGO_SCREEN_API_USER_ID, CARGO_SCREEN_API_PASSWORD);
        Client client = ClientBuilder.newClient();
        client.register(feature);
        WebTarget webTarget
                = client.target(CARGO_SCREEN_API_URL);
        Invocation.Builder invocationBuilder
                = webTarget.request(MediaType.APPLICATION_XML);
        Response response
                = invocationBuilder
                .post(Entity.entity(cargoScreeningInbound, MediaType.APPLICATION_XML));

        if (response.getStatus() == 200) {
            return response.readEntity(String.class);
        } else {
            System.out.println(response);
        }
        return null;
    }

    public static void main(String[] args){
        CargoScreening cargoScreening = new CargoScreening();
        try {
            System.out.println("+++++++++++++++++++++++++++++++++++start of request +++++++++++++++++++++++++++++++++++");
            cargoScreening.process("1ebb875b9a2546a3b1518085b452e965", "m_1571854975348_REQUEST");
            System.out.println("+++++++++++++++++++++++++++++++++++start of amend +++++++++++++++++++++++++++++++++++");
            cargoScreening.process("807461c1e5b04e2f93024c453c92b38a", "m_1551978008274_AMEND");
            System.out.println("+++++++++++++++++++++++++++++++++++start of confirm +++++++++++++++++++++++++++++++++++");
            cargoScreening.process("807461c1e5b04e2f93024c453c92b38a", "m_1551978021081_CONFIRM");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
