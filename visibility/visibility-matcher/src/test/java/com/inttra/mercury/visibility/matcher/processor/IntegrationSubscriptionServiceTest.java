package com.inttra.mercury.visibility.matcher.processor;


import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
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
        Set<String> companyIds = Collections.emptySet();
        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(companyIds);
        assertTrue(result.isEmpty());
    }

    @Test
    public void nullCompanyIdSet() {
        Set<String> companyIds = null;
        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(companyIds);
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
        IntegrationProfileFormat ipf1 = new IntegrationProfileFormat();
        ipf1.setIntegrationProfileId(1);
        ipf1.setFormatId(1);
        ipf1.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        Format format = new Format();
        format.setDirectionCode(IntegrationSubscriptionService.OUTBOUND_FORMAT_DIRECTION);
        new Expectations() {{
            subscriptionService.getSubscriptionsByCompanyId(anyString);
            result = subscriptions;
            integrationProfileFormatService.getIntegrationProfileFormat("1");
            result = ipf1;
            formatService.getFormat(String.valueOf(1));
            result = format;
        }};

        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(Set.of("id"));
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
            subscriptionService.getSubscriptionsByCompanyId(anyString);
            result = subscriptions;
        }};

        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(Set.of("id"));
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
            subscriptionService.getSubscriptionsByCompanyId(anyString);
            result = subscriptions;
        }};

        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(Set.of("id"));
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
            subscriptionService.getSubscriptionsByCompanyId(anyString);
            result = subscriptions;
        }};

        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(Set.of("id"));
        assertEquals(0, result.size());
    }

    @Test
    public void findSubscriptionByGlobalId() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(1);
        networkParticipant.setGlobalId("1");
        networkParticipant.setGlobalParentId(2);
        NetworkParticipant parent = new NetworkParticipant();
        parent.setId(2);

        List<Subscription> subscriptions = List.of(
                Subscription
                        .builder()
                        .activeFlag(true)
                        .actions(List.of(
                                Action
                                        .builder()
                                        .refId("1")
                                        .actionType(ActionType.EDI)
                                        .build()))
                        .build());

        IntegrationProfileFormat ipf1 = new IntegrationProfileFormat();
        ipf1.setIntegrationProfileId(1);
        ipf1.setFormatId(1);
        ipf1.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        Format format = new Format();
        format.setDirectionCode(IntegrationSubscriptionService.OUTBOUND_FORMAT_DIRECTION);
        new Expectations() {{
            subscriptionService.getSubscriptionsByCompanyId(anyString);
            returns(Collections.emptyList(), subscriptions);
            networkParticipantService.getByInttraCompanyId(anyString);
            result = Optional.of(networkParticipant);
            networkParticipantService.getById(anyInt);
            result = Optional.of(parent);
            integrationProfileFormatService.getIntegrationProfileFormat("1");
            result = ipf1;
            formatService.getFormat(String.valueOf(1));
            result = format;
        }};

        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(Set.of("id"));
        assertEquals(1, result.size());
    }

    @Test
    public void noSubscriptionsFound() {
        NetworkParticipant participant = new NetworkParticipant();
        new Expectations() {{
            subscriptionService.getSubscriptionsByCompanyId(anyString);
            result = Collections.emptyList();
            networkParticipantService.getByInttraCompanyId(anyString);
            result = participant;
        }};

        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(Set.of("id"));
        assertEquals(0, result.size());
    }

    @Test
    public void subscriptionMap() {
        Set<Subscription> subscriptions = Set.of(
                Subscription
                        .builder()
                        .activeFlag(true)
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
                        .activeFlag(true)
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
                        .activeFlag(true)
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
        IntegrationProfileFormat ipf1 = new IntegrationProfileFormat();
        ipf1.setIntegrationProfileId(1);
        ipf1.setFormatId(1);
        ipf1.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        IntegrationProfileFormat ipf2 = new IntegrationProfileFormat();
        ipf2.setIntegrationProfileId(2);
        ipf2.setFormatId(1);
        ipf2.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        IntegrationProfileFormat ipf3 = new IntegrationProfileFormat();
        ipf3.setIntegrationProfileId(3);
        ipf3.setFormatId(1);
        ipf3.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        IntegrationProfileFormat ipf4 = new IntegrationProfileFormat();
        ipf4.setIntegrationProfileId(4);
        ipf4.setFormatId(1);
        ipf4.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        new Expectations() {{
            integrationProfileFormatService.getIntegrationProfileFormat("1");
            result = ipf1;
            integrationProfileFormatService.getIntegrationProfileFormat("2");
            result = ipf2;
            integrationProfileFormatService.getIntegrationProfileFormat("3");
            result = ipf3;
            integrationProfileFormatService.getIntegrationProfileFormat("4");
            result = ipf4;
        }};

        Map<IntegrationProfileFormat, Subscription> result = integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat(subscriptions);
        assertEquals(4, result.size());
        assertTrue(result.containsKey(ipf1));
        assertTrue(result.containsKey(ipf2));
        assertTrue(result.containsKey(ipf3));
        assertTrue(result.containsKey(ipf4));
    }

    @Test
    public void findSubscriptionInvalidFormat() {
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
        IntegrationProfileFormat ipf1 = new IntegrationProfileFormat();
        ipf1.setIntegrationProfileId(1);
        ipf1.setFormatId(1);
        ipf1.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        Format format = new Format();
        format.setDirectionCode("inbound");
        new Expectations() {{
            subscriptionService.getSubscriptionsByCompanyId(anyString);
            result = subscriptions;
            integrationProfileFormatService.getIntegrationProfileFormat("1");
            result = ipf1;
            formatService.getFormat(String.valueOf(1));
            result = format;
        }};

        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(Set.of("id"));
        assertEquals(0, result.size());
    }

    @Test
    public void findSubscriptionOneInvalidFormatOneValidFormat() {
        List<Subscription> subscriptions = List.of(
                Subscription
                        .builder()
                        .activeFlag(Boolean.TRUE)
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
                                        .build())
                        )
                        .build());
        IntegrationProfileFormat ipf1 = new IntegrationProfileFormat();
        ipf1.setIntegrationProfileId(1);
        ipf1.setFormatId(1);
        ipf1.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));

        IntegrationProfileFormat ipf2 = new IntegrationProfileFormat();
        ipf2.setIntegrationProfileId(2);
        ipf2.setFormatId(2);
        ipf2.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        Format format1 = new Format();
        format1.setDirectionCode(IntegrationSubscriptionService.OUTBOUND_FORMAT_DIRECTION);

        Format format2 = new Format();
        format2.setDirectionCode("inbound");
        assertEquals(2, subscriptions.get(0).getEDIActions().size());
        new Expectations() {{
            subscriptionService.getSubscriptionsByCompanyId(anyString);
            result = subscriptions;
            integrationProfileFormatService.getIntegrationProfileFormat("1");
            result = ipf1;
            formatService.getFormat(String.valueOf(1));
            result = format1;
            integrationProfileFormatService.getIntegrationProfileFormat("2");
            result = ipf2;
            formatService.getFormat(String.valueOf(2));
            result = format2;
        }};

        Set<Subscription> result = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(Set.of("id"));
        assertEquals(1, result.size());
        assertEquals(1, result.iterator().next().getEDIActions().size());
    }
}