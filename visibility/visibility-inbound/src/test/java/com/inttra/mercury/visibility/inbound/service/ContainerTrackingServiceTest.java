package com.inttra.mercury.visibility.inbound.service;

import com.google.common.collect.Lists;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPISETransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionPropertiesType;
import com.inttra.mercury.visibility.common.model.Container;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.StatusEventCodeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.inbound.persistence.dynamodb.ContainerEventTableDao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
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

    @BeforeEach
    public void setUpDependencies() {
        containerTrackingService = new ContainerTrackingService(containerEventTableDao, containerTypeService, geographyService, networkParticipantService, participantService, statusEventCodeService);

    }

   @Test
   public void testPopulateStatusEventCodeQualifier() {
       when(participantService.hasPremiumVisibility(123)).thenReturn(Boolean.FALSE);
       ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();

       ContainerTrackingEvent event1 = loadContainerTrackingEvent("VD");
       event1.setCarrierId("1234");
       containerEventTableQueryResults.setContainerTrackingEventList(Lists.newArrayList(event1));

       when(containerEventTableDao.findByEquipmentId("something")).thenReturn(containerEventTableQueryResults);
       StatusEventCode code = StatusEventCode.builder().classifier("ACT").build();
       when(statusEventCodeService.getStatusEventCode("VD")).thenReturn(Optional.of(code));
       ContainerType  containerType = ContainerType.builder().typeCategory("THU1").typeCode("VD").id(103).build();
       when(containerTypeService.getContainerGroupType("ABC")).thenReturn(Optional.of(containerType));
       List<Container> containerList = containerTrackingService.searchContainerEventsByEquipmentId("something",123);
       assertThat(containerList).isNotNull().isNotEmpty();
       Container container = containerList.get(0);
       assertThat(container).isNotNull().hasFieldOrProperty("events");
       ContainerTrackingEventMessage containerTrackingEventMessage = container.getEvents().get(0);
       assertThat(containerTrackingEventMessage).isNotNull().hasFieldOrProperty("eventClassifierCode")
               .extracting("eventClassifierCode").isEqualTo("ACT");
       verify(statusEventCodeService, times(1)).getStatusEventCode("VD");

   }

   @Test
   public void testEstimatedEvents(){
       when(participantService.hasPremiumVisibility(123)).thenReturn(Boolean.FALSE);
       ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();

       ContainerTrackingEvent event1 = loadContainerTrackingEvent("E");
       event1.setCarrierId("1234");
       containerEventTableQueryResults.setContainerTrackingEventList(Lists.newArrayList(event1));

       when(containerEventTableDao.findByEquipmentId("12345")).thenReturn(containerEventTableQueryResults);
       StatusEventCode code = StatusEventCode.builder().classifier("EST").build();
       when(statusEventCodeService.getStatusEventCode("E")).thenReturn(Optional.of(code));
       ContainerType  containerType = ContainerType.builder().typeCategory("THU1").typeCode("E").id(103).build();
       when(containerTypeService.getContainerGroupType("ABC")).thenReturn(Optional.of(containerType));

       List<Container> containerList = containerTrackingService.searchContainerEventsByEquipmentId("12345",123);
       assertThat(containerList).isNotNull().isNotEmpty();
       Container container = containerList.get(0);
       assertThat(container).isNotNull().hasFieldOrProperty("events");
       ContainerTrackingEventMessage containerTrackingEventMessage = container.getEvents().get(0);
       assertThat(containerTrackingEventMessage).isNotNull().hasFieldOrProperty("eventClassifierCode")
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

    private ContainerEvent loadContainerEvent(String eventStatusCode, String carrierId, String date, String location, String locationCode, String equipmentId){
        ContainerEvent  event = new ContainerEvent();
        ContainerEventSubmission submittedEvent = new ContainerEventSubmission();
        submittedEvent.setEventDateTime(Date.builder().dateValue(date).dateFormat(DateFormat.CCYYMMDD).build());
        submittedEvent.setEquipmentDetails(EquipmentDetail.builder().emptyIndicatorCode(EmptyIndicatorCode.Empty).equipmentReference("123").build());
        ContainerEventEnrichedProperties enrichedAttributes = new ContainerEventEnrichedProperties();
        enrichedAttributes.setCarrierNetworkParticipant(NetworkParticipant.builder().inttraCompanyId(carrierId).build());
        enrichedAttributes.setIsoContainerType(ContainerType.builder().typeCode("45G0").build());
        enrichedAttributes.setStatusEventCode(StatusEventCode.builder().eventCode(eventStatusCode).build());
        enrichedAttributes.setEventLocationGeography(Geography.builder().locationName(location).unLocode(locationCode).build());
        event.setContainerEventSubmission(submittedEvent);
        event.setEnrichedProperties(enrichedAttributes);
        event.setEquipmentIdentifier(equipmentId);
        event.setBookingNumber("THU1");
        event.setBillOfLading("BL1");
        event.setBkInttraReferenceNumber("123");
        event.setCreatedDate(OffsetDateTime.now(Clock.systemUTC()));
        return event;
    }

    @Test
    public void testEnrichAndGroupingEvents() {
        when(participantService.hasPremiumVisibility(123)).thenReturn(Boolean.FALSE);
        List<ContainerEvent> events = new ArrayList<>();
        events.add(loadContainerEvent("AJ","802435","20240501","Chennai","INMAA","EQUIP1"));
        events.add(loadContainerEvent("AJ","802434","20240501","Chennai","INMAA","EQUIP1"));
        events.add(loadContainerEvent("AL","802434","20240502","Cochin","INCOK","EQUIP1"));
        events.add(loadContainerEvent("AM","802435","20240402","Mumbai","INMUM","EQUIP2"));
        events.add(loadContainerEvent("AN","802434","20240503","New York","USNYC","EQUIP2"));
        events.add(loadContainerEvent("AO","802435","20240422","Newark","USNWR","EQUIP1"));
        events.add(loadContainerEvent("AP","802434","20240515","Singapore","SGSIN","EQUIP1"));

        ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();
        containerEventTableQueryResults.setContainerEventList(events);
        when(containerEventTableDao.findByBookingNumber("12345")).thenReturn(containerEventTableQueryResults);
        List<Container> containers = containerTrackingService.searchContainerEventsByBookingNumber("12345",123);
        assertThat(containers).isNotNull().hasSize(4);
        Container container = containers.get(0);
        assertThat(container).isNotNull()
                .extracting("carrierId","bookingNumber","equipmentId","latestStatusLocationCode","latestStatusDate")
                .containsExactly("802434","THU1","EQUIP1","SGSIN",Date.builder().dateFormat(DateFormat.CCYYMMDD).dateValue("20240515").build());
        List<ContainerTrackingEventMessage> containerTrackingEventMessages = container.getEvents();
        assertThat(containerTrackingEventMessages).hasSize(3).extracting("carrierId").containsOnly("802434");
        assertThat(containerTrackingEventMessages).extracting("statusCode").contains("AJ");

        container = containers.get(1);
        assertThat(container).isNotNull()
                .extracting("carrierId","bookingNumber","equipmentId","latestStatusLocationCode","latestStatusDate")
                .containsExactly("802434","THU1","EQUIP2","USNYC",Date.builder().dateFormat(DateFormat.CCYYMMDD).dateValue("20240503").build());
        containerTrackingEventMessages = container.getEvents();
        assertThat(containerTrackingEventMessages).hasSize(1).extracting("carrierId").containsOnly("802434");

        container = containers.get(2);
        assertThat(container).isNotNull()
                .extracting("carrierId","bookingNumber","equipmentId","latestStatusLocationCode","latestStatusDate")
                .containsExactly("802435","THU1","EQUIP1","INMAA",Date.builder().dateFormat(DateFormat.CCYYMMDD).dateValue("20240501").build());
        containerTrackingEventMessages = container.getEvents();
        assertThat(containerTrackingEventMessages).hasSize(2).extracting("carrierId").containsOnly("802435");
        assertThat(containerTrackingEventMessages).extracting("statusCode").contains("AJ");

        container = containers.get(3);
        assertThat(container).isNotNull()
                .extracting("carrierId","bookingNumber","equipmentId","latestStatusLocationCode","latestStatusDate")
                .containsExactly("802435","THU1","EQUIP2","INMUM",Date.builder().dateFormat(DateFormat.CCYYMMDD).dateValue("20240402").build());
        containerTrackingEventMessages = container.getEvents();
        assertThat(containerTrackingEventMessages).hasSize(1).extracting("carrierId").containsOnly("802435");
    }
}