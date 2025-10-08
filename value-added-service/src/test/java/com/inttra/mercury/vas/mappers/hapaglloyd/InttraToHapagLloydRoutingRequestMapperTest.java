package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.model.hapaglloyd.constants.Haulage;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingRequest;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.WebApplicationException;

import static org.junit.jupiter.api.Assertions.*;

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

        @Test
        public void testEmptyRequest() {
                mapper = new InttraToHapagLloydRoutingRequestMapper();
                assertThrows(WebApplicationException.class, () -> mapper.mapRequest(null, null));
        }

    @Test
    public void testMapModeOfTransport_AllBranches() throws Exception {
        var mapper = new InttraToHapagLloydRoutingRequestMapper();
        var method = InttraToHapagLloydRoutingRequestMapper.class.getDeclaredMethod("mapModeOfTransport", com.inttra.mercury.vas.model.inttra.constants.TransportMode.class);
        method.setAccessible(true);
        for (var mode : com.inttra.mercury.vas.model.inttra.constants.TransportMode.values()) {
            method.invoke(mapper, mode);
        }
        // null branch
        assertNull(method.invoke(mapper, (Object) null));
    }

    @Test
    public void testMapHaulage_AllBranches() throws Exception {
        var mapper = new InttraToHapagLloydRoutingRequestMapper();
        var method = InttraToHapagLloydRoutingRequestMapper.class.getDeclaredMethod("mapHaulage", com.inttra.mercury.vas.model.inttra.constants.MovementType.class, String.class);
        method.setAccessible(true);
        // Export Door
        assertEquals("DOOR", method.invoke(mapper, com.inttra.mercury.vas.model.inttra.constants.MovementType.DoorToPort, "Export"));
        // Export Port
        assertEquals("CONTAINER_TERMINAL", method.invoke(mapper, com.inttra.mercury.vas.model.inttra.constants.MovementType.PortToPort, "Export"));
        // Import Door
        assertEquals("DOOR", method.invoke(mapper, com.inttra.mercury.vas.model.inttra.constants.MovementType.PortToDoor, "Import"));
        // Import Port
        assertEquals("CONTAINER_TERMINAL", method.invoke(mapper, com.inttra.mercury.vas.model.inttra.constants.MovementType.PortToPort, "Import"));
        // null and empty branches
        assertNull(method.invoke(mapper, null, null));
        assertNull(method.invoke(mapper, com.inttra.mercury.vas.model.inttra.constants.MovementType.PortToPort, null));
    }

    @Test
    public void testMapContainerDetails_AllBranches() throws Exception {
        var mapper = new InttraToHapagLloydRoutingRequestMapper();
        var method = InttraToHapagLloydRoutingRequestMapper.class.getDeclaredMethod("mapContainerDetails", java.util.List.class);
        method.setAccessible(true);
        // null branch
        assertNull(method.invoke(mapper, (Object) null));
        // empty list branch
        assertNull(method.invoke(mapper, java.util.Collections.emptyList()));
        // valid list
        var container = new com.inttra.mercury.vas.model.inttra.Container();
        container.setIsoCode("20GP");
        container.setQuantity(1);
        container.setShipperOwned(true);
        var result = (java.util.List<?>) method.invoke(mapper, java.util.Collections.singletonList(container));
        assertNotNull(result);
        assertEquals(1, result.size());
    }
}