package com.inttra.mercury.csbooking.service;


import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.csbooking.dao.BookingDetailDao;
import com.inttra.mercury.csbooking.elasticsearch.Indexer;
import com.inttra.mercury.csbooking.lambda.HandlerSupport;
import com.inttra.mercury.module.JestModule;
import io.searchbox.client.JestClient;
import org.xml.sax.InputSource;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;

import static com.inttra.mercury.csbooking.lambda.CargoScreenHandler.*;


public class CargoScreening {

    private final BookingDetailDao bookingDetailDao;
    private final Indexer indexer;
    private final AmberRoadService amberRoadService;
    private final BookingTransformer transformer;

    public CargoScreening() {
        this(HandlerSupport.bookingDetailDao(), new Indexer(newJestClient()),
                new AmberRoadService(), new BookingTransformer()
        );
    }

    private CargoScreening(BookingDetailDao bookingDetailDao, Indexer indexer, AmberRoadService amberRoadService,
                           BookingTransformer transformer) {
        this.bookingDetailDao = bookingDetailDao;
        this.indexer = indexer;
        this.amberRoadService = amberRoadService;
        this.transformer = transformer;
    }

    private static JestClient newJestClient() {
        String endpointUrl = HandlerSupport.getenv(ELASTICSEARCH_ENDPOINT_URL_PROPERTY, x -> x);
        String region = HandlerSupport.getenv(AWS_DEFAULT_REGION_PROPERTY, x -> x);
        int connTimeoutMillis = HandlerSupport.getenv(CONN_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 5000);
        int readTimeoutMillis = HandlerSupport.getenv(READ_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 10000);
        return JestModule.newAwsSigningClient(endpointUrl, region, "es", connTimeoutMillis, readTimeoutMillis, null);
    }

    public void process(String id, String sequence) throws Exception {
        BookingDetail bookingDetail = bookingDetailDao.findBookingDetail(id, sequence);
        if (bookingDetail.getState() == BookingState.REQUEST ||
                bookingDetail.getState() == BookingState.AMEND ||
                bookingDetail.getState() == BookingState.CONFIRM  ||
                bookingDetail.getState() == BookingState.REPLACE) {
            com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1 cargoScreeningInbound = transformer.buildRequest(bookingDetail);
            String response = amberRoadService.callService(cargoScreeningInbound);
            boolean status = evaluateCargoScreenStatus(response);
            System.out.println("Status -> " + status);
            indexer.updateCargoScreenStatus(bookingDetail.getInttraReferenceNumber(), status);
        } else if (bookingDetail.getState() == BookingState.DECLINE ||
                bookingDetail.getState() == BookingState.CANCEL) {
             //TODO : Close Records
        }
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
}
