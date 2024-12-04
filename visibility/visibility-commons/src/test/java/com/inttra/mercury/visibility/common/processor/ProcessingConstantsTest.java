package com.inttra.mercury.visibility.common.processor;

import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ProcessingConstantsTest {

    private static ContainerEventSubmission populateContainerEventSubmission() {
        ContainerEventSubmission submission = new ContainerEventSubmission();
        submission.setCarrierScac("CA20");
        Set<Reference> references = new HashSet<>();
        references.add(Reference.builder().referenceType(ReferenceType.CarrierBookingReference).referenceValue("ocbn").build());
        references.add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("blNum").build());
        submission.setReferences(references);
        submission.setEventTypeCode("AE");
        submission.setEventDateTime(Date.builder().dateFormat(DateFormat.CCYYMMDD).dateValue("20241204").build());
        submission.setEventLocation(Location.builder().identifierType(LocationIdentifierType.UNLOC).identifierValue("INCOK").build());
        submission.setEquipmentDetails(EquipmentDetail.builder().equipmentReference("EQIP_REF").build());
        return submission;
    }

    @Test
    public void ceOutboundWithCompositeSortKey() {
        ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
        containerEventOutbound.setIntegrationProfileFormatId("102");
        containerEventOutbound.setSortKey("1626983632681_e20287b5-d848-46d9-af55-600d25094237");
        containerEventOutbound.setIntegrationProfileFormatId("102");
        containerEventOutbound.setInboundContainerEventId("inboundId");
        containerEventOutbound.setSubscription(Subscription.builder().hashKey("key").inttraCompanyId(802435).build());
        containerEventOutbound.setGisOutboundDetails(GISOutboundDetails.builder().receiverEDIId("CA2000").build());
        Map<String, String> result = ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound);
        System.out.println(result);
    }

    @Test
    public void ceOutboundWithoutCompositeSortKey() {
        ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
        containerEventOutbound.setIntegrationProfileFormatId("102");
        containerEventOutbound.setSortKey("1626983632681");
        containerEventOutbound.setIntegrationProfileFormatId("102");
        containerEventOutbound.setInboundContainerEventId("inboundId");
        Map<String, String> result = ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound);
        System.out.println(result);
    }

    @Test
    public void testBuildContainerEventSubmissionTokens() {
        ContainerEventSubmission submission = populateContainerEventSubmission();
        Map<String, String> result = ProcessingConstants.buildContainerEventSubmissionTokens(submission);
        assertThat(result)
                .isNotNull()
                .isNotEmpty()
                .containsKey(ProcessingConstants.CARRIER_BK_REF)
                .containsKey(ProcessingConstants.BILL_OF_LADING_REF)
                .containsKey(ProcessingConstants.STATUS_EVENT_CODE)
                .containsKey(ProcessingConstants.STATUS_EVENT_DATE)
                .containsKey(ProcessingConstants.STATUS_EVENT_LOCATION)
                .containsKey(ProcessingConstants.EQUIPMENT_IDENTIFIER);
    }

    @Test
    public void testBuildContainerEventTokens() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey("hashKey");
        containerEvent.setContainerEventSubmission(populateContainerEventSubmission());
        ContainerEventEnrichedProperties enrichedAttributes = new ContainerEventEnrichedProperties();
        enrichedAttributes.setCarrierNetworkParticipant(NetworkParticipant.builder().scacCode("CA20").build());
        enrichedAttributes.setEventLocationGeography(Geography.builder().unLocode("INCOK").build());
        containerEvent.setEnrichedProperties(enrichedAttributes);
        Map<String, String> tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
        assertThat(tokens)
                .isNotNull()
                .isNotEmpty()
                .containsKey(ProcessingConstants.CE_DYNAMO_ID)
                .containsKey(ProcessingConstants.SCAC)
                .containsKey(ProcessingConstants.STATUS_EVENT_LOCATION);
    }
}