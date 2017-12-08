package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;
import com.inttra.mercury.subscriptions.persistence.mapper.SubscriptionsMapper;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static junit.framework.TestCase.assertNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@Category(IntegrationTest.class)
public class SubscriptionsDaoTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(SubscriptionsMapper.class, TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.SUBSCRIPTIONS
    );
    private static SubscriptionsDao persistenceLayer;
    private static TestDataMapper testDataMapper;

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(SubscriptionsDao.class);
        testDataMapper = databaseRule.getInstance(TestDataMapper.class);
    }

    @Before
    public void setUp() {
        testDataMapper.insertSubscriptions();
        testDataMapper.insertActions();
    }

    @After
    public void tearDown() {
        testDataMapper.cleanupActions();
        testDataMapper.cleanupSubscriptions();
    }

    @Test
    public void shouldReturnNoSubscriptions() throws Exception {
        List<Subscription> subscriptions = persistenceLayer.find(new SubscriptionQuery(Collections.emptyList(), "someFakeCode"));
        assertEquals(0, subscriptions.size());
    }

    @Test
    public void shouldReturnAllSubscriptionsByEmptyCriteria() throws Exception {
        List<Subscription> subscriptions = persistenceLayer.find(new SubscriptionQuery(Collections.emptyList(), null));
        assertEquals(3, subscriptions.size());
    }

    @Test
    public void shouldReturnSubscriptionsByParticipantId() {
        final int expectedParticipant = 1;
        List<Subscription> subscriptions = persistenceLayer.find(new SubscriptionQuery(Arrays.asList(expectedParticipant), null));
        subscriptions.forEach(s -> assertEquals(expectedParticipant, s.getParticipantId()));
    }

    @Test
    public void shouldReturnSubscriptionsByMultipleParticipants() {
        final List<Integer> expectedParticipants = Arrays.asList(1, 2);
        List<Subscription> subscriptions = persistenceLayer.find(new SubscriptionQuery(expectedParticipants, null));
        subscriptions.forEach(s -> assertTrue(expectedParticipants.contains(s.getParticipantId())));
    }

    @Test
    public void shouldReturnSubscriptionsByParticipantAndContextCode() {
        final int expectedParticipant = 1;
        String expectedContextCode = "confirmBooking";
        List<Subscription> subscriptions = persistenceLayer.find(new SubscriptionQuery(Arrays.asList(expectedParticipant), expectedContextCode));
        subscriptions.forEach(s -> assertEquals(expectedParticipant, s.getParticipantId()));
        subscriptions.forEach(s -> assertEquals(expectedContextCode, s.getContextCode()));
    }

    @Test
    public void shouldFetchSubscriptionThatHasNoActions() {
        List<Subscription> subscriptions = persistenceLayer.find(new SubscriptionQuery(Collections.emptyList(), null));
        boolean noActionsSubscriptionFetched = subscriptions.stream().anyMatch(s -> s.getActions().isEmpty());
        assertTrue(noActionsSubscriptionFetched);
    }

    @Test
    public void shouldFetchSubscriptionActions() {
        List<Subscription> subscriptions = persistenceLayer.find(new SubscriptionQuery(Collections.emptyList(), null));
        boolean anyActionsFetched = subscriptions.stream().anyMatch(s -> !s.getActions().isEmpty());
        assertTrue(anyActionsFetched);

        subscriptions.stream().forEach(subscription ->
                subscription.getActions().stream().forEach(action ->
                        assertEquals(subscription.getSubscriptionId(), action.getSubscriptionId())
                )
        );
    }

    @Test
    public void shouldFindSubscriptionById() {
        int expectedSubscription = 10;
        Subscription subscription = persistenceLayer.getSubscriptionById(expectedSubscription);
        assertNotNull(subscription);
        assertEquals(expectedSubscription, subscription.getSubscriptionId());
        assertThat(subscription.getActions()).isNotEmpty();
    }

    @Test
    public void shouldReturnNullWhenNothingFound() {
        int fakeId = 1000000;
        Subscription nullSubscription = persistenceLayer.getSubscriptionById(fakeId);
        assertNull(nullSubscription);
    }
}
