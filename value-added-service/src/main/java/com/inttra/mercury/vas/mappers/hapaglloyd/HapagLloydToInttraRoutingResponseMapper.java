package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLloydRoutingId;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLloydRoutingResponse;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLloydRoutingSection;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingDetail;
import com.inttra.mercury.vas.model.inttra.RestrictionReason;
import com.inttra.mercury.vas.model.inttra.RoutingId;
import com.inttra.mercury.vas.model.inttra.ScheduleDetail;
import com.inttra.mercury.vas.model.inttra.constants.TransportMode;
import com.inttra.mercury.vas.model.inttra.response.RoutingDetail;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.format.ISODateTimeFormat;

import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
public class HapagLloydToInttraRoutingResponseMapper {

    private static final String X_GLOBAL_TRANSACTION_ID = "X-Global-Transaction-ID";

    public RoutingsResponse mapResponse(HapagLloydRoutingResponse hapagLloydResponse, Response response) {
        RoutingsResponse routingsResponse = null;
        if (null != response && null != hapagLloydResponse && null != hapagLloydResponse.getRoutings()
                && !hapagLloydResponse.getRoutings().isEmpty()) {

            List<RoutingDetail> routings = new ArrayList<>();
            routingsResponse = RoutingsResponse.builder()
                    .routings(routings)
                    .carrierUniqueResponseId(String.valueOf(response.getHeaders().getFirst(X_GLOBAL_TRANSACTION_ID)))
                    .id(UUID.randomUUID().toString())
                    .build();
            hapagLloydResponse.getRoutings().stream().forEach(routingDetail -> {
                RoutingDetail routing = null;
                routing = RoutingDetail.builder()
                        .routingId(mapRoutingId(routingDetail))
                        .startLocationName(routingDetail.getStartLocationName())
                        .startLocationCode(routingDetail.getStartLocode())
                        .endLocationName(routingDetail.getEndLocationName())
                        .endLocationCode(routingDetail.getEndLocode())
                        .nameOfVesselOnMainCarriage(routingDetail.getNameOfVesselOnMainCarriage())
                        .scheduledVoyageNumberOnMainCarriage(routingDetail.getScheduleVoyageNumberOnMainCarriage())
                        .serviceOnMainCarriage(routingDetail.getServiceOnMainCarriage())
                        .departureDateTime(ISODateTimeFormat.dateTimeParser().parseDateTime(routingDetail.getDepartureDateTime()).toDate())
                        .arrivalDateTime(ISODateTimeFormat.dateTimeParser().parseDateTime(routingDetail.getArrivalDateTime()).toDate())
                        .transitTime(routingDetail.getTransitTime())
                        .numberOfTransshipments(routingDetail.getNumberOfTransshipments())
                        .availablityStatus(routingDetail.getAvailabilityStatus())
                        .displayRestriction(routingDetail.getDisplayRestriction())
                        .details(mapScheduleDetails(routingDetail))
                        .restrictionReasons(mapRestrictReason(routingDetail))
                        .build();
                routings.add(routing);
            });
        }
        return routingsResponse;
    }

    private RoutingId mapRoutingId(HapagLlyodRoutingDetail hapagLlyodRoutingDetail) {
        RoutingId routingId = null;
        if (null != hapagLlyodRoutingDetail && null != hapagLlyodRoutingDetail.getRoutingId()) {
            HapagLloydRoutingId hapagLloydRoutingId = hapagLlyodRoutingDetail.getRoutingId();
            routingId = RoutingId.builder()
                    .relativeNumber(hapagLloydRoutingId.getRelativeNumber())
                    .requestIdNumber(hapagLloydRoutingId.getRequestIdNumber())
                    .build();
        }
        return routingId;
    }

    private List<ScheduleDetail> mapScheduleDetails(HapagLlyodRoutingDetail hapagLlyodRoutingDetail) {
        List<ScheduleDetail> schedules = new ArrayList<>();
        if (null != hapagLlyodRoutingDetail && null != hapagLlyodRoutingDetail.getRoutingSections() &&
                !hapagLlyodRoutingDetail.getRoutingSections().isEmpty()) {
            hapagLlyodRoutingDetail.getRoutingSections().stream().forEach(routingSection -> {
                try {
                    schedules.add(ScheduleDetail.builder()
                            .startLocationCode(routingSection.getStandardLocode())
                            .startLocationName(routingSection.getStandardLocationName())
                            .endLocationCode(routingSection.getEndLocode())
                            .endLocationName(routingSection.getEndLocationName())
                            .modeOfTransport(mapTransportMode(routingSection))
                            .departureDateTime(ISODateTimeFormat.dateTimeParser().parseDateTime(routingSection.getDepartureDateTime()).toDate())
                            .arrivalDateTime(ISODateTimeFormat.dateTimeParser().parseDateTime(routingSection.getArrivalDateTime()).toDate())
                            .voyageNumber(routingSection.getVoyageNumber())
                            .scheduledVoyageNumber(routingSection.getScheduleVoyageNumber())
                            .vesselName(routingSection.getVesselName())
                            .service(routingSection.getMotServiceCode())
                            .transitTime(routingSection.getTransitTime() != null ?
                                    routingSection.getTransitTime().toString() : null)
                            .isMainCarriage(routingSection.getMainCarriage())
                            .build());
                } catch (Exception e) {
                    log.error("Unknown error from parsing HapagLloyd response: ", e);
                }
            });
        }
        return schedules;
    }

    //TODO Map based on latest swagger documentation from HapagLloyd
    private TransportMode mapTransportMode(HapagLloydRoutingSection routingSection) {
        TransportMode transportMode = null;
        if (null != routingSection && StringUtils.isNotEmpty(routingSection.getModeOfTransport())) {
            if ("VE".equalsIgnoreCase(routingSection.getModeOfTransport())) {
                transportMode = TransportMode.OceanVessel;
            }
        }
        return transportMode;
    }

    private List<RestrictionReason> mapRestrictReason(HapagLlyodRoutingDetail routingDetail) {
        List<RestrictionReason> restrictReasons = new ArrayList<>();
        if (null != routingDetail && null != routingDetail.getRestrictionReasons() && !routingDetail.getRestrictionReasons().isEmpty()) {
            routingDetail.getRestrictionReasons().stream().forEach(reason -> {
                restrictReasons.add(RestrictionReason.builder()
                        .restrictionCode(reason.getRestrictionCode())
                        .restrictionDescription(reason.getRestrictionDescription())
                        .openTeuForStandardContainer(reason.getOpenTeuForStandardContainer())
                        .openPlugsForActiveReefer(reason.getOpenPlugsForActiveReefer())
                        .openWeightInKgm(reason.getOpenWeightInKgm())
                        .build());
            });
        }
        return restrictReasons;
    }
}