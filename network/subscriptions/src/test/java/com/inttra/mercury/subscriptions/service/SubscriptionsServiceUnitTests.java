package com.inttra.mercury.subscriptions.service;

import com.google.common.collect.Lists;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionParameter;
import com.inttra.mercury.subscriptions.model.ActionParameterType;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.Audit;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.Customization;
import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import com.inttra.mercury.subscriptions.persistence.CustomizationConfigurationDao;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubscriptionsService - Unit Tests (Supplemental)")
class SubscriptionsServiceUnitTests {

    @Mock
    private SubscriptionsDao subscriptionsDao;

    @Mock
    private CustomizationConfigurationDao customizationConfigurationDao;

    @Mock
    private NetworkParticipantReadService networkParticipantService;

    @Mock
    private AuditTrailService auditTrailService;

    @InjectMocks
    private SubscriptionsService subscriptionsService;

    private InttraPrincipal testActor;
    private Subscription testSubscription;

    @BeforeEach
    void setUp() {
        testActor = createTestPrincipal();
        testSubscription = createBasicSubscription();
    }

    // ==================== createOrUpdate Tests ====================

    @Test
    @DisplayName("createOrUpdate - with null audit - should create new audit")
    void createOrUpdate_withNullAudit_shouldCreateNewAudit() throws IllegalAccessException {
        testSubscription.setAudit(null);
        doNothing().when(auditTrailService).addAuditTrails(anyList());
        when(subscriptionsDao.save(any(Subscription.class))).thenReturn(testSubscription);

        Subscription result = subscriptionsService.createOrUpdate(testActor, testSubscription);

        assertNotNull(result);
        assertNotNull(testSubscription.getAudit());
        verify(subscriptionsDao, times(1)).save(testSubscription);
    }

    @Test
    @DisplayName("createOrUpdate - with existing audit - should update audit")
    void createOrUpdate_withExistingAudit_shouldUpdateAudit() throws IllegalAccessException {
        Audit existingAudit = new Audit(testActor);
        testSubscription.setAudit(existingAudit);
        when(subscriptionsDao.save(any(Subscription.class))).thenReturn(testSubscription);

        Subscription result = subscriptionsService.createOrUpdate(testActor, testSubscription);

        assertNotNull(result);
        assertNotNull(testSubscription.getAudit().getLastModifiedDateUtc());
        verify(subscriptionsDao, times(1)).save(testSubscription);
    }

    @Test
    @DisplayName("createOrUpdate - with invalid customization - should throw IllegalArgumentException")
    void createOrUpdate_withInvalidCustomization_shouldThrowIllegalArgumentException() {
        Customization invalidCustomization = new Customization(true, "InvalidCustomization", Collections.emptyList());
        testSubscription.setCustomizations(Arrays.asList(invalidCustomization));

        when(customizationConfigurationDao.findCustomizations(anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );

        assertTrue(exception.getMessage().contains("customization(s) not available"));
    }

    @Test
    @DisplayName("createOrUpdate - with null customization in list - should filter it out")
    void createOrUpdate_withNullCustomizationInList_shouldFilterItOut() throws IllegalAccessException {
        testSubscription.setCustomizations(Arrays.asList((Customization) null));
        doNothing().when(auditTrailService).addAuditTrails(anyList());
        when(subscriptionsDao.save(any(Subscription.class))).thenReturn(testSubscription);

        Subscription result = subscriptionsService.createOrUpdate(testActor, testSubscription);

        assertNotNull(result);
        verify(subscriptionsDao, times(1)).save(testSubscription);
        // Should not throw because null is filtered out
    }

    @Test
    @DisplayName("createOrUpdate - with null email in email action - should throw IllegalArgumentException")
    void createOrUpdate_withNullEmailInEmailAction_shouldThrowIllegalArgumentException() {
        Action emailAction = Action.builder()
                .actionType(ActionType.EMAIL)
                .refId(null)
                .build();
        testSubscription.setActions(Arrays.asList(emailAction));

        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );
    }

    @Test
    @DisplayName("createOrUpdate - with empty email in error email action - should throw IllegalArgumentException")
    void createOrUpdate_withEmptyEmailInErrorEmailAction_shouldThrowIllegalArgumentException() {
        Action emailAction = Action.builder()
                .actionType(ActionType.ERROR_EMAIL)
                .refId("")
                .build();
        testSubscription.setActions(Arrays.asList(emailAction));

        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );
    }

    @Test
    @DisplayName("createOrUpdate - with email without @ symbol - should throw IllegalArgumentException")
    void createOrUpdate_withEmailWithoutAtSymbol_shouldThrowIllegalArgumentException() {
        Action emailAction = Action.builder()
                .actionType(ActionType.EMAIL)
                .refId("invalidemail")
                .build();
        testSubscription.setActions(Arrays.asList(emailAction));

        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );
    }

    @Test
    @DisplayName("createOrUpdate - with multiple @ symbols in email - should throw IllegalArgumentException")
    void createOrUpdate_withMultipleAtSymbolsInEmail_shouldThrowIllegalArgumentException() {
        Action emailAction = Action.builder()
                .actionType(ActionType.EMAIL)
                .refId("test@@inttra.com")
                .build();
        testSubscription.setActions(Arrays.asList(emailAction));

        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );
    }

    @Test
    @DisplayName("createOrUpdate - with null actionParameters in watermill action - should throw IllegalArgumentException")
    void createOrUpdate_withNullActionParametersInWatermillAction_shouldThrowIllegalArgumentException() {
        Action watermillAction = Action.builder()
                .actionType(ActionType.EDI_WATERMILL)
                .refId("testRef")
                .actionParameters(null)
                .build();
        testSubscription.setActions(Arrays.asList(watermillAction));

        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );
    }

    @Test
    @DisplayName("createOrUpdate - with blank name in action parameter - should throw IllegalArgumentException")
    void createOrUpdate_withBlankNameInActionParameter_shouldThrowIllegalArgumentException() {
        ActionParameter param = ActionParameter.builder()
                .actionParameterType(ActionParameterType.PARAMETER)
                .name("")
                .value("testValue")
                .build();
        Action watermillAction = Action.builder()
                .actionType(ActionType.APERAK_WATERMILL)
                .refId("testRef")
                .actionParameters(Arrays.asList(param))
                .build();
        testSubscription.setActions(Arrays.asList(watermillAction));

        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );
    }

    @Test
    @DisplayName("createOrUpdate - with blank value in action parameter - should throw IllegalArgumentException")
    void createOrUpdate_withBlankValueInActionParameter_shouldThrowIllegalArgumentException() {
        ActionParameter param = ActionParameter.builder()
                .actionParameterType(ActionParameterType.PARAMETER)
                .name("formats")
                .value("")
                .build();
        Action watermillAction = Action.builder()
                .actionType(ActionType.EDI_WATERMILL)
                .refId("testRef")
                .actionParameters(Arrays.asList(param))
                .build();
        testSubscription.setActions(Arrays.asList(watermillAction));

        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );
    }

    @Test
    @DisplayName("createOrUpdate - with invalid action parameter name - should throw IllegalArgumentException")
    void createOrUpdate_withInvalidActionParameterName_shouldThrowIllegalArgumentException() {
        ActionParameter param = ActionParameter.builder()
                .actionParameterType(ActionParameterType.PARAMETER)
                .name("invalidName")
                .value("testValue")
                .build();
        Action watermillAction = Action.builder()
                .actionType(ActionType.APERAK_WATERMILL)
                .refId("testRef")
                .actionParameters(Arrays.asList(param))
                .build();
        testSubscription.setActions(Arrays.asList(watermillAction));

        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.createOrUpdate(testActor, testSubscription)
        );
    }

    // ==================== findSubscription Tests ====================

    @Test
    @DisplayName("findSubscription - by companyId without network participant - should return subscriptions without submodule")
    void findSubscription_byCompanyIdWithoutNetworkParticipant_shouldReturnSubscriptionsWithoutSubmodule() {
        List<Subscription> subscriptions = Arrays.asList(testSubscription);
        when(subscriptionsDao.findByModuleAndCompanyId(ModuleType.Booking, 1000, true))
                .thenReturn(subscriptions);
        when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(1000))
                .thenReturn(Optional.empty());

        List<Subscription> result = subscriptionsService.findSubscription(1000, ModuleType.Booking, true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionsDao, times(1)).findByModuleAndCompanyId(ModuleType.Booking, 1000, true);
    }

    @Test
    @DisplayName("findSubscription - by companyId with network participant - should return subscriptions with submodule")
    void findSubscription_byCompanyIdWithNetworkParticipant_shouldReturnSubscriptionsWithSubmodule() {
        List<Subscription> subscriptions = Arrays.asList(testSubscription);
        NetworkParticipant np = NetworkParticipant.builder().id(101).inttraCompanyId(1000).build();
        Map<String, String> subModuleEntitlements = new HashMap<>();
        subModuleEntitlements.put("PremiumVisibility", "true");

        when(subscriptionsDao.findByModuleAndCompanyId(ModuleType.Booking, 1000, true))
                .thenReturn(subscriptions);
        when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(1000))
                .thenReturn(Optional.of(np));
        when(networkParticipantService.getSubModuleEntitlements(
                com.inttra.mercury.networkparticipant.model.ModuleType.Booking, 101))
                .thenReturn(subModuleEntitlements);

        List<Subscription> result = subscriptionsService.findSubscription(1000, ModuleType.Booking, true);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertNotNull(result.get(0).getReadOnlyConfigurations());
        assertEquals("true", result.get(0).getReadOnlyConfigurations().get("PremiumVisibility"));
    }

    // ==================== deleteSubscriptionById Tests ====================

    @Test
    @DisplayName("deleteSubscriptionById - with null hashKey - should throw IllegalArgumentException")
    void deleteSubscriptionById_withNullHashKey_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.deleteSubscriptionById(testActor, null)
        );
    }

    @Test
    @DisplayName("deleteSubscriptionById - with non-existing hashKey - should throw IllegalArgumentException")
    void deleteSubscriptionById_withNonExistingHashKey_shouldThrowIllegalArgumentException() {
        String hashKey = "nonExistingHashKey";
        when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.deleteSubscriptionById(testActor, hashKey)
        );

        assertTrue(exception.getMessage().contains("No subscription found"));
    }

    @Test
    @DisplayName("deleteSubscriptionById - with existing hashKey - should delete subscription")
    void deleteSubscriptionById_withExistingHashKey_shouldDeleteSubscription() throws IllegalAccessException {
        String hashKey = "existingHashKey";
        when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(testSubscription));
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        subscriptionsService.deleteSubscriptionById(testActor, hashKey);

        verify(subscriptionsDao, times(1)).deleteByHashKey(hashKey);
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    // ==================== findAllSubscriptions with filters Tests ====================

    @Test
    @DisplayName("findAllSubscriptions - with multiple companyIds and null contextCode - should return all subscriptions")
    void findAllSubscriptions_withMultipleCompanyIdsAndNullContextCode_shouldReturnAllSubscriptions() {
        List<Integer> companyIds = Arrays.asList(1000, 2000);
        Subscription sub1 = createBasicSubscription();
        sub1.setInttraCompanyId(1000);
        Subscription sub2 = createBasicSubscription();
        sub2.setInttraCompanyId(2000);

        when(subscriptionsDao.findByModuleAndCompanyId(ModuleType.Booking, 1000, true))
                .thenReturn(Arrays.asList(sub1));
        when(subscriptionsDao.findByModuleAndCompanyId(ModuleType.Booking, 2000, true))
                .thenReturn(Arrays.asList(sub2));

        List<Subscription> result = subscriptionsService.findAllSubscriptions(companyIds, ModuleType.Booking, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("findAllSubscriptions - with contextCode filter - should return filtered subscriptions")
    void findAllSubscriptions_withContextCodeFilter_shouldReturnFilteredSubscriptions() {
        List<Integer> companyIds = Arrays.asList(1000);
        Subscription sub1 = createBasicSubscription();
        sub1.setInttraCompanyId(1000);
        sub1.setContextCode(ContextCode.requestBooking);
        Subscription sub2 = createBasicSubscription();
        sub2.setInttraCompanyId(1000);
        sub2.setContextCode(ContextCode.confirmBooking);

        when(subscriptionsDao.findByModuleAndCompanyId(ModuleType.Booking, 1000, true))
                .thenReturn(Arrays.asList(sub1, sub2));

        List<Subscription> result = subscriptionsService.findAllSubscriptions(companyIds, ModuleType.Booking, ContextCode.requestBooking);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ContextCode.requestBooking, result.get(0).getContextCode());
    }

    @Test
    @DisplayName("findAllSubscriptions - with duplicate subscriptions - should return distinct")
    void findAllSubscriptions_withDuplicateSubscriptions_shouldReturnDistinct() {
        List<Integer> companyIds = Arrays.asList(1000, 1000);
        Subscription sub1 = createBasicSubscription();
        sub1.setInttraCompanyId(1000);

        when(subscriptionsDao.findByModuleAndCompanyId(ModuleType.Booking, 1000, true))
                .thenReturn(Arrays.asList(sub1));

        List<Subscription> result = subscriptionsService.findAllSubscriptions(companyIds, ModuleType.Booking, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ==================== updateActiveFlag Tests ====================

    @Test
    @DisplayName("updateActiveFlag - with non-existing subscription - should throw IllegalArgumentException")
    void updateActiveFlag_withNonExistingSubscription_shouldThrowIllegalArgumentException() {
        String hashKey = "nonExistingHashKey";
        when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsService.updateActiveFlag(testActor, hashKey, true)
        );

        assertTrue(exception.getMessage().contains("No subscription found"));
    }

    @Test
    @DisplayName("updateActiveFlag - with existing subscription and null audit - should create audit and update")
    void updateActiveFlag_withExistingSubscriptionAndNullAudit_shouldCreateAuditAndUpdate() throws IllegalAccessException {
        String hashKey = "existingHashKey";
        testSubscription.setHashKey(hashKey);
        testSubscription.setAudit(null);
        
        when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(testSubscription));
        when(subscriptionsDao.save(any(Subscription.class))).thenReturn(testSubscription);

        Subscription result = subscriptionsService.updateActiveFlag(testActor, hashKey, false);

        assertNotNull(result);
        assertFalse(result.getActiveFlag());
        assertNotNull(result.getAudit());
        verify(subscriptionsDao, times(1)).save(testSubscription);
    }

    @Test
    @DisplayName("updateActiveFlag - with existing subscription and existing audit - should update audit")
    void updateActiveFlag_withExistingSubscriptionAndExistingAudit_shouldUpdateAudit() throws IllegalAccessException {
        String hashKey = "existingHashKey";
        testSubscription.setHashKey(hashKey);
        Audit existingAudit = new Audit(testActor);
        testSubscription.setAudit(existingAudit);
        
        when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(testSubscription));
        when(subscriptionsDao.save(any(Subscription.class))).thenReturn(testSubscription);

        Subscription result = subscriptionsService.updateActiveFlag(testActor, hashKey, true);

        assertNotNull(result);
        assertTrue(result.getActiveFlag());
        assertNotNull(result.getAudit().getLastModifiedDateUtc());
        verify(subscriptionsDao, times(1)).save(testSubscription);
    }

    // ==================== validateActionParameter Tests ====================

    @Test
    @DisplayName("validateActionParameter - with null actions - should not throw")
    void validateActionParameter_withNullActions_shouldNotThrow() {
        subscriptionsService.validateActionParameter(null);
        // No exception should be thrown
    }

    @Test
    @DisplayName("validateActionParameter - with empty actions - should not throw")
    void validateActionParameter_withEmptyActions_shouldNotThrow() {
        subscriptionsService.validateActionParameter(Collections.emptyList());
        // No exception should be thrown
    }

    // ==================== assignRelatedCompanyIds Tests ====================

    @Test
    @DisplayName("assignRelatedCompanyIds - with inttraCompanyId and isChildIncluded false - should not assign related ids")
    void assignRelatedCompanyIds_withInttraCompanyIdAndIsChildIncludedFalse_shouldNotAssignRelatedIds() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .isChildIncluded(false)
                .build();

        subscriptionsService.assignRelatedCompanyIds(searchAttr);

        assertEquals(null, searchAttr.getRelatedCompanyIds());
    }

    @Test
    @DisplayName("assignRelatedCompanyIds - with inttraCompanyId and isChildIncluded true but no NP - should not assign related ids")
    void assignRelatedCompanyIds_withInttraCompanyIdAndIsChildIncludedTrueButNoNP_shouldNotAssignRelatedIds() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .isChildIncluded(true)
                .build();

        when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(1000))
                .thenReturn(Optional.empty());

        subscriptionsService.assignRelatedCompanyIds(searchAttr);

        assertEquals(null, searchAttr.getRelatedCompanyIds());
    }

    @Test
    @DisplayName("assignRelatedCompanyIds - with inttraCompanyId and children - should assign related ids")
    void assignRelatedCompanyIds_withInttraCompanyIdAndChildren_shouldAssignRelatedIds() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .isChildIncluded(true)
                .build();

        NetworkParticipant np = NetworkParticipant.builder().id(101).inttraCompanyId(1000).build();
        NetworkParticipant child1 = NetworkParticipant.builder().id(102).inttraCompanyId(2000).build();
        NetworkParticipant child2 = NetworkParticipant.builder().id(103).inttraCompanyId(3000).build();

        when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(1000))
                .thenReturn(Optional.of(np));
        when(networkParticipantService.getNetworkParticipantChildren(101))
                .thenReturn(Arrays.asList(child1, child2));

        subscriptionsService.assignRelatedCompanyIds(searchAttr);

        assertNotNull(searchAttr.getRelatedCompanyIds());
        assertEquals(2, searchAttr.getRelatedCompanyIds().size());
        assertTrue(searchAttr.getRelatedCompanyIds().contains(2000));
        assertTrue(searchAttr.getRelatedCompanyIds().contains(3000));
    }

    @Test
    @DisplayName("assignRelatedCompanyIds - with globalId - should assign related ids")
    void assignRelatedCompanyIds_withGlobalId_shouldAssignRelatedIds() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .globalId(100100)
                .build();

        NetworkParticipantSearchAttributes npSearch = NetworkParticipantSearchAttributes.builder()
                .globalId("100100")
                .build();

        NetworkParticipant np1 = NetworkParticipant.builder().id(101).inttraCompanyId(1000).build();
        NetworkParticipant np2 = NetworkParticipant.builder().id(102).inttraCompanyId(2000).build();

        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(np1, np2));

        subscriptionsService.assignRelatedCompanyIds(searchAttr);

        assertNotNull(searchAttr.getRelatedCompanyIds());
        assertEquals(2, searchAttr.getRelatedCompanyIds().size());
        assertTrue(searchAttr.getRelatedCompanyIds().contains(1000));
        assertTrue(searchAttr.getRelatedCompanyIds().contains(2000));
    }

    @Test
    @DisplayName("assignRelatedCompanyIds - without inttraCompanyId or globalId - should not change attributes")
    void assignRelatedCompanyIds_withoutInttraCompanyIdOrGlobalId_shouldNotChangeAttributes() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .ediId("TESTEDI")
                .build();

        subscriptionsService.assignRelatedCompanyIds(searchAttr);

        assertEquals(null, searchAttr.getRelatedCompanyIds());
    }

    // ==================== getSubscriptionExportHashValues Tests ====================

    @Test
    @DisplayName("getSubscriptionExportHashValues - without relatedCompanyIds - should call dao once")
    void getSubscriptionExportHashValues_withoutRelatedCompanyIds_shouldCallDaoOnce() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .ediId("TESTEDI")
                .build();

        Subscription sub1 = createBasicSubscription();
        when(subscriptionsDao.getSubscriptionExportHashValues(searchAttr))
                .thenReturn(Arrays.asList(sub1));

        Set<Subscription> result = subscriptionsService.getSubscriptionExportHashValues(searchAttr);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionsDao, times(1)).getSubscriptionExportHashValues(searchAttr);
    }

    @Test
    @DisplayName("getSubscriptionExportHashValues - with relatedCompanyIds in batches - should call dao multiple times")
    void getSubscriptionExportHashValues_withRelatedCompanyIdsInBatches_shouldCallDaoMultipleTimes() {
        List<Integer> relatedCompanyIds = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            relatedCompanyIds.add(i);
        }

        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .relatedCompanyIds(relatedCompanyIds)
                .build();

        Subscription sub1 = createBasicSubscription();
        when(subscriptionsDao.getSubscriptionExportHashValues(any(SubscriptionSearchAttributes.class)))
                .thenReturn(Arrays.asList(sub1));

        Set<Subscription> result = subscriptionsService.getSubscriptionExportHashValues(searchAttr);

        assertNotNull(result);
        // With 100 related company IDs and batch size 49, should call 3 times (49 + 49 + 2)
        verify(subscriptionsDao, times(3)).getSubscriptionExportHashValues(any(SubscriptionSearchAttributes.class));
    }

    // ==================== getSubscriptionDetailsForExport Tests ====================

    @Test
    @DisplayName("getSubscriptionDetailsForExport - should return subscriptions from dao")
    void getSubscriptionDetailsForExport_shouldReturnSubscriptionsFromDao() {
        List<Subscription> hashKeys = Arrays.asList(testSubscription);
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder().build();
        
        Subscriptions expectedResult = Subscriptions.builder()
                .total(1)
                .offSet(0)
                .batchSize(1)
                .results(hashKeys)
                .build();

        when(subscriptionsDao.getSubscriptionDetailsForExport(hashKeys, searchAttr))
                .thenReturn(expectedResult);

        Subscriptions result = subscriptionsService.getSubscriptionDetailsForExport(hashKeys, searchAttr);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        verify(subscriptionsDao, times(1)).getSubscriptionDetailsForExport(hashKeys, searchAttr);
    }

    // ==================== getSubscriptionResultSheet Tests ====================

    @Test
    @DisplayName("getSubscriptionResultSheet - for Booking module - should return result sheet")
    void getSubscriptionResultSheet_forBookingModule_shouldReturnResultSheet() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setModuleType(ModuleType.Booking);
        List<Subscription> subscriptions = Arrays.asList(sub1);

        ResultSheet result = subscriptionsService.getSubscriptionResultSheet(
                ModuleType.Booking, searchAttr, subscriptions);

        assertNotNull(result);
        assertEquals("Booking", result.getName());
        assertEquals(1, result.getRowsOffSet());
        assertTrue(result.isAddHeaders());
    }

    @Test
    @DisplayName("getSubscriptionResultSheet - with offset greater than 0 - should not add headers")
    void getSubscriptionResultSheet_withOffsetGreaterThanZero_shouldNotAddHeaders() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .module(ModuleType.ShippingInstruction)
                .offset(10)
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setModuleType(ModuleType.ShippingInstruction);
        List<Subscription> subscriptions = Arrays.asList(sub1);

        ResultSheet result = subscriptionsService.getSubscriptionResultSheet(
                ModuleType.ShippingInstruction, searchAttr, subscriptions);

        assertNotNull(result);
        assertEquals(11, result.getRowsOffSet());
        assertFalse(result.isAddHeaders());
    }

    @Test
    @DisplayName("getSubscriptionResultSheet - with EDI actions for ShippingInstruction - should process correctly")
    void getSubscriptionResultSheet_withEDIActionsForShippingInstruction_shouldProcessCorrectly() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .module(ModuleType.ShippingInstruction)
                .offset(0)
                .build();

        Action ediAction = Action.builder()
                .actionType(ActionType.EDI)
                .refId("testRef")
                .ediId("EDI123")
                .envelope("ENVELOPE1")
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setModuleType(ModuleType.ShippingInstruction);
        sub1.setActions(Arrays.asList(ediAction));
        List<Subscription> subscriptions = Arrays.asList(sub1);

        ResultSheet result = subscriptionsService.getSubscriptionResultSheet(
                ModuleType.ShippingInstruction, searchAttr, subscriptions);

        assertNotNull(result);
        assertEquals(1, result.getResults().size());
    }

    @Test
    @DisplayName("getSubscriptionResultSheet - with EDI actions for non-ShippingInstruction - should fetch from IPF")
    void getSubscriptionResultSheet_withEDIActionsForNonShippingInstruction_shouldFetchFromIPF() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Action ediAction = Action.builder()
                .actionType(ActionType.EDI)
                .refId("100")
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setModuleType(ModuleType.Booking);
        sub1.setActions(Arrays.asList(ediAction));
        List<Subscription> subscriptions = Arrays.asList(sub1);

        SubscriptionIPF ipf = SubscriptionIPF.builder()
                .integrationProfileFormatId(100)
                .mftId("MFT123")
                .ediId("EDI123")
                .formatDescription("Format Desc")
                .transformerName("Transformer")
                .build();

        when(networkParticipantService.getSubscriptionIPF("100")).thenReturn(ipf);

        ResultSheet result = subscriptionsService.getSubscriptionResultSheet(
                ModuleType.Booking, searchAttr, subscriptions);

        assertNotNull(result);
        verify(networkParticipantService, times(1)).getSubscriptionIPF("100");
    }

    @Test
    @DisplayName("getSubscriptionResultSheet - with EDI actions and null IPF - should handle gracefully")
    void getSubscriptionResultSheet_withEDIActionsAndNullIPF_shouldHandleGracefully() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Action ediAction = Action.builder()
                .actionType(ActionType.EDI)
                .refId("999")
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setModuleType(ModuleType.Booking);
        sub1.setActions(Arrays.asList(ediAction));
        List<Subscription> subscriptions = Arrays.asList(sub1);

        when(networkParticipantService.getSubscriptionIPF("999")).thenReturn(null);

        ResultSheet result = subscriptionsService.getSubscriptionResultSheet(
                ModuleType.Booking, searchAttr, subscriptions);

        assertNotNull(result);
        verify(networkParticipantService, times(1)).getSubscriptionIPF("999");
    }

    @Test
    @DisplayName("getSubscriptionResultSheet - with APERAK_EDI actions for ShippingInstruction - should process correctly")
    void getSubscriptionResultSheet_withAPERAKEDIActionsForShippingInstruction_shouldProcessCorrectly() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .module(ModuleType.ShippingInstruction)
                .offset(0)
                .build();

        Action aperakAction = Action.builder()
                .actionType(ActionType.APERAK_EDI)
                .refId("testRef")
                .ediId("APERAK123")
                .envelope("ENVELOPE2")
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setModuleType(ModuleType.ShippingInstruction);
        sub1.setActions(Arrays.asList(aperakAction));
        List<Subscription> subscriptions = Arrays.asList(sub1);

        ResultSheet result = subscriptionsService.getSubscriptionResultSheet(
                ModuleType.ShippingInstruction, searchAttr, subscriptions);

        assertNotNull(result);
        assertEquals(1, result.getResults().size());
    }

    @Test
    @DisplayName("getSubscriptionResultSheet - with APERAK_EDI actions for non-ShippingInstruction - should fetch from IPF")
    void getSubscriptionResultSheet_withAPERAKEDIActionsForNonShippingInstruction_shouldFetchFromIPF() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .module(ModuleType.BillOfLading)
                .offset(0)
                .build();

        Action aperakAction = Action.builder()
                .actionType(ActionType.APERAK_EDI)
                .refId("200")
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setModuleType(ModuleType.BillOfLading);
        sub1.setActions(Arrays.asList(aperakAction));
        List<Subscription> subscriptions = Arrays.asList(sub1);

        SubscriptionIPF ipf = SubscriptionIPF.builder()
                .integrationProfileFormatId(200)
                .mftId("MFT456")
                .ediId("EDI456")
                .formatDescription("APERAK Format")
                .transformerName("APERAK Transformer")
                .build();

        when(networkParticipantService.getSubscriptionIPF("200")).thenReturn(ipf);

        ResultSheet result = subscriptionsService.getSubscriptionResultSheet(
                ModuleType.BillOfLading, searchAttr, subscriptions);

        assertNotNull(result);
        verify(networkParticipantService, times(1)).getSubscriptionIPF("200");
    }

    @Test
    @DisplayName("getSubscriptionResultSheet - with empty EDI actions - should return empty descriptions")
    void getSubscriptionResultSheet_withEmptyEDIActions_shouldReturnEmptyDescriptions() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setModuleType(ModuleType.Booking);
        sub1.setActions(Arrays.asList(
                Action.builder().actionType(ActionType.EMAIL).refId("test@test.com").build()
        ));
        List<Subscription> subscriptions = Arrays.asList(sub1);

        ResultSheet result = subscriptionsService.getSubscriptionResultSheet(
                ModuleType.Booking, searchAttr, subscriptions);

        assertNotNull(result);
        assertEquals(1, result.getResults().size());
    }

    // ==================== searchSubscriptions with module filter Tests ====================

    @Test
    @DisplayName("searchSubscriptions - with module filter - should add submodule entitlement")
    void searchSubscriptions_withModuleFilter_shouldAddSubmoduleEntitlement() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .module(ModuleType.Booking)
                .offset(0)
                .limit(10)
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setInttraCompanyId(1000);
        
        Set<Subscription> hashKeys = new HashSet<>();
        hashKeys.add(sub1);

        Subscriptions subscriptions = Subscriptions.builder()
                .total(1)
                .offSet(0)
                .batchSize(1)
                .results(Arrays.asList(sub1))
                .build();

        NetworkParticipant np = NetworkParticipant.builder().id(101).inttraCompanyId(1000).build();
        Map<String, String> subModuleEntitlements = new HashMap<>();
        subModuleEntitlements.put("Feature1", "true");

        when(subscriptionsDao.getSubscriptionExportHashValues(any(SubscriptionSearchAttributes.class)))
                .thenReturn(Arrays.asList(sub1));
        when(subscriptionsDao.getSubscriptionDetailsForExport(anyList(), any(SubscriptionSearchAttributes.class)))
                .thenReturn(subscriptions);
        when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(1000))
                .thenReturn(Optional.of(np));
        when(networkParticipantService.getSubModuleEntitlements(
                com.inttra.mercury.networkparticipant.model.ModuleType.Booking, 101))
                .thenReturn(subModuleEntitlements);

        Subscriptions result = subscriptionsService.searchSubscriptions(searchAttr);

        assertNotNull(result);
        assertNotNull(result.getResults().get(0).getReadOnlyConfigurations());
        assertEquals("true", result.getResults().get(0).getReadOnlyConfigurations().get("Feature1"));
    }

    @Test
    @DisplayName("searchSubscriptions - without module filter and null module - should process all modules")
    void searchSubscriptions_withoutModuleFilterAndNullModule_shouldProcessAllModules() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .module(null)
                .offset(0)
                .limit(10)
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setInttraCompanyId(1000);
        sub1.setModuleType(ModuleType.Booking);
        
        Subscriptions subscriptions = Subscriptions.builder()
                .total(1)
                .offSet(0)
                .batchSize(1)
                .results(Arrays.asList(sub1))
                .build();

        NetworkParticipant np = NetworkParticipant.builder().id(101).inttraCompanyId(1000).build();
        Map<String, String> subModuleEntitlements = new HashMap<>();
        subModuleEntitlements.put("Feature1", "true");

        when(subscriptionsDao.getSubscriptionExportHashValues(any(SubscriptionSearchAttributes.class)))
                .thenReturn(Arrays.asList(sub1));
        when(subscriptionsDao.getSubscriptionDetailsForExport(anyList(), any(SubscriptionSearchAttributes.class)))
                .thenReturn(subscriptions);
        when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(1000))
                .thenReturn(Optional.of(np));
        when(networkParticipantService.getSubModuleEntitlements(
                any(com.inttra.mercury.networkparticipant.model.ModuleType.class), eq(101)))
                .thenReturn(subModuleEntitlements);

        Subscriptions result = subscriptionsService.searchSubscriptions(searchAttr);

        assertNotNull(result);
    }

    @Test
    @DisplayName("searchSubscriptions - with subscription different module - should not add submodule for wrong module")
    void searchSubscriptions_withSubscriptionDifferentModule_shouldNotAddSubmoduleForWrongModule() {
        SubscriptionSearchAttributes searchAttr = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .module(ModuleType.Booking)
                .offset(0)
                .limit(10)
                .build();

        Subscription sub1 = createBasicSubscription();
        sub1.setInttraCompanyId(1000);
        sub1.setModuleType(ModuleType.ShippingInstruction); // Different module
        
        Subscriptions subscriptions = Subscriptions.builder()
                .total(1)
                .offSet(0)
                .batchSize(1)
                .results(Arrays.asList(sub1))
                .build();

        NetworkParticipant np = NetworkParticipant.builder().id(101).inttraCompanyId(1000).build();

        when(subscriptionsDao.getSubscriptionExportHashValues(any(SubscriptionSearchAttributes.class)))
                .thenReturn(Arrays.asList(sub1));
        when(subscriptionsDao.getSubscriptionDetailsForExport(anyList(), any(SubscriptionSearchAttributes.class)))
                .thenReturn(subscriptions);
        when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(1000))
                .thenReturn(Optional.of(np));

        Subscriptions result = subscriptionsService.searchSubscriptions(searchAttr);

        assertNotNull(result);
        // Should not call getSubModuleEntitlements because module doesn't match
        verify(networkParticipantService, never()).getSubModuleEntitlements(
                any(com.inttra.mercury.networkparticipant.model.ModuleType.class), anyInt());
    }

    // ==================== Helper Methods ====================

    private InttraPrincipal createTestPrincipal() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("testUser");
        principal.setCompanyId(1000);
        return principal;
    }

    private Subscription createBasicSubscription() {
        Action emailAction = Action.builder()
                .actionType(ActionType.EMAIL)
                .refId("test@inttra.com")
                .build();

        return Subscription.builder()
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(1000)
                .moduleType(ModuleType.Booking)
                .contextCode(ContextCode.requestBooking)
                .activeFlag(true)
                .actions(Arrays.asList(emailAction))
                .build();
    }
}
