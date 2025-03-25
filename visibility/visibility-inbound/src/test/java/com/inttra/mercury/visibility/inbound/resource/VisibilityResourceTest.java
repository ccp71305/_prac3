package com.inttra.mercury.visibility.inbound.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.common.model.versions.v1.external.Container;
import com.inttra.mercury.visibility.inbound.service.ContainerTrackingService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class VisibilityResourceTest {

    @Mock
    ContainerTrackingService containerTrackingService;

    @Mock
    SecurityContext securityContext;

    InttraPrincipal inttraPrincipal;

    VisibilityResource resource;

    @BeforeEach
    void setUp() {
        inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(802435);
        resource = new VisibilityResource(containerTrackingService);
    }

    @Test
    void getContainers() {
        doReturn(inttraPrincipal).when(securityContext).getUserPrincipal();
        doReturn(List.of(Container.builder().build())).when(containerTrackingService).searchContainerEventsByBkInttraReference(anyString(), anyInt());
        assertNotNull(resource.getContainers(securityContext, "1234", null, null, null, null));
        verify(securityContext).getUserPrincipal();
        verify(containerTrackingService).searchContainerEventsByBkInttraReference(anyString(), anyInt());

        doReturn(List.of(Container.builder().build())).when(containerTrackingService).searchContainerEventsByBookingNumber(anyString(), anyInt());
        assertNotNull(resource.getContainers(securityContext, null, null, "ocbn", null, null));
        verify(securityContext, times(2)).getUserPrincipal();
        verify(containerTrackingService).searchContainerEventsByBookingNumber(anyString(), anyInt());

        doReturn(List.of(Container.builder().build())).when(containerTrackingService).searchContainerEventsByBillOfLading(anyString(), anyInt());
        assertNotNull(resource.getContainers(securityContext, null, "bl", null, null, null));
        verify(securityContext, times(3)).getUserPrincipal();
        verify(containerTrackingService).searchContainerEventsByBillOfLading(anyString(), anyInt());

        doReturn(List.of(Container.builder().build())).when(containerTrackingService).searchContainerEventsByEquipmentId(anyString(), anyInt());
        assertNotNull(resource.getContainers(securityContext, null, null, null, "equip", null));
        verify(securityContext, times(4)).getUserPrincipal();
        verify(containerTrackingService).searchContainerEventsByEquipmentId(anyString(), anyInt());

        doReturn(List.of(Container.builder().build())).when(containerTrackingService).searchContainerEventsThroughAllKeys(anyString(), anyInt());
        assertNotNull(resource.getContainers(securityContext, null, null, null, null, "any"));
        verify(securityContext, times(5)).getUserPrincipal();
        verify(containerTrackingService).searchContainerEventsThroughAllKeys(anyString(), anyInt());

        assertThrows(WebApplicationException.class, ()-> resource.getContainers(securityContext, "", null, null, null, null));

        assertNotNull(resource.getContainers(securityContext, null, null, null, null, null));

    }
}