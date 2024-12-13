package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ContainerTrackingSearchServiceTest {

    @Mock
    ExternalContainerTrackingService containerTrackingService;

    ContainerTrackingSearchService service;

    @BeforeEach
    void setUp() {
        service = new ContainerTrackingSearchService(containerTrackingService);
    }

    @Test
    void testGetEvents_v1() {
        Container container = new Container();
        List<Container> containers = List.of(container);
        doReturn(null).when(containerTrackingService).searchContainerEventsByBkInttraReference(anyString(), anyInt());
        assertThat(service.getEvents_v1("1234", null, null, null, 802435)).isEmpty();
        verify(containerTrackingService, times(1)).searchContainerEventsByBkInttraReference(anyString(), anyInt());


        doReturn(Collections.emptyList()).when(containerTrackingService).searchContainerEventsByBkInttraReference(anyString(), anyInt());
        assertThat(service.getEvents_v1("1234", null, null, null, 802435)).isEmpty();
        verify(containerTrackingService, times(2)).searchContainerEventsByBkInttraReference(anyString(), anyInt());

        doReturn(containers).when(containerTrackingService).searchContainerEventsByBkInttraReference(anyString(), anyInt());
        assertThat(service.getEvents_v1("1234", null, null, null, 802435).get(0).getEvents()).isEmpty();
        verify(containerTrackingService, times(3)).searchContainerEventsByBkInttraReference(anyString(), anyInt());

        container.setEvents(Collections.emptyList());
        assertThat(service.getEvents_v1("1234", null, null, null, 802435).get(0).getEvents()).isEmpty();
        verify(containerTrackingService, times(4)).searchContainerEventsByBkInttraReference(anyString(), anyInt());

        container.setEvents(List.of(ContainerTrackingEventMessage.builder().comments(List.of("comments")).build()));
        assertThat(service.getEvents_v1("1234", null, null, null, 802435).get(0).getEvents()).isNotEmpty();
        verify(containerTrackingService, times(5)).searchContainerEventsByBkInttraReference(anyString(), anyInt());


        doReturn(containers).when(containerTrackingService).searchContainerEventsByBookingNumber(anyString(), anyInt());
        assertThat(service.getEvents_v1(null, "ocbn", null, null, 802435).get(0).getEvents()).isNotEmpty();
        verify(containerTrackingService).searchContainerEventsByBookingNumber(anyString(), anyInt());

        doReturn(containers).when(containerTrackingService).searchContainerEventsByBillOfLading(anyString(), anyInt());
        assertThat(service.getEvents_v1(null, null, "bl", null, 802435).get(0).getEvents()).isNotEmpty();
        verify(containerTrackingService).searchContainerEventsByBillOfLading(anyString(), anyInt());

        doReturn(containers).when(containerTrackingService).searchContainerEventsByEquipmentId(anyString(), anyInt());
        assertThat(service.getEvents_v1(null, null, null, "equipRef", 802435).get(0).getEvents()).isNotEmpty();
        verify(containerTrackingService).searchContainerEventsByEquipmentId(anyString(), anyInt());

        assertThat(service.getEvents_v1(null, null, null, null, 802435)).isEmpty();

    }

    @Test
    void testGetEvents_v1_2() {
        assertThat(service.getEvents_v1_2(null, null, null, null, 802435)).isEmpty();
    }

    @Test
    void testBroadSearchEvents_v1() {
        assertThat(service.broadSearchEvents_v1(null, 802435)).isEmpty();

        Container container = new Container();
        container.setEvents(List.of(ContainerTrackingEventMessage.builder().build()));
        List<Container> containers = List.of(container);
        doReturn(containers).when(containerTrackingService).searchContainerEventsThroughAllKeys(anyString(), anyInt());
        assertThat(service.broadSearchEvents_v1("key", 802435)).isNotEmpty();
        verify(containerTrackingService).searchContainerEventsThroughAllKeys(anyString(), anyInt());
    }

    @Test
    void testBroadSearchEvents_v1_2() {
        Container container = new Container();
        container.setEvents(List.of(ContainerTrackingEventMessage.builder().build()));
        List<Container> containers = List.of(container);
        doReturn(containers).when(containerTrackingService).searchContainerEventsThroughAllKeys(anyString(), anyInt());
        assertThat(service.broadSearchEvents_v1_2("key", 802435)).isNotEmpty();
        verify(containerTrackingService).searchContainerEventsThroughAllKeys(anyString(), anyInt());

        assertThrows(WebApplicationException.class, ()->service.broadSearchEvents_v1_2(" ", 802435));
    }
}