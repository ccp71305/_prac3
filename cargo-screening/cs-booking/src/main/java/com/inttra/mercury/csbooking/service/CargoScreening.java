package com.inttra.mercury.csbooking.service;


import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.ContractEnum;
import com.inttra.mercury.csbooking.dao.BookingDetailDao;
import com.inttra.mercury.csbooking.elasticsearch.Indexer;
import com.inttra.mercury.csbooking.lambda.HandlerSupport;
import com.inttra.mercury.csbooking.service.mapper.BookingMapper;
import com.inttra.mercury.csbooking.service.mapper.LineMapper;
import com.inttra.mercury.csbooking.service.mapper.LocationMapper;
import com.inttra.mercury.csbooking.service.mapper.PartnerMapper;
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
import static com.inttra.mercury.csbooking.service.APIConstants.STATUS_HOLD;
import static com.inttra.mercury.csbooking.service.APIConstants.STATUS_XPATH;


@Slf4j
public class CargoScreening {
    private final BookingDetailDao bookingDetailDao;
    private final Indexer indexer;
    private final AmberRoadService amberRoadService;
    private final BookingMapper transformer;

    public CargoScreening() {
        this(HandlerSupport.bookingDetailDao(), new Indexer(newJestClient()),
                new AmberRoadService(), new BookingMapper(new LocationMapper(), new PartnerMapper(), new LineMapper(), Clock.systemUTC())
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
                    bookingDetail.getState() == BookingState.CONFIRM ||
                    bookingDetail.getState() == BookingState.PENDING) {

                com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1 cargoScreeningInbound = null;
                try {
                    cargoScreeningInbound = transformer.buildRequest(bookingDetail);
                } catch (Exception ex) {
                    log.error(String.format("Error during transformation id: %S , sequence: %S , INTTRARef: %s ",
                            id, sequence, bookingDetail.getInttraReferenceNumber()), ex);
                    throw new NonRecoverableException(ex);
                }
                String response = amberRoadService.callService(cargoScreeningInbound);
                boolean complianceRisk = evaluateComplianceRisk(response);
                log.info(String.format("Compliance Risk for INTTRARef:%s  is %s", bookingDetail.getInttraReferenceNumber(),
                        complianceRisk));
                indexer.updateCargoScreenStatus(bookingDetail.getInttraReferenceNumber(), complianceRisk);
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
            //cargoScreening.process("0a7de1152fb74b94a6959bfdcd0ba1eb", "m_1587558800322_REQUEST_152935230");
            cargoScreening.process("0a7de1152fb74b94a6959bfdcd0ba1eb", "m_1587561221745_CONFIRM_152935230");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
