package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.persistence.mapper.SubscriptionsMapper;
import org.junit.*;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class ActionsDaoTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(SubscriptionsMapper.class, TestDataMapper.class),
            Collections.emptyList()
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
    public void shouldFindActionById() {
        int expectedActionId = 1;
        Action action = persistenceLayer.getActionById(expectedActionId);
        assertEquals(expectedActionId, action.getActionId());
        assertNotNull(action.getTargetType());
        assertThat(action.getSubscriptionId()).isGreaterThan(0);
        assertThat(action.getTargetId()).isGreaterThan(0);
    }

    @Test
    public void shouldReturnNullWhenNoActionId() {
        int fakeId = 100000;
        Action action = persistenceLayer.getActionById(fakeId);
        assertNull(action);
    }

    @Test
    public void shouldFindActionsBySubscriptionId() {
        int expectedSubscriptionId = 10;
        List<Action> actions = persistenceLayer.getActions(expectedSubscriptionId);
        assertEquals(2, actions.size());
        actions.stream().forEach(a -> assertEquals(expectedSubscriptionId, a.getSubscriptionId()));
    }

    @Test
    public void shouldEmptyListWhenSoSuchSubscription() {
        int fakeId = 100000;
        List<Action> actions = persistenceLayer.getActions(fakeId);
        assertTrue(actions.isEmpty());
    }
}
