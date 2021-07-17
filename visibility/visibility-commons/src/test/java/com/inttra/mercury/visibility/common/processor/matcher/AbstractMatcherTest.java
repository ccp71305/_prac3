package com.inttra.mercury.visibility.common.processor.matcher;

import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import jersey.repackaged.com.google.common.collect.Sets;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AbstractMatcherTest {

    @Mocked
    private SQSClient sqsClient;
    @Mocked
    private TransactionSearchService transactionSearchService;
    @Mocked
    private IntegrationSubscriptionService integrationSubscriptionService;
    @Mocked
    private RandomGenerator randomGenerator;
    @Mocked
    private ContainerEventDao containerEventDao;
    @Mocked
    private ContainerEventOutboundDao containerEventOutboundDao;
    @Mocked
    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    @Mocked
    private FormatService formatService;
    @Mocked
    private SQSConfig outboundSQS;
    @Mocked
    private EventLogHandler eventLogHandler;

    private String SNS_MESSAGE_BODY = "{\n" +
            "  \"Type\": \"Notification\",\n" +
            "  \"MessageId\": \"1e210eca-3ac7-5d88-acd4-56442c5efe8d\",\n" +
            "  \"TopicArn\": \"arn:aws:sns:us-east-1:081020446316:inttra_int_sns_pi_statusevents\",\n" +
            "  \"Message\": \"{\\\"eventID\\\":\\\"0b7290b3e21c34d20fd7cd91dde28784\\\",\\\"eventName\\\":\\\"INSERT\\\",\\\"eventVersion\\\":\\\"1.1\\\",\\\"eventSource\\\":\\\"aws:dynamodb\\\",\\\"awsRegion\\\":\\\"us-east-1\\\",\\\"dynamodb\\\":{\\\"approximateCreationDateTime\\\":1611928656000,\\\"keys\\\":{\\\"id\\\":{\\\"s\\\":\\\"a62ead6f-b8f4-4e7f-b4b1-93a173971bcd\\\",\\\"n\\\":null,\\\"b\\\":null,\\\"m\\\":null,\\\"l\\\":null,\\\"null\\\":null,\\\"bool\\\":null,\\\"ss\\\":null,\\\"ns\\\":null,\\\"bs\\\":null}},\\\"newImage\\\":null,\\\"oldImage\\\":null,\\\"sequenceNumber\\\":\\\"2674449100000000005460356065\\\",\\\"sizeBytes\\\":38,\\\"streamViewType\\\":\\\"KEYS_ONLY\\\"},\\\"userIdentity\\\":null,\\\"eventSourceARN\\\":\\\"arn:aws:dynamodb:us-east-1:081020446316:table/inttra_int_container_events/stream/2019-07-17T18:25:50.295\\\"}\",\n" +
            "  \"Timestamp\": \"2021-01-29T13:57:45.666Z\",\n" +
            "  \"SignatureVersion\": \"1\",\n" +
            "  \"Signature\": \"b1NY071IC5grW83EvCXgvmbuhBzSI3qr1FWiHgQ8ls9FvqjTRt1PFnTV8EtFpSSBtZuzurwpPMyYoVwIpktpYEfXCZMyOOahJjZrWrAQzoqZU2qyfy5SQl61DSTFFzkvHkBTH333t6ZhGyqJqR8gPVHxPnoK+ex6zPKna36LxRdw6FZoe+VpZ4ffrwsZFBwOkIRUeYuKuDIBVkPktlvEsWK1CdZa22zEIVY9MBR0Gq64WAh5NvqG4OfWL23RWSXFbxEOqKkOU7bj/wqIr3vX9+NevUWMjxsz3SqpAqvxa1s4eHxKOksBdjCZz4e1FtPLHiYNFRRbNwbcCfO56Mnubw==\",\n" +
            "  \"SigningCertURL\": \"https://sns.us-east-1.amazonaws.com/SimpleNotificationService-010a507c1833636cd94bdb98bd93083a.pem\",\n" +
            "  \"UnsubscribeURL\": \"https://sns.us-east-1.amazonaws.com/?Action=Unsubscribe&SubscriptionArn=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_pi_statusevents:af8ce1f1-e848-4272-a4b6-ce03538b5d13\"\n" +
            "}";

    public class TestAbstractMatcher extends AbstractMatcher {

        public TestAbstractMatcher() {
            super(AbstractMatcherTest.this.sqsClient,
                    AbstractMatcherTest.this.transactionSearchService,
                    AbstractMatcherTest.this.integrationSubscriptionService,
                    AbstractMatcherTest.this.randomGenerator,
                    AbstractMatcherTest.this.containerEventDao,
                    AbstractMatcherTest.this.containerEventOutboundDao,
                    AbstractMatcherTest.this.containerEventOutboundThresholdDao,
                    AbstractMatcherTest.this.formatService,
                    AbstractMatcherTest.this.outboundSQS,
                    AbstractMatcherTest.this.eventLogHandler);
        }
        protected String getMetadataComponentName() {
            return "name";
        }

    }

    private TestAbstractMatcher testAbstractMatcher;

    @Before
    public void setup() {
        testAbstractMatcher = new TestAbstractMatcher();
    }

    @Test
    public void nullDDBRecord() throws Exception {
        new Expectations() {{
            containerEventDao.findById(anyString);;
            result = null;
        }};
        ContainerEvent result = testAbstractMatcher.getContainerEvent("id");
        assertNull(result);
    }

    @Test
    public void emptyDDBRecord() throws Exception {
        new Expectations() {{
            containerEventDao.findById(anyString);;
            result = Collections.emptyList();
        }};
        ContainerEvent result = testAbstractMatcher.getContainerEvent("id");
        assertNull(result);
    }

    @Test
    public void nullRowDDBRecord() throws Exception {
        List<ContainerEvent> ceList = new ArrayList<>();
        ceList.add(null);
        new Expectations() {{
            containerEventDao.findById(anyString);;
            result = ceList;
        }};
        ContainerEvent result = testAbstractMatcher.getContainerEvent("id");
        assertNull(result);
    }

    @Test
    public void foundDDBRecord() throws Exception {
        List<ContainerEvent> ceList = new ArrayList<>();
        ceList.add(ContainerEvent.builder()
                .hashKey("1")
                .containerEventSubmission(ContainerEventSubmission.builder().build())
                .build());
        new Expectations() {{
            containerEventDao.findById(anyString);;
            result = ceList;
        }};
        ContainerEvent ce = testAbstractMatcher.getContainerEvent("id");
        assertEquals(ceList.get(0), ce);
    }

    @Test
    public void noMatchFound() throws Exception {
        ContainerEvent ce = ContainerEvent.builder().hashKey("1").build();
        new Expectations() {{
            transactionSearchService.findMatchingTransactions(ce);
            result = false;
        }};
        assertFalse(testAbstractMatcher.updateContainerEventWithMatchedTransactions(ce));
    }

    @Test
    public void matchFound() throws Exception {
        ContainerEvent ce = ContainerEvent
                .builder()
                .hashKey("1")
                .enrichedProperties( new ContainerEventEnrichedProperties())
                .build();
        new Expectations() {{
            transactionSearchService.findMatchingTransactions(ce);
            result = true;
        }};
        assertTrue(testAbstractMatcher.updateContainerEventWithMatchedTransactions(ce));
    }

    @Test
    public void foundNodSubscriptionsForMatchedRecipients() throws Exception {
        new Expectations() {{
            integrationSubscriptionService.getOutboundSubscriptions((Set<String>)any);
            result = Sets.newHashSet();
        }};

        Set<Subscription> result = testAbstractMatcher.getSubscriptionsForMatchedRecipients(Sets.newHashSet());
        assertTrue(result.isEmpty());
    }

    @Test
    public void foundNodSubscriptionsForRequestedRecipients() throws Exception {
        Set<Subscription> result = testAbstractMatcher.getSubscriptionsForMatchedRecipients(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void findSubscriptionsForMatchedRecipients() throws Exception {
        Set<Subscription> subscriptions = Set.of(new Subscription());
        new Expectations() {{
            integrationSubscriptionService.getOutboundSubscriptions((Set<String>)any);
            result = subscriptions;
        }};
        Set<String> matchedCompanyId = Set.of("i", "2");
        Set<Subscription> result = testAbstractMatcher.getSubscriptionsForMatchedRecipients(matchedCompanyId);
        assertEquals(result, subscriptions);
    }

    private ContainerEvent createContainerEvent(String id) {
        ContainerEvent containerEvent = new ContainerEvent();

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);

        ContainerEventEnrichedProperties containerEventEnrichedProperties = new ContainerEventEnrichedProperties();
        containerEventEnrichedProperties.setRecipientCompanyIds(Set.of("100"));
        containerEvent.setEnrichedProperties(containerEventEnrichedProperties);

        containerEvent.setHashKey(id);
        return containerEvent;
    }
}