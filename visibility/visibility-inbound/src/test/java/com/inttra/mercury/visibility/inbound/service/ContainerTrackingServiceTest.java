package com.inttra.mercury.visibility.inbound.service;

import com.google.common.collect.Lists;
import com.inttra.mercury.common.schema.visibility.export.v1.*;
import com.inttra.mercury.visibility.common.model.Container;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.model.EnrichedAttributes;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.StatusEventCodeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.inbound.persistence.dynamodb.ContainerEventTableDao;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ContainerTrackingServiceTest{
    ContainerTrackingService containerTrackingService;
    ResourceBundle eventCodeDescription ;
    @Mock
    ContainerEventTableDao containerEventTableDao;
    @Mock
    ContainerTypeService containerTypeService;
    @Mock
    GeographyService geographyService;
    @Mock
    NetworkParticipantService networkParticipantService;
    @Mock
    ParticipantService participantService;
    @Mock
    StatusEventCodeService statusEventCodeService;

    @Before
    public void setUpDependencies() {
        containerTrackingService = new ContainerTrackingService(containerEventTableDao, containerTypeService, geographyService, networkParticipantService, participantService, statusEventCodeService);

    }

   @Test
   public void testPopulateStatusEventCodeQualifier() {
       when(participantService.hasPremiumVisibility(123)).thenReturn(Boolean.FALSE);
       ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();

       ContainerTrackingEvent event1 = loadContainerTrackingEvent("VD");
       containerEventTableQueryResults.setContainerTrackingEventList(Lists.newArrayList(event1));

       when(containerEventTableDao.findByEquipmentId("something")).thenReturn(containerEventTableQueryResults);
       StatusEventCode code = StatusEventCode.builder().classifier("ACT").build();
       when(statusEventCodeService.getStatusEventCode("VD")).thenReturn(Optional.of(code));
       ContainerType  containerType = ContainerType.builder().typeCategory("THU1").typeCode("VD").id(103).build();
       when(containerTypeService.getContainerGroupType("ABC")).thenReturn(Optional.of(containerType));
       List<Container> containerList = containerTrackingService.searchContainerEventsByEquipmentId("something",123);
       Assertions.assertThat(containerList).isNotNull().isNotEmpty();
       Container container = containerList.get(0);
       Assertions.assertThat(container).isNotNull().hasFieldOrProperty("events");
       ContainerTrackingEventMessage containerTrackingEventMessage = container.getEvents().get(0);
       Assertions.assertThat(containerTrackingEventMessage).isNotNull().hasFieldOrProperty("eventClassifierCode")
               .extracting("eventClassifierCode").isEqualTo("ACT");
       verify(statusEventCodeService, times(1)).getStatusEventCode("VD");

   }

   @Test
   public void testEstimatedEvents(){
       when(participantService.hasPremiumVisibility(123)).thenReturn(Boolean.FALSE);
       ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();

       ContainerTrackingEvent event1 = loadContainerTrackingEvent("E");
       containerEventTableQueryResults.setContainerTrackingEventList(Lists.newArrayList(event1));

       when(containerEventTableDao.findByEquipmentId("12345")).thenReturn(containerEventTableQueryResults);
       StatusEventCode code = StatusEventCode.builder().classifier("EST").build();
       when(statusEventCodeService.getStatusEventCode("E")).thenReturn(Optional.of(code));
       ContainerType  containerType = ContainerType.builder().typeCategory("THU1").typeCode("E").id(103).build();
       when(containerTypeService.getContainerGroupType("ABC")).thenReturn(Optional.of(containerType));

       List<Container> containerList = containerTrackingService.searchContainerEventsByEquipmentId("12345",123);
       Assertions.assertThat(containerList).isNotNull().isNotEmpty();
       Container container = containerList.get(0);
       Assertions.assertThat(container).isNotNull().hasFieldOrProperty("events");
       ContainerTrackingEventMessage containerTrackingEventMessage = container.getEvents().get(0);
       Assertions.assertThat(containerTrackingEventMessage).isNotNull().hasFieldOrProperty("eventClassifierCode")
               .extracting("eventClassifierCode").isEqualTo("EST");
       verify(statusEventCodeService, times(1)).getStatusEventCode("E");

   }

    private ContainerTrackingEvent loadContainerTrackingEvent(String eventStatusCode){
        when(participantService.hasPremiumVisibility(123)).thenReturn(Boolean.FALSE);
        ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();
        List<ContainerTrackingEvent> containerTrackingEventList = new ArrayList<>();
        ContainerTrackingEvent  event = new ContainerTrackingEvent();
        ExportSEPartInt exportSEPartInt = new ExportSEPartInt();
        PISETransactionContentType piseTransactionContentType = new PISETransactionContentType();
        PISETransactionDetailsType piseTransactionDetailsType = new PISETransactionDetailsType();
        PIEquipmentTypeType equipmentTypeType = new PIEquipmentTypeType();
        PIEquipmentCodeType codeType = new PIEquipmentCodeType();
        codeType.setType(PIEquipmentCodeTypeValues.ISO);
        codeType.setValue("ABC");
        equipmentTypeType.setCode(codeType);
        PIEventDetailsType piEventDetailsType = new PIEventDetailsType();
        PIEventType eventType = new PIEventType();
        PIEventCodeType eventCodeType = new PIEventCodeType();
        eventCodeType.setType(PIEventCodeTypeValues.INTTRA);
        eventCodeType.setValue(eventStatusCode);
        eventType.setEventCode(eventCodeType);
        piEventDetailsType.setEventType(eventType);
        piseTransactionDetailsType.setEventDetails(piEventDetailsType);
        piseTransactionDetailsType.setEquipmentSizeType(equipmentTypeType);
        piseTransactionDetailsType.setEquipmentIdentifier("THU1");
        PISETransactionPropertiesType piseTransactionPropertiesType = new PISETransactionPropertiesType();
        piseTransactionContentType.setProperties(piseTransactionPropertiesType);
        piseTransactionContentType.setDetails(piseTransactionDetailsType);
        ExportSEPartInt.Transactions transactions = new ExportSEPartInt.Transactions();
        ExportPISETransactionType exportPISETransactionType = new ExportPISETransactionType();
        exportPISETransactionType.setContent(piseTransactionContentType);
        transactions.setTransaction(exportPISETransactionType);
        exportSEPartInt.setTransactions(transactions);
        event.setMessage(exportSEPartInt);
        event.setEquipmentIdentifier("THU1");
        event.setBookingNumber("THU1");
        containerTrackingEventList.add(event);
        containerEventTableQueryResults.setContainerTrackingEventList(containerTrackingEventList);
        return event;
    }
}