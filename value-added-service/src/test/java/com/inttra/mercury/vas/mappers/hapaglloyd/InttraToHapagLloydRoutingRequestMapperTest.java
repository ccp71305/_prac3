package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.model.hapaglloyd.constants.Haulage;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingRequest;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class InttraToHapagLloydRoutingRequestMapperTest {

    private InttraToHapagLloydRoutingRequestMapper mapper;

    @Test
    public void testMapRequest() {

        mapper = new InttraToHapagLloydRoutingRequestMapper();
        RoutingsRequest request = TestUtil.getJsonResource("RoutingRequest.json",
                new TypeReference<>() {
                });

        HapagLlyodRoutingRequest hapagLlyodRoutingRequest = mapper.mapRequest(request, null);
        assertEquals(request.getContractPartyIdentificator().getName(),
                hapagLlyodRoutingRequest.getContractPartyIdentifier().getName());
        assertEquals(request.getContractPartyIdentificator().getSupplement(),
                hapagLlyodRoutingRequest.getContractPartyIdentifier().getSupplement());
        assertEquals(request.getDestination(), hapagLlyodRoutingRequest.getDestination());
        assertEquals(request.getOrigin(), hapagLlyodRoutingRequest.getOrigin());
        assertEquals(request.getEarliestDeparture(), hapagLlyodRoutingRequest.getEarliestDeparture());
        assertEquals(request.getLatestArrival(), hapagLlyodRoutingRequest.getLatestArrival());
        assertEquals(request.getTimeRange(), hapagLlyodRoutingRequest.getTimeRange());
        assertEquals(Haulage.DOOR.name(), hapagLlyodRoutingRequest.getExportHaulage());
        assertEquals(Haulage.CONTAINER_TERMINAL.name(), hapagLlyodRoutingRequest.getImportHaulage());
        assertTrue(hapagLlyodRoutingRequest.getOnlyDirectRoutes());
        assertTrue(hapagLlyodRoutingRequest.getIsHazardous());
        assertTrue(hapagLlyodRoutingRequest.getIsReefer());
        assertTrue(hapagLlyodRoutingRequest.getIsOutOfGauge());
        assertEquals(1, hapagLlyodRoutingRequest.getContainerDetails().size());
        assertEquals(request.getContainerDetails().get(0).getIsoCode(),
                hapagLlyodRoutingRequest.getContainerDetails().get(0).getContainerIsoSizeType());
        assertEquals(request.getContainerDetails().get(0).getQuantity(),
                hapagLlyodRoutingRequest.getContainerDetails().get(0).getEquipmentAmount());
        assertEquals(request.getContainerDetails().get(0).isShipperOwned(),
                hapagLlyodRoutingRequest.getContainerDetails().get(0).getIsShippersOwnedContainer());
        assertEquals(request.getContractPartyIdentificator().getName(),
                hapagLlyodRoutingRequest.getContractPartyIdentifier().getName());
        assertEquals(request.getContractPartyIdentificator().getSupplement(),
                hapagLlyodRoutingRequest.getContractPartyIdentifier().getSupplement());
    }

    @Test(expected = WebApplicationException.class)
    public void testEmptyRequest() {
        mapper = new InttraToHapagLloydRoutingRequestMapper();
        mapper.mapRequest(null, null);
    }
}