package com.inttra.mercury.visibility.outbound.processor;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutboundMetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselCoordinates;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselDetail;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.outbound.TestUtil;
import com.inttra.mercury.visibility.outbound.processor.model.VisibilityOutboundContractWrapper;
import com.inttra.mercury.visibility.outbound.processor.model.VisibilityOutboundTransformerDTO;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.visibility.outbound.processor.OutboundEnrichmentUtil.DEFAULT_VOYAGE_NUMBER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OutboundEnrichmentUtilTest {

    @Test
    void testEnrichForAWSOutbound_withEmptyEventList() {
        ParticipantService mockParticipantService = mock(ParticipantService.class);
        GeographyResolutionService mockGeographyResolutionService = mock(GeographyResolutionService.class);
        OutboundEnrichmentUtil util = new OutboundEnrichmentUtil(mockParticipantService, mockGeographyResolutionService);

        List<ContainerEventOutboundMetaData> events = List.of();

        util.enrichForTransformerOutbound(events);

        verifyNoInteractions(mockParticipantService, mockGeographyResolutionService);
    }

    @Test
    void testEnrichForAWSOutbound_withNullEventList() {
        ParticipantService mockParticipantService = mock(ParticipantService.class);
        GeographyResolutionService mockGeographyResolutionService = mock(GeographyResolutionService.class);
        OutboundEnrichmentUtil util = new OutboundEnrichmentUtil(mockParticipantService, mockGeographyResolutionService);

        util.enrichForTransformerOutbound(null);

        verifyNoInteractions(mockParticipantService, mockGeographyResolutionService);
    }

    @Test
    void testEnrichForAWSOutbound_withValidEventList() {
        ParticipantService mockParticipantService = mock(ParticipantService.class);
        GeographyResolutionService mockGeographyResolutionService = mock(GeographyResolutionService.class);
        OutboundEnrichmentUtil util = new OutboundEnrichmentUtil(mockParticipantService, mockGeographyResolutionService);

        ContainerEventOutbound outboundEvent = TestUtil.createContainerEventOutbound();
        ContainerEvent inboundEvent = TestUtil.createContainerEvent();
        ContainerEventOutboundMetaData metaData = ContainerEventOutboundMetaData.builder()
                .outboundEvent(outboundEvent)
                .inboundEvent(inboundEvent)
                .build();

        List<ContainerEventOutboundMetaData> events = List.of(metaData);

        VisibilityOutboundContractWrapper wrapper = util.enrichForTransformerOutbound(events);
        VisibilityOutboundTransformerDTO dto = wrapper.getContract().getEvents().get(0);
        assertThat(dto.getEventDateTime()).isNotNull();
        assertThat(dto.getStatusEventCode()).isNotNull();
        assertThat(dto.getComments()).isNotNull();
        assertThat(dto.getCarrierNetworkParticipant()).isNotNull();
    }

    @Test
    void testEnrichForAWSOutbound_withReferencesAndCarrierParticipant() {
        ParticipantService mockParticipantService = mock(ParticipantService.class);
        GeographyResolutionService mockGeographyResolutionService = mock(GeographyResolutionService.class);
        OutboundEnrichmentUtil util = new OutboundEnrichmentUtil(mockParticipantService, mockGeographyResolutionService);

        ContainerEventOutbound outboundEvent = TestUtil.createContainerEventOutbound();
        ContainerEvent inboundEvent = TestUtil.createContainerEvent();
        ContainerEventOutboundMetaData metaData = ContainerEventOutboundMetaData.builder()
                .outboundEvent(outboundEvent)
                .inboundEvent(inboundEvent)
                .build();

        when(mockParticipantService.getByInttraCompanyId(anyString())).thenReturn(Optional.empty());

        List<ContainerEventOutboundMetaData> events = List.of(metaData);

        util.enrichForTransformerOutbound(events);

        verify(mockParticipantService, times(3)).getByInttraCompanyId(anyString());
    }

    @Test
    void testEnrichForAWSOutbound_withLocationEnrichment() {
        ParticipantService mockParticipantService = mock(ParticipantService.class);
        GeographyResolutionService mockGeographyResolutionService = mock(GeographyResolutionService.class);
        OutboundEnrichmentUtil util = new OutboundEnrichmentUtil(mockParticipantService, mockGeographyResolutionService);

        ContainerEventOutbound outboundEvent = TestUtil.createContainerEventOutbound();
        ContainerEvent inboundEvent = TestUtil.createContainerEvent();
        ContainerEventOutboundMetaData metaData = ContainerEventOutboundMetaData.builder()
                .outboundEvent(outboundEvent)
                .inboundEvent(inboundEvent)
                .build();

        when(mockParticipantService.getByInttraCompanyId(anyString())).thenReturn(Optional.of(NetworkParticipant.builder().scacCode("CA20").inttraCompanyId("1234").build()));
        when(mockGeographyResolutionService.getAliasByUnlocCodeAndOwner(anyString(), anyInt())).thenReturn(Optional.of(Alias.builder().alias("alias").ownerId(123).prime(true).build()));

        List<ContainerEventOutboundMetaData> events = List.of(metaData);

        VisibilityOutboundContractWrapper wrapper = util.enrichForTransformerOutbound(events);
        VisibilityOutboundTransformerDTO dto = wrapper.getContract().getEvents().get(0);

        assertThat(dto.getEventLocationGeography()).isNotNull();
        verify(mockGeographyResolutionService, times(2)).getAliasByUnlocCodeAndOwner(anyString(), anyInt());
    }

    @Test
    void testEnrichForAWSOutbound_withTransportationLocation() {
        ParticipantService mockParticipantService = mock(ParticipantService.class);
        GeographyResolutionService mockGeographyResolutionService = mock(GeographyResolutionService.class);
        OutboundEnrichmentUtil util = new OutboundEnrichmentUtil(mockParticipantService, mockGeographyResolutionService);

        ContainerEventOutbound outboundEvent = TestUtil.createContainerEventOutbound();
        ContainerEvent inboundEvent = TestUtil.createContainerEvent();
        inboundEvent.getContainerEventSubmission().getTransportationDetails().getVesselDetails().setLastKnownCoordinates(VesselCoordinates.builder().latitude("123").longitude("456").build());
        ContainerEventOutboundMetaData metaData = ContainerEventOutboundMetaData.builder()
                .outboundEvent(outboundEvent)
                .inboundEvent(inboundEvent)
                .build();

        List<ContainerEventOutboundMetaData> events = List.of(metaData);

        VisibilityOutboundContractWrapper wrapper = util.enrichForTransformerOutbound(events);
        VisibilityOutboundTransformerDTO dto = wrapper.getContract().getEvents().get(0);

        assertThat(dto.getTransportationDetails()).isNotNull();
        assertThat(dto.getTransportationDetails().getVesselDetails().getLastKnownCoordinates()).isNotNull();
        assertThat(dto.getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLatitude()).isEqualTo("123");
        assertThat(dto.getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLongitude()).isEqualTo("456");
        verifyNoInteractions(mockGeographyResolutionService);
    }

    @Test
    void testReferences() {
        ContainerEvent containerEvent = TestUtil.loadEvent();
        ParticipantService mockParticipantService = mock(ParticipantService.class);
        GeographyResolutionService mockGeographyResolutionService = mock(GeographyResolutionService.class);
        OutboundEnrichmentUtil util = new OutboundEnrichmentUtil(mockParticipantService, mockGeographyResolutionService);
        ContainerEventOutbound outboundEvent = TestUtil.createContainerEventOutbound();

        List<ContainerEventOutboundMetaData> events = new ArrayList<>();
        ContainerEventOutboundMetaData metaData = ContainerEventOutboundMetaData.builder()
                .outboundEvent(outboundEvent)
                .inboundEvent(containerEvent)
                .build();
        events.add(metaData);
        VisibilityOutboundContractWrapper wrapper = util.enrichForTransformerOutbound(events);
        assertThat(wrapper).isNotNull()
                .extracting("contract").isNotNull()
                .extracting("events").asList().first().satisfies(event -> {
                    assertThat(event).extracting("references").asList().hasSize(9);
                    assertThat(event).extracting("additionalReferences").asList().hasSize(21);
                });

    }

    @Test
    void testEmptyTransportation() {
        ContainerEvent containerEvent = TestUtil.loadEvent();
        containerEvent.getContainerEventSubmission().getTransportationDetails().setVoyageNumber(null);
        containerEvent.getContainerEventSubmission().getTransportationDetails().setTransportationLocations(null);
        VesselDetail vesselDetail = VesselDetail.builder().vesselOperator("CA20").build();
        containerEvent.getContainerEventSubmission().getTransportationDetails().setVesselDetails(vesselDetail);
        ParticipantService mockParticipantService = mock(ParticipantService.class);
        GeographyResolutionService mockGeographyResolutionService = mock(GeographyResolutionService.class);
        OutboundEnrichmentUtil util = new OutboundEnrichmentUtil(mockParticipantService, mockGeographyResolutionService);
        ContainerEventOutbound outboundEvent = TestUtil.createContainerEventOutbound();

        List<ContainerEventOutboundMetaData> events = new ArrayList<>();
        ContainerEventOutboundMetaData metaData = ContainerEventOutboundMetaData.builder()
                .outboundEvent(outboundEvent)
                .inboundEvent(containerEvent)
                .build();
        events.add(metaData);
        VisibilityOutboundContractWrapper wrapper = util.enrichForTransformerOutbound(events);
        assertThat(wrapper).isNotNull()
                .extracting("contract").isNotNull()
                .extracting("events").asList().first().satisfies(event -> {
                    assertThat(event).extracting("transportationDetails").isNotNull();
                    assertThat(event).extracting("transportationDetails.vesselDetails").isNotNull();
                    assertThat(event).extracting("transportationDetails.vesselDetails.vesselOperator").isEqualTo("CA20");
                    assertThat(event).extracting("transportationDetails.voyageNumber").isEqualTo(DEFAULT_VOYAGE_NUMBER);
                    assertThat(event).extracting("transportationDetails.transportationLocations").isNull();
                });

        containerEvent.getContainerEventSubmission().getTransportationDetails().setVoyageNumber("ASANGEL1205");
        vesselDetail = VesselDetail.builder().vesselName("PACIFICPRC").imoNumber("7248306").vesselOperator("CA20").build();
        containerEvent.getContainerEventSubmission().getTransportationDetails().setVesselDetails(vesselDetail);
        wrapper = util.enrichForTransformerOutbound(events);
        assertThat(wrapper).isNotNull()
                .extracting("contract").isNotNull()
                .extracting("events").asList().first().satisfies(event -> {
                    assertThat(event).extracting("transportationDetails").isNotNull();
                    assertThat(event).extracting("transportationDetails.vesselDetails").isNotNull();
                    assertThat(event).extracting("transportationDetails.vesselDetails.vesselOperator").isEqualTo("CA20");
                    assertThat(event).extracting("transportationDetails.vesselDetails.imoNumber").isEqualTo("7248306");
                    assertThat(event).extracting("transportationDetails.vesselDetails.vesselName").isEqualTo("PACIFICPRC");
                    assertThat(event).extracting("transportationDetails.voyageNumber").isEqualTo("ASANGEL1205");
                    assertThat(event).extracting("transportationDetails.transportationLocations").isNull();
                });
    }
}