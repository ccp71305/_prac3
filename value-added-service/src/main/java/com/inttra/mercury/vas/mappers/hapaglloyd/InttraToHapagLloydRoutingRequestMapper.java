package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.mappers.InttraToCarrierRoutingRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.ContainerDetails;
import com.inttra.mercury.vas.model.hapaglloyd.constants.Haulage;
import com.inttra.mercury.vas.model.hapaglloyd.constants.ModeOfTransport;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLloydContractPartyIdentificator;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingRequest;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import com.inttra.mercury.vas.model.inttra.constants.TransportMode;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class InttraToHapagLloydRoutingRequestMapper implements InttraToCarrierRoutingRequestMapper<HapagLlyodRoutingRequest> {

    private static final String EXPORT = "Export";
    private static final String IMPORT = "Import";
    private static final String DOOR = "Door";
    private static final String PORT = "Port";

    @Override
    public HapagLlyodRoutingRequest mapRequest(RoutingsRequest inttraRoutingRequest, InttraPrincipal actor) {

        if (inttraRoutingRequest == null) {
            throw new WebApplicationException("Request cannot be null", Response.Status.BAD_REQUEST);
        } else {
            HapagLloydContractPartyIdentificator contractPartyIdentificator = null;
            if (null != inttraRoutingRequest.getContractPartyIdentificator()) {
                contractPartyIdentificator =
                        HapagLloydContractPartyIdentificator.builder()
                                .name(inttraRoutingRequest.getContractPartyIdentificator().getName())
                                .supplement(inttraRoutingRequest.getContractPartyIdentificator().getSupplement()).build();
            }

            return HapagLlyodRoutingRequest.builder()
                    .origin(inttraRoutingRequest.getOrigin())
                    .destination(inttraRoutingRequest.getDestination())
                    .earliestDeparture(inttraRoutingRequest.getEarliestDeparture())
                    .latestArrival(inttraRoutingRequest.getLatestArrival())
                    .timeRange(inttraRoutingRequest.getTimeRange())
                    .isHazardous(inttraRoutingRequest.getIsHazardous())
                    .isReefer(inttraRoutingRequest.getIsReefer())
                    .isOutOfGauge(inttraRoutingRequest.getIsOutOfGauge())
                    .onlyDirectRoutes(inttraRoutingRequest.getOnlyDirectRoutes())
                    .contractPartyIdentifier(contractPartyIdentificator)
                    .exportMot(mapModeOfTransport(inttraRoutingRequest.getExportMot()))
                    .importMot(mapModeOfTransport(inttraRoutingRequest.getImportMot()))
                    .exportHaulage(mapHaulage(inttraRoutingRequest.getExportHaulage(), EXPORT))
                    .importHaulage(mapHaulage(inttraRoutingRequest.getImportHaulage(), IMPORT))
                    .containerDetails(mapContainerDetails(inttraRoutingRequest.getContainerDetails()))
                    .build();
        }
    }

    private String mapModeOfTransport(TransportMode transportMode) {
        if (transportMode != null) {
            switch (transportMode) {
                case RailTransport:
                    return ModeOfTransport.Rail.getValue();
                case MaritimeTransport:
                    return ModeOfTransport.Vessel.getValue();
                case RoadTransport:
                    return ModeOfTransport.Truck.getValue();
                case InlandWaterTransport:
                    return ModeOfTransport.Waterway_Barge.getValue();
                case RailRoadTransport:
                case RailWaterTransport:
                    return ModeOfTransport.Combined_Rail.getValue();
                case RoadWaterTransport:
                    return ModeOfTransport.Combined_Waterway.getValue();
            }
        }
        return null;
    }

    private String mapHaulage(MovementType movementType, String type) {
        String haulage = null;
        if (movementType != null && StringUtils.isNotEmpty(type)) {
            String moveType = movementType.toString();
            if (EXPORT.equalsIgnoreCase(type)) {
                if (moveType.startsWith(DOOR)) {
                    haulage = Haulage.DOOR.name();
                } else if (moveType.startsWith(PORT)) {
                    haulage = Haulage.CONTAINER_TERMINAL.name();
                }
            } else if (IMPORT.equalsIgnoreCase(type)) {
                if (moveType.endsWith(DOOR)) {
                    haulage = Haulage.DOOR.name();
                } else if (moveType.endsWith(PORT)) {
                    haulage = Haulage.CONTAINER_TERMINAL.name();
                }
            }
        }
        return haulage;
    }

    private List<ContainerDetails> mapContainerDetails(List<Container> containerList) {
        List<ContainerDetails> containerDetails = null;
        if (null != containerList && !containerList.isEmpty()) {
            containerDetails = new ArrayList<>();
            List<ContainerDetails> finalContainerDetails = containerDetails;
            containerList.forEach(container -> finalContainerDetails.add(ContainerDetails.builder()
                    .containerIsoSizeType(container.getIsoCode())
                    .equipmentAmount(container.getQuantity())
                    .isShippersOwnedContainer(container.isShipperOwned())
                    .build()));
        }

        return containerDetails;
    }
}
