package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.base.IntegrationTest;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class SubscriptionsDaoTest {

//    @ClassRule
//    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
//            Arrays.asList(SubscriptionsMapper.class, TestDataMapper.class),
//            Collections.emptyList(),
//            ServiceName.SUBSCRIPTIONS
//    );
    private static SubscriptionsDao persistenceLayer;
    private static TestDataMapper testDataMapper;

    @BeforeClass
    public static void before() {
        //persistenceLayer = databaseRule.getInstance(SubscriptionsDao.class);
        //testDataMapper = databaseRule.getInstance(TestDataMapper.class);
    }

    @Before
    public void setUp() {
//        testDataMapper.insertSubscriptions();
//        testDataMapper.insertActions();
    }

    @After
    public void tearDown() {
//        testDataMapper.cleanupActions();
//        testDataMapper.cleanupSubscriptions();
    }

    @Test
    public void shouldReturnNoSubscriptions() throws Exception {
    }

    @Test
    public void shouldReturnAllSubscriptionsByEmptyCriteria() throws Exception {
    }

    @Test
    public void shouldReturnSubscriptionsByParticipantId() {
    }

    @Test
    public void shouldReturnSubscriptionsByMultipleParticipants() {
    }

    @Test
    public void shouldReturnSubscriptionsByParticipantAndContextCode() {
    }

    @Test
    public void shouldFetchSubscriptionThatHasNoActions() {
    }

    @Test
    public void shouldFetchSubscriptionActions() {
    }

    @Test
    public void shouldFindSubscriptionById() {
    }

    @Test
    public void shouldReturnNullWhenNothingFound() {
    }
}
