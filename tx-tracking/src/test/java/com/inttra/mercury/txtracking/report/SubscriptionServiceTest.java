package com.inttra.mercury.txtracking.report;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.condition.Condition;
import com.inttra.mercury.condition.ConditionOperator;
import com.inttra.mercury.txtracking.model.Subscription;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SubscriptionServiceTest {

    @Mock
    private NetworkServiceClient client;

    @Mock
    private ServiceDefinition serviceDefinition;

    private SubscriptionService subscriptionService;

    private static final String BASE_URI = "http://localhost:8080/api";
    private static final String MODULE_TYPE = "TxReport";

    @Before
    public void setUp() {
        when(serviceDefinition.getUri()).thenReturn(BASE_URI);
        subscriptionService = new SubscriptionService(serviceDefinition, client);
    }

    // ==================== getSubscriptions(Integer) Tests ====================

    @Test
    public void testGetSubscriptions_withInttraCompanyId() {
        // given
        Integer companyId = 12345;
        List<Subscription> expectedSubscriptions = createMockSubscriptions();
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/" + companyId.toString();

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedSubscriptions));

        // when
        List<Subscription> result = subscriptionService.getSubscriptions(companyId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedSubscriptions);
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    public void testGetSubscriptions_withNullCompanyId() {
        // given
        List<Subscription> expectedSubscriptions = createMockSubscriptions();
        String expectedUri = BASE_URI + "/" + MODULE_TYPE;

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedSubscriptions));

        // when
        List<Subscription> result = subscriptionService.getSubscriptions(null);

        // then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedSubscriptions);
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    public void testGetSubscriptions_withEmptyResult() {
        // given
        Integer companyId = 12345;
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/" + companyId.toString();

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        // when
        List<Subscription> result = subscriptionService.getSubscriptions(companyId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetSubscriptions_withClientReturningEmptyList() {
        // given
        Integer companyId = 12345;
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/" + companyId.toString();

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        // when
        List<Subscription> result = subscriptionService.getSubscriptions(companyId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetSubscriptions_withZeroCompanyId() {
        // given
        Integer companyId = 0;
        List<Subscription> expectedSubscriptions = createMockSubscriptions();
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/0";

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedSubscriptions));

        // when
        List<Subscription> result = subscriptionService.getSubscriptions(companyId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    public void testGetSubscriptions_withNegativeCompanyId() {
        // given
        Integer companyId = -100;
        List<Subscription> expectedSubscriptions = createMockSubscriptions();
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/-100";

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedSubscriptions));

        // when
        List<Subscription> result = subscriptionService.getSubscriptions(companyId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    // ==================== getSubscriptions() No-arg Tests ====================

    @Test
    public void testGetSubscriptions_noArgs() {
        // given
        List<Subscription> expectedSubscriptions = createMockSubscriptions();
        String expectedUri = BASE_URI + "/" + MODULE_TYPE;

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedSubscriptions));

        // when
        List<Subscription> result = subscriptionService.getSubscriptions();

        // then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedSubscriptions);
    }

    @Test
    public void testGetSubscriptions_noArgs_emptyResult() {
        // given
        String expectedUri = BASE_URI + "/" + MODULE_TYPE;

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        // when
        List<Subscription> result = subscriptionService.getSubscriptions();

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    // ==================== getReports Tests ====================

    @Test
    public void testGetReports_withEmptySubscriptionList() {
        // given
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/-100";

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        // when
        List<Subscription> result = subscriptionService.getReports();

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetReports_callsGetSubscriptionsWithMinus100() {
        // given - return empty list to avoid ConditionEvaluator NPE
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/-100";

        ArgumentCaptor<String> uriCaptor = ArgumentCaptor.forClass(String.class);

        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        // when
        subscriptionService.getReports();

        // then
        verify(client).get(uriCaptor.capture(), any(MultivaluedHashMap.class), any(GenericType.class));
        assertThat(uriCaptor.getValue()).isEqualTo(expectedUri);
    }


    // ==================== URI Construction Tests ====================

    @Test
    public void testUriConstruction_withSpecialCharactersInBaseUri() {
        // given
        String specialUri = "http://localhost:8080/api/v2";
        when(serviceDefinition.getUri()).thenReturn(specialUri);
        SubscriptionService service = new SubscriptionService(serviceDefinition, client);

        Integer companyId = 999;
        String expectedUri = specialUri + "/" + MODULE_TYPE + "/" + companyId.toString();

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        // when
        service.getSubscriptions(companyId);

        // then
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    public void testUriConstruction_withTrailingSlashInBaseUri() {
        // given
        String uriWithSlash = "http://localhost:8080/api/";
        when(serviceDefinition.getUri()).thenReturn(uriWithSlash);
        SubscriptionService service = new SubscriptionService(serviceDefinition, client);

        Integer companyId = 123;
        // Note: Will create double slash in URI - this is the actual behavior
        String expectedUri = uriWithSlash + "/" + MODULE_TYPE + "/" + companyId.toString();

        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        // when
        service.getSubscriptions(companyId);

        // then
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    // ==================== Constants Tests ====================

    @Test
    public void testConstants() {
        // Verify constants are correctly defined
        assertThat(SubscriptionService.REPORT_NAME_ACTION_PARAM).isEqualTo("report_name");
        assertThat(SubscriptionService.INDEX_ACTION_PARAM).isEqualTo("index");
        assertThat(SubscriptionService.TYPE_PARAM).isEqualTo("type");
    }

    // ==================== Helper Methods ====================

    private List<Subscription> createMockSubscriptions() {
        List<Subscription> subscriptions = new ArrayList<>();

        Subscription sub1 = Subscription.builder()
                .hashKey("hash1")
                .inttraCompanyId(123)
                .moduleType("TxReport")
                .name("Subscription1")
                .build();

        Subscription sub2 = Subscription.builder()
                .hashKey("hash2")
                .inttraCompanyId(456)
                .moduleType("TxReport")
                .name("Subscription2")
                .build();

        subscriptions.add(sub1);
        subscriptions.add(sub2);

        return subscriptions;
    }

    private List<Subscription> createSubscriptionsWithConditions() {
        List<Subscription> subscriptions = new ArrayList<>();

        List<Condition> conditions = new ArrayList<>();
        Condition condition = new Condition();
        conditions.add(condition);

        Subscription sub1 = Subscription.builder()
                .hashKey("hash1")
                .inttraCompanyId(123)
                .moduleType("TxReport")
                .name("Report1")
                .conditions(conditions)
                .conditionOperator(ConditionOperator.AND)
                .build();

        subscriptions.add(sub1);
        return subscriptions;
    }

    private List<Subscription> createSubscriptionsWithNonMatchingConditions() {
        List<Subscription> subscriptions = new ArrayList<>();

        List<Condition> conditions = new ArrayList<>();
        Condition condition = new Condition();
        // Set properties that won't match the evaluation criteria
        conditions.add(condition);

        Subscription sub1 = Subscription.builder()
                .hashKey("hash1")
                .inttraCompanyId(999)
                .moduleType("TxReport")
                .name("NonMatchingReport")
                .conditions(conditions)
                .conditionOperator(ConditionOperator.OR)
                .build();

        subscriptions.add(sub1);
        return subscriptions;
    }
}

