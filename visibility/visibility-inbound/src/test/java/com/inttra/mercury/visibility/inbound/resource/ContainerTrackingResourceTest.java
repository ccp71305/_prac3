package com.inttra.mercury.visibility.inbound.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.inbound.service.ContainerEventService;
import com.inttra.mercury.visibility.inbound.service.ContainerTrackingSearchService;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ContainerTrackingResourceTest {

    @Mock
    ContainerTrackingSearchService containerTrackingSearchService;
    @Mock
    ContainerEventService containerEventService;

    ContainerTrackingResource resource;

    @Mock
    SecurityContext securityContext;

    InttraPrincipal inttraPrincipal;

    @BeforeEach
    void setUp() {
        inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(802435);
        resource = new ContainerTrackingResource(containerTrackingSearchService, containerEventService);
    }

    @Test
    void getEvents_v1() {
        doReturn(Collections.emptyList()).when(containerTrackingSearchService).getEvents_v1(anyString(), anyString(), anyString(), anyString(), anyInt());
        doReturn(inttraPrincipal).when(securityContext).getUserPrincipal();
        assertNotNull(resource.getEvents_v1(securityContext, "inttraRef", "ocbn", "bl", "eqipmentId"));
        verify(securityContext).getUserPrincipal();
        verify(containerTrackingSearchService).getEvents_v1(anyString(), anyString(), anyString(), anyString(), anyInt());
    }

    @Test
    void broadSearchEvents_v_1() {
        doReturn(inttraPrincipal).when(securityContext).getUserPrincipal();
        doReturn(Collections.emptyList()).when(containerTrackingSearchService).broadSearchEvents_v1(anyString(), anyInt());
        assertNotNull(resource.broadSearchEvents_v_1(securityContext, "board_search_key"));
        verify(securityContext).getUserPrincipal();
        verify(containerTrackingSearchService).broadSearchEvents_v1(anyString(), anyInt());
    }

    @Test
    void getEvents_v1_2() {
        doReturn(Collections.emptyList()).when(containerTrackingSearchService).getEvents_v1_2(anyString(), anyString(), anyString(), anyString(), anyInt());
        doReturn(inttraPrincipal).when(securityContext).getUserPrincipal();
        assertNotNull(resource.getEvents_v1_2(securityContext, "inttraRef", "ocbn", "bl", "eqipmentId"));
        verify(securityContext).getUserPrincipal();
        verify(containerTrackingSearchService).getEvents_v1_2(anyString(), anyString(), anyString(), anyString(), anyInt());
    }

    @Test
    void broadSearchEvents_v_1_2() {
        doReturn(inttraPrincipal).when(securityContext).getUserPrincipal();
        doReturn(Collections.emptyList()).when(containerTrackingSearchService).broadSearchEvents_v1_2(anyString(), anyInt());
        assertNotNull(resource.broadSearchEvents_v_1_2(securityContext, "board_search_key"));
        verify(securityContext).getUserPrincipal();
        verify(containerTrackingSearchService).broadSearchEvents_v1_2(anyString(), anyInt());
    }

    @Test
    void createContainerEvent() {
        doReturn(inttraPrincipal).when(securityContext).getUserPrincipal();
        doReturn(new ContainerEventResponse()).when(containerEventService).createContainerEvent(any(ContainerEventSubmission.class));
        assertNotNull(resource.createContainerEvent(securityContext, ContainerEventSubmission.builder().build()));
        verify(securityContext).getUserPrincipal();
        verify(containerEventService).createContainerEvent(any(ContainerEventSubmission.class));
    }

    @Test
    void getContainerEvent() {
        doReturn(List.of(ContainerEvent.builder().build())).when(containerEventService).getById(anyString());
        assertNotNull(resource.getContainerEvent(securityContext, "inttraRef"));
        verify(containerEventService).getById(anyString());
    }
}