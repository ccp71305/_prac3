package com.inttra.mercury.vas.mappers.hapaglloyd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.hapaglloyd.ContainerGroup;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedServiceRequest;
import com.inttra.mercury.vas.model.hapaglloyd.constants.CargoType;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.constants.PartyRole;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;

import jakarta.ws.rs.WebApplicationException;

class InttraToHapaglloydValueAddedServiceRequestMapperTest {
    @Mock
    private ContainerTypeClient containerTypeClient;

    @InjectMocks
    private InttraToHapaglloydValueAddedServiceRequestMapper mapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        mapper = new InttraToHapaglloydValueAddedServiceRequestMapper(containerTypeClient);
    }

    @Test
    void mapRequest_nullRequest_throwsException() {
        InttraPrincipal principal = mock(InttraPrincipal.class);
        assertThrows(WebApplicationException.class, () -> mapper.mapRequest(null, principal));
    }

    @Test
    void mapRequest_validRequest_mapsAllFields() {
        ValueAddedServiceRequest vasRequest = mock(ValueAddedServiceRequest.class);
        InttraPrincipal principal = mock(InttraPrincipal.class);
        when(principal.getCompanyId()).thenReturn(123);
        when(vasRequest.getCodedParties()).thenReturn(Map.of(PartyRole.Shipper, 1));
        when(vasRequest.getContractOrTariffNumber()).thenReturn("RATE123");
        when(vasRequest.getPlaceOfReceipt()).thenReturn("POR");
        when(vasRequest.getPlaceOfDelivery()).thenReturn("POD");
        when(vasRequest.getDepartureDate()).thenReturn("2025-10-07");
        when(vasRequest.getLatestDeliveryDate()).thenReturn("2025-10-10");
        when(vasRequest.getVesselName()).thenReturn("VESSEL");
        Container container = mock(Container.class);
        when(container.getQuantity()).thenReturn(2);
        when(container.getIsoCode()).thenReturn("22G1");
        when(container.isHazardous()).thenReturn(false);
        when(container.isShipperOwned()).thenReturn(true);
        when(container.isOverSized()).thenReturn(false);
        when(container.isRefrigerated()).thenReturn(false);
        when(container.isNonActiveRefrigerated()).thenReturn(false);
        when(vasRequest.getContainers()).thenReturn(List.of(container));
        var containerType = mock(ContainerType.class);
        when(containerType.getGroupCode()).thenReturn("GP");
        when(containerTypeClient.getContainerType("22G1")).thenReturn(containerType);

        HapagLloydValueAddedServiceRequest result = mapper.mapRequest(vasRequest, principal);
        assertEquals(123, result.getCustomer());
        assertNotNull(result.getPartyFunctions());
        assertEquals("RATE123", result.getRateAgreementNumber());
        assertNotNull(result.getRoutingOfShipment());
        assertEquals("POR", result.getRoutingOfShipment().getPlaceOfCarrierReceipt());
        assertEquals("POD", result.getRoutingOfShipment().getPlaceOfCarrierDelivery());
        assertEquals("2025-10-07", result.getRoutingOfShipment().getEarliestDepartureDate());
        assertEquals("2025-10-10", result.getRoutingOfShipment().getLatestDeliveryDate());
        assertEquals("VESSEL", result.getRoutingOfShipment().getVesselName());
        assertNotNull(result.getContainerGroups());
        assertEquals(1, result.getContainerGroups().size());
        ContainerGroup group = result.getContainerGroups().get(0);
        assertEquals(2, group.getNumberOfContainers());
        assertEquals("GP", group.getContainerIsoSizeType());
        assertEquals(CargoType.DRY, group.getCargoType());
        assertFalse(group.getDangerousGoods());
        assertTrue(group.getShippersOwned());
    }

    @Test
    void mapRequest_blankRateAgreementNumber_doesNotSet() {
        ValueAddedServiceRequest vasRequest = mock(ValueAddedServiceRequest.class);
        InttraPrincipal principal = mock(InttraPrincipal.class);
        when(principal.getCompanyId()).thenReturn(123);
        when(vasRequest.getCodedParties()).thenReturn(Collections.emptyMap());
        when(vasRequest.getContractOrTariffNumber()).thenReturn("");
        when(vasRequest.getContainers()).thenReturn(Collections.emptyList());
        HapagLloydValueAddedServiceRequest result = mapper.mapRequest(vasRequest, principal);
        assertNull(result.getRateAgreementNumber());
    }

    @Test
    void getCargoType_variousTypes() {
        Container container = mock(Container.class);
        when(container.isOverSized()).thenReturn(true);
        assertEquals(CargoType.OOG, mapper.getCargoType(container));
        when(container.isOverSized()).thenReturn(false);
        when(container.isRefrigerated()).thenReturn(true);
        assertEquals(CargoType.REEFER, mapper.getCargoType(container));
        when(container.isRefrigerated()).thenReturn(false);
        when(container.isNonActiveRefrigerated()).thenReturn(true);
        assertEquals(CargoType.NON_OPERATIVE_REEFER, mapper.getCargoType(container));
        when(container.isNonActiveRefrigerated()).thenReturn(false);
        assertEquals(CargoType.DRY, mapper.getCargoType(container));
    }

    @Test
    void containerGroupCode_returnsIsoCodeIfBlank() {
        var containerType = mock(ContainerType.class);
        when(containerType.getGroupCode()).thenReturn("");
        when(containerTypeClient.getContainerType("22G1")).thenReturn(containerType);
        assertEquals("22G1", mapper.containerGroupCode("22G1"));
    }
}
