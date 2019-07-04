package com.inttra.mercury.oceanschedules.client.external.cma;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.code;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.date;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.imo;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.legTransitTime;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.name;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.point;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.pointFrom;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.pointTo;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.portCutoffDate;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.routingDetails;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.service;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.terminal;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.transitTime;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.transportMode;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.vessel;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.vgmCutoffDate;
import static com.inttra.mercury.oceanschedules.client.external.cma.CMA_RESPONSE_KEYS.voyageReference;

/**
 * TODO: Complete implementation
 */
@Singleton
@Slf4j
public class CmaClient extends ExternalClient {
    private static final DateTimeFormatter CMA_DATE_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    private static final String CMA_API_KEY = "cma";
    private static final String REQUEST_ORIGIN_KEY = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
    private static final String REQUEST_DESTINATION_KEY = ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute();
    private static final String CMA_ORIGIN_KEY = "portOfLoading";
    private static final String CMA_DESTINATION_KEY = "portOfDischarge";
    private static final String LINER = "LINER";


    @Inject
    public CmaClient(@Named(CMA_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                     CommonClient client,
                     ElasticSearchClient elasticSearchClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> cmaRequest = new MultivaluedHashMap<>();
        cmaRequest.add(CMA_ORIGIN_KEY, inputQueryParam.get(REQUEST_ORIGIN_KEY));
        cmaRequest.add(CMA_DESTINATION_KEY, inputQueryParam.get(REQUEST_DESTINATION_KEY));
        return cmaRequest;
    }

    @Override
    protected List<Schedule> mapCarrierResponseToSchedules(List<LinkedHashMap<String, Object>> carrierResponse) {
        List<Schedule> mappedSchedules = new ArrayList<>();
        for (Map<String, Object> cmaSchedule : carrierResponse) {
            Schedule schedule = new Schedule();
            // TODO: Missing SCAC Code or mapping from shippingCompany to scac code
            schedule.setScac("CMDU");
            schedule.setTotalDuration((Integer)cmaSchedule.get(transitTime.name()));
            List<Map<String, Object>> cmaLegs = (List<Map<String, Object>>)cmaSchedule.get(routingDetails.name());
            int sequence = 0;
            List<TransportLeg> scheduleLegs = new ArrayList<>();
            for (Map<String, Object> cmaLeg : cmaLegs) {
                TransportLeg transportLeg = new TransportLeg();
                transportLeg.setSequence(++sequence);
                updateDeparture(transportLeg, cmaLeg);
                updateDestination(transportLeg, cmaLeg);
                Map<String, Object> vesselInfo = (Map<String, Object>)cmaLeg.get(vessel.name());
                if (vesselInfo != null) {
                    transportLeg.setTransportName((String) vesselInfo.get(name.name()));
                    transportLeg.setTransportID((String) vesselInfo.get(imo.name()));
                }
                transportLeg.setConveyanceNumber((String)cmaLeg.get(voyageReference.name()));
                Map<String, Object> serviceGroup = (Map<String, Object>)cmaLeg.get(service.name());
                if (serviceGroup != null) {
                    String serviceName = (String)serviceGroup.get(name.name());
                    if (serviceName == null) {
                        serviceName = (String)serviceGroup.get(code.name());
                    }
                    transportLeg.setServiceName(serviceName);
                }
                transportLeg.setTransitDuration((Integer)cmaLeg.get(legTransitTime.name()));
                String transport = (String)cmaLeg.get(transportMode.name());
                if (transport == null) {
                    transportLeg.setTransportType(LINER);
                } else {
                    transportLeg.setTransportType(transport);
                }
                if (sequence > 1) {
                    transportLeg.setTransshipmentIndicator(true);
                } else {
                    transportLeg.setTransshipmentIndicator(false);
                    schedule.setOriginUnloc(transportLeg.getDepartureUnloc());
                    schedule.setOriginTerminal(transportLeg.getDepartureTerminal());
                    schedule.setOriginDepartureDate(transportLeg.getDepartureDate());
                    Map<String, Object>  cmaFromPort = (Map<String, Object>)cmaLeg.get(pointFrom.name());
                    String terminalCutoff  = (String)cmaFromPort.get(portCutoffDate.name());
                    if (!Strings.isNullOrEmpty(terminalCutoff)) {
                        schedule.setTerminalCutoff(ZonedDateTime.parse(terminalCutoff, CMA_DATE_FORMAT));
                    }
                    String vgmCutoff  = (String)cmaFromPort.get(vgmCutoffDate.name());
                    if (!Strings.isNullOrEmpty(vgmCutoff)) {
                        schedule.setVgmCutoff(ZonedDateTime.parse(vgmCutoff, CMA_DATE_FORMAT));
                    }
                }
                scheduleLegs.add(transportLeg);
            }
            //Set Vessel of schedule to the first Liner
            for (TransportLeg leg: scheduleLegs) {
                if (LINER.equalsIgnoreCase(leg.getTransportType())) {
                    schedule.setServiceName(leg.getServiceName());
                    schedule.setVesselName(leg.getTransportName());
                    schedule.setVoyageNumber(leg.getConveyanceNumber());
                    schedule.setImoNumber(leg.getTransportID());
                    break;
                }
            }
            int lastLeg = scheduleLegs.size() - 1;
            schedule.setDestinationUnloc(scheduleLegs.get(lastLeg).getArrivalUnloc());
            schedule.setDestinationTerminal(scheduleLegs.get(lastLeg).getArrivalTerminal());
            schedule.setDestinationArrivalDate(scheduleLegs.get(lastLeg).getArrivalDate());
            if (lastLeg > 0) {
                schedule.setLegs(scheduleLegs);
                schedule.setScheduleType("transshipment");
            } else {
                schedule.setScheduleType("direct");
            }
            mappedSchedules.add(schedule);
        }
        return mappedSchedules;
    }

    private void updateDeparture(TransportLeg transportLeg , Map<String, Object> cmaLeg) {
        Map<String, Object> cmaFromPort = (Map<String, Object>)cmaLeg.get(pointFrom.name());

        Map<String, Object> cmaFromPortPoint = (Map<String, Object>)cmaFromPort.get(point.name());
        transportLeg.setDepartureUnloc((String)cmaFromPortPoint.get(code.name()));

        Map<String, Object> cmaFromPortTerminal = (Map<String, Object>)cmaFromPort.get(terminal.name());
        if (cmaFromPortTerminal != null) {
            transportLeg.setDepartureTerminal((String) cmaFromPortTerminal.get(name.name()));
        }

        //TODO: Need to review how timezones are addressed. OS datetime should not have timezones
        //Treat localtime as UTC
        String departureDate = (String)cmaFromPort.get(date.name());
        transportLeg.setDepartureDate(ZonedDateTime.parse(departureDate, CMA_DATE_FORMAT));

    }

    private void updateDestination(TransportLeg transportLeg , Map<String, Object> cmaLeg) {
        Map<String, Object> cmaToPort = (Map<String, Object>)cmaLeg.get(pointTo.name());

        Map<String, Object> cmaToPortPoint = (Map<String, Object>)cmaToPort.get(point.name());
        transportLeg.setArrivalUnloc((String)cmaToPortPoint.get(code.name()));

        Map<String, Object> cmaToPortTerminal = (Map<String, Object>)cmaToPort.get(terminal.name());
        if (cmaToPortTerminal != null) {
            transportLeg.setArrivalTerminal((String) cmaToPortTerminal.get(name.name()));
        }

        //TODO: Need to review how timezones are addressed. OS datetime should not have timezones
        //Treat localtime as UTC
        String arrivalDate = (String)cmaToPort.get(date.name());
        transportLeg.setArrivalDate(ZonedDateTime.parse(arrivalDate, CMA_DATE_FORMAT));

    }
}
