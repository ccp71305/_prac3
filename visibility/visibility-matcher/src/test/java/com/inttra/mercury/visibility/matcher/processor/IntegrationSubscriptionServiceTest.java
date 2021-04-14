package com.inttra.mercury.visibility.matcher.processor;

import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class IntegrationSubscriptionServiceTest {
    @Mocked
    private NetworkParticipantService networkParticipantService;
    @Mocked
    private IntegrationProfileFormatService integrationProfileFormatService;
    @Mocked
    private SubscriptionService subscriptionService;
    @Mocked
    private FormatService formatService;

    IntegrationSubscriptionService integrationSubscriptionService;

    @Before
    public void setup() {
        integrationSubscriptionService = new IntegrationSubscriptionService(
                networkParticipantService,
                integrationProfileFormatService,
                subscriptionService,
                formatService);
    }

    @Test
    public void emptyCompanyIdSet() {
        Set<Subscription> result = integrationSubscriptionService.getSubscriptions(Collections.emptySet());
        assertTrue(result.isEmpty());
    }

    @Test
    public void nullCompanyIdSet() {
        Set<Subscription> result = integrationSubscriptionService.getSubscriptions(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void findSubscriptionByCompanyId() {
        List<Subscription> subscriptions = List.of(
                Subscription
                        .builder()
                        .activeFlag(Boolean.TRUE)
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("1")
                                        .actionType(ActionType.EDI)
                                        .build()))
                        .build());
        new Expectations() {{
            subscriptionService.getSubscriptions(anyString);
            result = subscriptions;
        }};

        Set<Subscription> result = integrationSubscriptionService.getSubscriptions(Set.of("id"));
        assertEquals(1, result.size());
    }

    @Test
    public void findSubscriptionByCompanyIdInactive() {
        List<Subscription> subscriptions = List.of(
                Subscription
                        .builder()
                        .activeFlag(Boolean.FALSE)
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("1")
                                        .actionType(ActionType.EDI)
                                        .build()))
                        .build());
        new Expectations() {{
            subscriptionService.getSubscriptions(anyString);
            result = subscriptions;
        }};

        Set<Subscription> result = integrationSubscriptionService.getSubscriptions(Set.of("id"));
        assertEquals(0, result.size());
    }

    @Test
    public void findSubscriptionByCompanyIdNonEdi() {
        List<Subscription> subscriptions = List.of(
                Subscription
                        .builder()
                        .activeFlag(Boolean.TRUE)
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("1")
                                        .actionType(ActionType.EMAIL)
                                        .build()))
                        .build());
        new Expectations() {{
            subscriptionService.getSubscriptions(anyString);
            result = subscriptions;
        }};

        Set<Subscription> result = integrationSubscriptionService.getSubscriptions(Set.of("id"));
        assertEquals(0, result.size());
    }

    @Test
    public void findSubscriptionByCompanyIdMissingActiveFlag() {
        List<Subscription> subscriptions = List.of(
                Subscription
                        .builder()
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("1")
                                        .actionType(ActionType.EDI)
                                        .build()))
                        .build());
        new Expectations() {{
            subscriptionService.getSubscriptions(anyString);
            result = subscriptions;
        }};

        Set<Subscription> result = integrationSubscriptionService.getSubscriptions(Set.of("id"));
        assertEquals(1, result.size());
    }

    @Test
    public void findSubscriptionByGlobalId() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setGlobalId("1");
        NetworkParticipant parent = new NetworkParticipant();
        networkParticipant.setInttraCompanyId("2");

        List<Subscription> subscriptions = List.of(
                Subscription
                        .builder()
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("1")
                                        .actionType(ActionType.EDI)
                                        .build()))
                        .build());
        new Expectations() {{
            subscriptionService.getSubscriptions(anyString);
            returns(Collections.emptyList(), subscriptions);
            networkParticipantService.getByInttraCompanyId(anyString);
            result = Optional.of(networkParticipant);
            networkParticipantService.getByGlobalId(anyString);
            result = Optional.of(parent);
        }};

        Set<Subscription> result = integrationSubscriptionService.getSubscriptions(Set.of("id"));
        assertEquals(1, result.size());
    }

    @Test
    public void noSubscriptionsFound() {
        NetworkParticipant participant = new NetworkParticipant();
        new Expectations() {{
            subscriptionService.getSubscriptions(anyString);
            result = Collections.emptyList();
            networkParticipantService.getByInttraCompanyId(anyString);
            result = participant;
        }};

        Set<Subscription> result = integrationSubscriptionService.getSubscriptions(Set.of("id"));
        assertEquals(0, result.size());
    }

    @Test
    public void subscriptionMap() {
        Set<Subscription> subscriptions = Set.of(
                Subscription
                        .builder()
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("1")
                                        .actionType(ActionType.EDI)
                                        .build(),
                                Action
                                        .builder()
                                        .refId("2")
                                        .actionType(ActionType.EDI)
                                        .build()))
                        .build(),
                Subscription
                        .builder()
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("1")
                                        .actionType(ActionType.EDI)
                                        .build(),
                                Action
                                        .builder()
                                        .refId("3")
                                        .actionType(ActionType.EDI)
                                        .build()))
                        .build(),
                Subscription
                        .builder()
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("2")
                                        .actionType(ActionType.EDI)
                                        .build(),
                                Action
                                        .builder()
                                        .refId("4")
                                        .actionType(ActionType.EDI)
                                        .build()))
                        .build()
        );


        Map<String, Subscription> result = integrationSubscriptionService.getSubscriptionsPerIntegrationProfile(subscriptions);
        assertEquals(4, result.size());
        assertTrue(result.containsKey("1"));
        assertTrue(result.containsKey("2"));
        assertTrue(result.containsKey("3"));
        assertTrue(result.containsKey("4"));
    }

    @Test
    public void ipfNotFound() {
        String ipfId = "1";
        new Expectations() {{
            integrationProfileFormatService.getIntegrationProfileFormat(ipfId);
            result = null;
        }};

        GISOutboundDetails result = integrationSubscriptionService.getGisOutboundDetails(ipfId);
        assertNull(result);
    }

    @Test
    public void formatNotFound() {
        String ipfId = "1";
        String formatId = "1";
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setFormatId(Integer.parseInt(formatId));

        Format format = null;
        new Expectations() {{
            integrationProfileFormatService.getIntegrationProfileFormat(ipfId);
            result = ipf;
            formatService.getFormat(formatId);
            result = format;
        }};

        GISOutboundDetails result = integrationSubscriptionService.getGisOutboundDetails(ipfId);
        assertNull(result);
    }

    @Test
    public void validGisOutbound() {
        String ipfId = "1";
        String formatId = "1";
        IntegrationProfileFormatAttribute ediAttr = new IntegrationProfileFormatAttribute();
        ediAttr.setCode("receiverEDIId");
        ediAttr.setValue("edi");

        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setFormatId(Integer.parseInt(formatId));
        ipf.setIntegrationProfileFormatAttributes(List.of(ediAttr));

        String formatCode = "IFTSTA";
        Format format = new Format();
        format.setFormat(formatCode);
        new Expectations() {{
            integrationProfileFormatService.getIntegrationProfileFormat(ipfId);
            result = ipf;
            formatService.getFormat(formatId);
            result = format;
        }};

        GISOutboundDetails result = integrationSubscriptionService.getGisOutboundDetails(ipfId);
        assertEquals(StatusEventFormat.EDIFACT, result.getOutboundFormat());
        assertEquals(ediAttr.getValue(), result.getReceiverEDIId());
    }
}
