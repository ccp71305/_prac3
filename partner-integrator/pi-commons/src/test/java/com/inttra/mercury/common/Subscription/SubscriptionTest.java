package com.inttra.mercury.common.Subscription;

import com.inttra.mercury.condition.ConditionOperator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for Subscription class
 * Achieves 100% code coverage
 */
class SubscriptionTest {

    private Subscription subscription;

    @BeforeEach
    void setUp() {
        subscription = new Subscription();
    }


    @Test
    void testAllArgsConstructor() {
        String hashKey = "hash123";
        Integer companyId = 100;
        String ediId = "EDI123";
        String moduleType = "BOOKING";
        String name = "Test Subscription";
        String groupName = "Group1";
        Integer priority = 5;
        List<Condition> conditions = Collections.singletonList(new Condition());
        ConditionOperator operator = ConditionOperator.OR;
        List<Action> actions = Collections.singletonList(createAction(ActionType.EDI));
        Boolean activeFlag = true;
        List<Customization> customizations = Collections.singletonList(new Customization());

        Subscription sub = new Subscription(hashKey, companyId, ediId, moduleType, name, groupName,
                priority, conditions, operator, actions, activeFlag, customizations);

        assertEquals(hashKey, sub.getHashKey());
        assertEquals(companyId, sub.getInttraCompanyId());
        assertEquals(ediId, sub.getEdiId());
        assertEquals(moduleType, sub.getModuleType());
        assertEquals(name, sub.getName());
        assertEquals(groupName, sub.getGroupName());
        assertEquals(priority, sub.getPriority());
        assertEquals(conditions, sub.getConditions());
        assertEquals(operator, sub.getConditionOperator());
        assertEquals(actions, sub.getActions());
        assertEquals(activeFlag, sub.getActiveFlag());
        assertEquals(customizations, sub.getCustomizations());
    }

    @Test
    void testBuilder() {
        Subscription sub = Subscription.builder()
                .hashKey("hash456")
                .inttraCompanyId(200)
                .ediId("EDI456")
                .moduleType("SHIPMENT")
                .name("Builder Test")
                .groupName("Group2")
                .priority(10)
                .conditions(Collections.emptyList())
                .conditionOperator(ConditionOperator.AND)
                .actions(Collections.emptyList())
                .activeFlag(false)
                .customizations(Collections.emptyList())
                .build();

        assertEquals("hash456", sub.getHashKey());
        assertEquals(200, sub.getInttraCompanyId());
        assertEquals("EDI456", sub.getEdiId());
        assertEquals("SHIPMENT", sub.getModuleType());
        assertEquals("Builder Test", sub.getName());
        assertEquals("Group2", sub.getGroupName());
        assertEquals(10, sub.getPriority());
        assertNotNull(sub.getConditions());
        assertEquals(ConditionOperator.AND, sub.getConditionOperator());
        assertNotNull(sub.getActions());
        assertFalse(sub.getActiveFlag());
        assertNotNull(sub.getCustomizations());
    }

    @Test
    void testGetEDIActions_WithEDIActions() {
        Action ediAction1 = createAction(ActionType.EDI);
        Action ediAction2 = createAction(ActionType.EDI);
        Action emailAction = createAction(ActionType.EMAIL);
        Action sqsAction = createAction(ActionType.SQS);

        subscription.setActions(Arrays.asList(ediAction1, emailAction, ediAction2, sqsAction));

        List<Action> ediActions = subscription.getEDIActions();

        assertNotNull(ediActions);
        assertEquals(2, ediActions.size());
        assertTrue(ediActions.contains(ediAction1));
        assertTrue(ediActions.contains(ediAction2));
        assertFalse(ediActions.contains(emailAction));
        assertFalse(ediActions.contains(sqsAction));
    }

    @Test
    void testGetEDIActions_NoEDIActions() {
        Action emailAction = createAction(ActionType.EMAIL);
        Action webhookAction = createAction(ActionType.WEBHOOK);

        subscription.setActions(Arrays.asList(emailAction, webhookAction));

        List<Action> ediActions = subscription.getEDIActions();

        assertNotNull(ediActions);
        assertTrue(ediActions.isEmpty());
    }

    @Test
    void testGetEDIActions_EmptyActionsList() {
        subscription.setActions(Collections.emptyList());

        List<Action> ediActions = subscription.getEDIActions();

        assertNotNull(ediActions);
        assertTrue(ediActions.isEmpty());
    }

    @Test
    void testGetEDIAndSQSActions_WithAllTypes() {
        Action ediAction = createAction(ActionType.EDI);
        Action ediWebhookAction = createAction(ActionType.EDI_WEBHOOK);
        Action sqsAction = createAction(ActionType.SQS);
        Action emailAction = createAction(ActionType.EMAIL);
        Action webhookAction = createAction(ActionType.WEBHOOK);

        subscription.setActions(Arrays.asList(ediAction, ediWebhookAction, sqsAction, emailAction, webhookAction));

        List<Action> filteredActions = subscription.getEDIAndSQSActions();

        assertNotNull(filteredActions);
        assertEquals(3, filteredActions.size());
        assertTrue(filteredActions.contains(ediAction));
        assertTrue(filteredActions.contains(ediWebhookAction));
        assertTrue(filteredActions.contains(sqsAction));
        assertFalse(filteredActions.contains(emailAction));
        assertFalse(filteredActions.contains(webhookAction));
    }

    @Test
    void testGetEDIAndSQSActions_OnlyEDI() {
        Action ediAction = createAction(ActionType.EDI);
        subscription.setActions(Collections.singletonList(ediAction));

        List<Action> filteredActions = subscription.getEDIAndSQSActions();

        assertEquals(1, filteredActions.size());
        assertEquals(ActionType.EDI, filteredActions.get(0).getActionType());
    }

    @Test
    void testGetEDIAndSQSActions_OnlyEDIWebhook() {
        Action ediWebhookAction = createAction(ActionType.EDI_WEBHOOK);
        subscription.setActions(Collections.singletonList(ediWebhookAction));

        List<Action> filteredActions = subscription.getEDIAndSQSActions();

        assertEquals(1, filteredActions.size());
        assertEquals(ActionType.EDI_WEBHOOK, filteredActions.get(0).getActionType());
    }

    @Test
    void testGetEDIAndSQSActions_OnlySQS() {
        Action sqsAction = createAction(ActionType.SQS);
        subscription.setActions(Collections.singletonList(sqsAction));

        List<Action> filteredActions = subscription.getEDIAndSQSActions();

        assertEquals(1, filteredActions.size());
        assertEquals(ActionType.SQS, filteredActions.get(0).getActionType());
    }

    @Test
    void testGetEDIAndSQSActions_NoMatchingActions() {
        Action emailAction = createAction(ActionType.EMAIL);
        Action webhookAction = createAction(ActionType.WEBHOOK);

        subscription.setActions(Arrays.asList(emailAction, webhookAction));

        List<Action> filteredActions = subscription.getEDIAndSQSActions();

        assertTrue(filteredActions.isEmpty());
    }

    @Test
    void testGetEmailActions_WithEmailActions() {
        Action emailAction1 = createAction(ActionType.EMAIL);
        Action emailAction2 = createAction(ActionType.EMAIL);
        Action ediAction = createAction(ActionType.EDI);
        Action errorEmailAction = createAction(ActionType.ERROR_EMAIL);

        subscription.setActions(Arrays.asList(emailAction1, ediAction, emailAction2, errorEmailAction));

        List<Action> emailActions = subscription.getEmailActions();

        assertNotNull(emailActions);
        assertEquals(2, emailActions.size());
        assertTrue(emailActions.contains(emailAction1));
        assertTrue(emailActions.contains(emailAction2));
        assertFalse(emailActions.contains(ediAction));
        assertFalse(emailActions.contains(errorEmailAction));
    }

    @Test
    void testGetEmailActions_NoEmailActions() {
        Action ediAction = createAction(ActionType.EDI);
        Action sqsAction = createAction(ActionType.SQS);

        subscription.setActions(Arrays.asList(ediAction, sqsAction));

        List<Action> emailActions = subscription.getEmailActions();

        assertNotNull(emailActions);
        assertTrue(emailActions.isEmpty());
    }

    @Test
    void testGetErrorEmailActions_WithErrorEmailActions() {
        Action errorEmailAction1 = createAction(ActionType.ERROR_EMAIL);
        Action errorEmailAction2 = createAction(ActionType.ERROR_EMAIL);
        Action emailAction = createAction(ActionType.EMAIL);
        Action ediAction = createAction(ActionType.EDI);

        subscription.setActions(Arrays.asList(errorEmailAction1, emailAction, errorEmailAction2, ediAction));

        List<Action> errorEmailActions = subscription.getErrorEmailActions();

        assertNotNull(errorEmailActions);
        assertEquals(2, errorEmailActions.size());
        assertTrue(errorEmailActions.contains(errorEmailAction1));
        assertTrue(errorEmailActions.contains(errorEmailAction2));
        assertFalse(errorEmailActions.contains(emailAction));
        assertFalse(errorEmailActions.contains(ediAction));
    }

    @Test
    void testGetErrorEmailActions_NoErrorEmailActions() {
        Action emailAction = createAction(ActionType.EMAIL);
        Action webhookAction = createAction(ActionType.WEBHOOK);

        subscription.setActions(Arrays.asList(emailAction, webhookAction));

        List<Action> errorEmailActions = subscription.getErrorEmailActions();

        assertNotNull(errorEmailActions);
        assertTrue(errorEmailActions.isEmpty());
    }

    @Test
    void testGetConditionOperator_WhenNull() {
        subscription.setConditionOperator(null);

        ConditionOperator operator = subscription.getConditionOperator();

        assertEquals(ConditionOperator.AND, operator);
    }

    @Test
    void testGetConditionOperator_WhenAND() {
        subscription.setConditionOperator(ConditionOperator.AND);

        ConditionOperator operator = subscription.getConditionOperator();

        assertEquals(ConditionOperator.AND, operator);
    }

    @Test
    void testGetConditionOperator_WhenOR() {
        subscription.setConditionOperator(ConditionOperator.OR);

        ConditionOperator operator = subscription.getConditionOperator();

        assertEquals(ConditionOperator.OR, operator);
    }

    @Test
    void testGetConditions_WhenNull() {
        subscription.setConditions(null);

        List<Condition> conditions = subscription.getConditions();

        assertNotNull(conditions);
        assertTrue(conditions.isEmpty());
        assertSame(Collections.emptyList(), conditions);
    }

    @Test
    void testGetConditions_WhenEmpty() {
        subscription.setConditions(Collections.emptyList());

        List<Condition> conditions = subscription.getConditions();

        assertNotNull(conditions);
        assertTrue(conditions.isEmpty());
    }

    @Test
    void testGetConditions_WhenPopulated() {
        Condition condition1 = new Condition();
        Condition condition2 = new Condition();
        List<Condition> expectedConditions = Arrays.asList(condition1, condition2);

        subscription.setConditions(expectedConditions);

        List<Condition> conditions = subscription.getConditions();

        assertNotNull(conditions);
        assertEquals(2, conditions.size());
        assertSame(expectedConditions, conditions);
    }

    @Test
    void testSettersAndGetters() {
        subscription.setHashKey("newHash");
        assertEquals("newHash", subscription.getHashKey());

        subscription.setInttraCompanyId(999);
        assertEquals(999, subscription.getInttraCompanyId());

        subscription.setEdiId("EDI999");
        assertEquals("EDI999", subscription.getEdiId());

        subscription.setModuleType("TEST_MODULE");
        assertEquals("TEST_MODULE", subscription.getModuleType());

        subscription.setName("Test Name");
        assertEquals("Test Name", subscription.getName());

        subscription.setGroupName("Test Group");
        assertEquals("Test Group", subscription.getGroupName());

        subscription.setPriority(15);
        assertEquals(15, subscription.getPriority());

        subscription.setActiveFlag(true);
        assertTrue(subscription.getActiveFlag());

        List<Customization> customizations = new ArrayList<>();
        subscription.setCustomizations(customizations);
        assertSame(customizations, subscription.getCustomizations());
    }

    @Test
    void testEqualsAndHashCode() {
        Subscription sub1 = Subscription.builder()
                .hashKey("hash1")
                .inttraCompanyId(100)
                .ediId("EDI1")
                .build();

        Subscription sub2 = Subscription.builder()
                .hashKey("hash1")
                .inttraCompanyId(100)
                .ediId("EDI1")
                .build();

        Subscription sub3 = Subscription.builder()
                .hashKey("hash2")
                .inttraCompanyId(200)
                .ediId("EDI2")
                .build();

        assertEquals(sub1, sub2);
        assertNotEquals(sub1, sub3);
        assertEquals(sub1.hashCode(), sub2.hashCode());
    }

    @Test
    void testToString() {
        subscription.setHashKey("testHash");
        subscription.setInttraCompanyId(123);

        String result = subscription.toString();

        assertNotNull(result);
        assertTrue(result.contains("testHash"));
        assertTrue(result.contains("123"));
    }

    @Test
    void testAllActionTypes() {
        // Test with all action types to ensure filtering works correctly
        Action ediAction = createAction(ActionType.EDI);
        Action emailAction = createAction(ActionType.EMAIL);
        Action errorEmailAction = createAction(ActionType.ERROR_EMAIL);
        Action aperakEdiAction = createAction(ActionType.APERAK_EDI);
        Action webhookAction = createAction(ActionType.WEBHOOK);
        Action aperakWatermillAction = createAction(ActionType.APERAK_WATERMILL);
        Action sqsAction = createAction(ActionType.SQS);
        Action ediWebhookAction = createAction(ActionType.EDI_WEBHOOK);
        Action ediWatermillAction = createAction(ActionType.EDI_WATERMILL);

        subscription.setActions(Arrays.asList(
                ediAction, emailAction, errorEmailAction, aperakEdiAction,
                webhookAction, aperakWatermillAction, sqsAction, ediWebhookAction, ediWatermillAction
        ));

        // Verify EDI actions
        List<Action> ediActions = subscription.getEDIActions();
        assertEquals(1, ediActions.size());
        assertEquals(ActionType.EDI, ediActions.get(0).getActionType());

        // Verify EDI and SQS actions
        List<Action> ediAndSqsActions = subscription.getEDIAndSQSActions();
        assertEquals(3, ediAndSqsActions.size());

        // Verify Email actions
        List<Action> emailActions = subscription.getEmailActions();
        assertEquals(1, emailActions.size());
        assertEquals(ActionType.EMAIL, emailActions.get(0).getActionType());

        // Verify Error Email actions
        List<Action> errorEmailActions = subscription.getErrorEmailActions();
        assertEquals(1, errorEmailActions.size());
        assertEquals(ActionType.ERROR_EMAIL, errorEmailActions.get(0).getActionType());
    }

    // Helper method to create Action objects
    private Action createAction(ActionType actionType) {
        return Action.builder()
                .actionType(actionType)
                .refId("ref-" + actionType.name())
                .secure(false)
                .build();
    }
}

