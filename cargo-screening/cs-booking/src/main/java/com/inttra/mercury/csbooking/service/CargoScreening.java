package com.inttra.mercury.csbooking.service;


import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.ContractEnum;
import com.inttra.mercury.csbooking.dao.BookingDetailDao;
import com.inttra.mercury.csbooking.elasticsearch.Indexer;
import com.inttra.mercury.csbooking.lambda.HandlerSupport;
import com.inttra.mercury.module.JestModule;
import io.searchbox.client.JestClient;
import lombok.extern.slf4j.Slf4j;
import org.xml.sax.InputSource;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;
import java.time.Clock;

import static com.inttra.mercury.csbooking.lambda.CargoScreenHandler.*;
import static com.inttra.mercury.csbooking.service.APIConstants.*;


@Slf4j
public class CargoScreening {
    private final BookingDetailDao bookingDetailDao;
    private final Indexer indexer;
    private final AmberRoadService amberRoadService;
    private final BookingMapper transformer;

    public CargoScreening() {
        this(HandlerSupport.bookingDetailDao(), new Indexer(newJestClient()),
                new AmberRoadService(), new BookingMapper(Clock.systemUTC())
        );
    }

    private CargoScreening(BookingDetailDao bookingDetailDao, Indexer indexer, AmberRoadService amberRoadService,
                           BookingMapper transformer) {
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

    public void process(String id, String sequence) {
        BookingDetail bookingDetail = bookingDetailDao.findBookingDetail(id, sequence);
        if (bookingDetail.getPayloadType() != ContractEnum.SORequestAmend) {
            if (bookingDetail.getState() == BookingState.REQUEST ||
                    bookingDetail.getState() == BookingState.AMEND ||
                    bookingDetail.getState() == BookingState.CONFIRM) {

                com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1 cargoScreeningInbound = transformer.buildRequest(bookingDetail);
                String response = amberRoadService.callService(cargoScreeningInbound);
                boolean complianceRisk = evaluateComplianceRisk(response);
                log.info("Status -> " + complianceRisk);
                indexer.updateCargoScreenStatus(bookingDetail.getInttraReferenceNumber(), complianceRisk);
            } else if (bookingDetail.getState() == BookingState.DECLINE ||
                    bookingDetail.getState() == BookingState.CANCEL) {
                //TODO : Close Records
            }
        }
    }

    private boolean evaluateComplianceRisk(String response) {
        InputSource inputXML = new InputSource(new StringReader(response));
        XPath xPath = XPathFactory.newInstance().newXPath();
        try {
            String status = xPath.evaluate(STATUS_XPATH, inputXML);
            return STATUS_HOLD.equalsIgnoreCase(status);
        } catch (XPathExpressionException e) {
            log.error("Error Parsing response -" + response, e);
        }
        throw new RuntimeException("Error Parsing response" + response);
    }

    public static void main(String[] args) {
        CargoScreening cargoScreening = new CargoScreening();
        try {
            System.out.println("+++++++++++++++++++++++++++++++++++start of request +++++++++++++++++++++++++++++++++++");
            cargoScreening.process("e0d3c51454ed48058901d688393aea39", "m_1586883710474_CONFIRM_1022597");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
