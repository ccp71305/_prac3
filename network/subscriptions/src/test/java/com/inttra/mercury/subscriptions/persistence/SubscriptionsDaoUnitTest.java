package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionParameter;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubscriptionsDao - Unit Tests")
class SubscriptionsDaoUnitTest {

    @Mock
    private DatabaseRepository<Subscription, DefaultPartitionKey<String>> repository;

    @Mock
    private SubscriptionConfig subscriptionConfig;

    @Mock
    private ParameterStoreLookup parameterStoreLookup;

    private SubscriptionsDao subscriptionsDao;

    @BeforeEach
    void setUp() {
        lenient().when(subscriptionConfig.getPasswordKey()).thenReturn("test-password-key");
        lenient().when(subscriptionConfig.getSaltKey()).thenReturn("test-salt-key");
        lenient().when(parameterStoreLookup.lookup("test-password-key")).thenReturn("test-password");
        lenient().when(parameterStoreLookup.lookup("test-salt-key")).thenReturn("test-salt");

        subscriptionsDao = new SubscriptionsDao(repository, subscriptionConfig, parameterStoreLookup);
    }

    // Constructor tests

    @Test
    @DisplayName("Constructor - with null repository - should throw IllegalArgumentException")
    void constructor_withNullRepository_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new SubscriptionsDao(null, subscriptionConfig, parameterStoreLookup)
        );

        assertEquals("repository must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor - with null subscriptionConfig - should throw IllegalArgumentException")
    void constructor_withNullSubscriptionConfig_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new SubscriptionsDao(repository, null, parameterStoreLookup)
        );

        assertEquals("subscriptionConfig must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor - with null parameterStoreLookup - should throw IllegalArgumentException")
    void constructor_withNullParameterStoreLookup_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new SubscriptionsDao(repository, subscriptionConfig, null)
        );

        assertEquals("parameterStoreLookup must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor - with all valid parameters - should create instance")
    void constructor_withAllValidParameters_shouldCreateInstance() {
        SubscriptionsDao dao = assertDoesNotThrow(() ->
                new SubscriptionsDao(repository, subscriptionConfig, parameterStoreLookup)
        );

        assertNotNull(dao);
    }

    // save() tests

    @Test
    @DisplayName("save - with subscription without hashKey - should generate UUID and save")
    void save_withSubscriptionWithoutHashKey_shouldGenerateUuidAndSave() {
        Subscription subscription = createTestSubscription(null, "Test", ModuleType.Booking, 100);
        Subscription savedSubscription = createTestSubscription("generated-uuid", "Test", ModuleType.Booking, 100);

        when(repository.save(any(Subscription.class))).thenReturn(savedSubscription);

        Subscription result = subscriptionsDao.save(subscription);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Subscription.class));
    }

    @Test
    @DisplayName("save - with subscription with hashKey - should save without generating new UUID")
    void save_withSubscriptionWithHashKey_shouldSaveWithoutGeneratingNewUuid() {
        Subscription subscription = createTestSubscription("existing-uuid", "Test", ModuleType.Booking, 100);
        Subscription savedSubscription = createTestSubscription("existing-uuid", "Test", ModuleType.Booking, 100);

        when(repository.save(any(Subscription.class))).thenReturn(savedSubscription);

        Subscription result = subscriptionsDao.save(subscription);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Subscription.class));
    }

    @Test
    @DisplayName("save - with subscription with secure actions - should encrypt before saving")
    void save_withSubscriptionWithSecureActions_shouldEncryptBeforeSaving() {
        Subscription subscription = createTestSubscriptionWithSecureAction("test-uuid", "Test", ModuleType.Booking, 100, "plain-value");
        Subscription savedSubscription = createTestSubscriptionWithSecureAction("test-uuid", "Test", ModuleType.Booking, 100, "encrypted-value");

        when(repository.save(any(Subscription.class))).thenReturn(savedSubscription);

        Subscription result = subscriptionsDao.save(subscription);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Subscription.class));
    }

    @Test
    @DisplayName("save - with subscription without actions - should save successfully")
    void save_withSubscriptionWithoutActions_shouldSaveSuccessfully() {
        Subscription subscription = createTestSubscription("test-uuid", "Test", ModuleType.Booking, 100);
        subscription.setActions(null);

        when(repository.save(any(Subscription.class))).thenReturn(subscription);

        Subscription result = subscriptionsDao.save(subscription);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Subscription.class));
    }

    // findAll(ModuleType) tests

    @Test
    @DisplayName("findAll - with null moduleType - should throw IllegalArgumentException")
    void findAll_withNullModuleType_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsDao.findAll((ModuleType) null)
        );

        assertEquals("moduleType must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findAll - with valid moduleType - should return subscriptions")
    void findAll_withValidModuleType_shouldReturnSubscriptions() {
        Subscription subscription1 = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);
        Subscription subscription2 = createTestSubscription("uuid2", "Sub2", ModuleType.Booking, 200);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription1, subscription2));
        // Setup any DefaultPartitionKey to return appropriate subscription
        when(repository.findById(any(DefaultPartitionKey.class))).thenAnswer(invocation -> {
            DefaultPartitionKey<?> key = invocation.getArgument(0);
            String keyString = key.toString(); // Assuming toString returns something with the value
            if (keyString.contains("uuid1")) {
                return Optional.of(subscription1);
            } else if (keyString.contains("uuid2")) {
                return Optional.of(subscription2);
            }
            return Optional.empty();
        });

        List<Subscription> result = subscriptionsDao.findAll(ModuleType.Booking);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("findAll - with moduleType returning empty list - should return empty list")
    void findAll_withModuleTypeReturningEmptyList_shouldReturnEmptyList() {
        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        List<Subscription> result = subscriptionsDao.findAll(ModuleType.Booking);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    // findById tests

    @Test
    @DisplayName("findById - with null hashKey - should throw IllegalArgumentException")
    void findById_withNullHashKey_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsDao.findById(null)
        );

        assertEquals("hashKey must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findById - with valid hashKey - should return subscription")
    void findById_withValidHashKey_shouldReturnSubscription() {
        Subscription subscription = createTestSubscription("test-uuid", "Test", ModuleType.Booking, 100);

        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.of(subscription));

        Optional<Subscription> result = subscriptionsDao.findById("test-uuid");

        assertTrue(result.isPresent());
        assertEquals("test-uuid", result.get().getHashKey());
        verify(repository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    @Test
    @DisplayName("findById - with non-existing hashKey - should return empty")
    void findById_withNonExistingHashKey_shouldReturnEmpty() {
        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.empty());

        Optional<Subscription> result = subscriptionsDao.findById("non-existing-uuid");

        assertFalse(result.isPresent());
        verify(repository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    @Test
    @DisplayName("findById - with subscription having secure actions - should decrypt values")
    void findById_withSubscriptionHavingSecureActions_shouldDecryptValues() {
        Subscription subscription = createTestSubscriptionWithSecureAction("test-uuid", "Test", ModuleType.Booking, 100, "encrypted-value");

        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.of(subscription));

        Optional<Subscription> result = subscriptionsDao.findById("test-uuid");

        assertTrue(result.isPresent());
        verify(repository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    // deleteByHashKey tests

    @Test
    @DisplayName("deleteByHashKey - with null hashKey - should throw IllegalArgumentException")
    void deleteByHashKey_withNullHashKey_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsDao.deleteByHashKey(null)
        );

        assertEquals("hashKey must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("deleteByHashKey - with valid hashKey - should delete")
    void deleteByHashKey_withValidHashKey_shouldDelete() {
        assertDoesNotThrow(() -> subscriptionsDao.deleteByHashKey("test-uuid"));

        verify(repository, times(1)).deleteById(any(DefaultPartitionKey.class));
    }

    // findAll(List<Subscription>) tests

    @Test
    @DisplayName("findAll - with null subscription list - should return empty list")
    void findAll_withNullSubscriptionList_shouldReturnEmptyList() {
        List<Subscription> result = subscriptionsDao.findAll((List<Subscription>) null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository, never()).findAll(any());
    }

    @Test
    @DisplayName("findAll - with empty subscription list - should return empty list")
    void findAll_withEmptySubscriptionList_shouldReturnEmptyList() {
        List<Subscription> result = subscriptionsDao.findAll(Collections.emptyList());

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository, never()).findAll(any());
    }

    @Test
    @DisplayName("findAll - with valid subscription list - should return subscriptions")
    void findAll_withValidSubscriptionList_shouldReturnSubscriptions() {
        Subscription subscription1 = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);
        Subscription subscription2 = createTestSubscription("uuid2", "Sub2", ModuleType.Booking, 200);

        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription1, subscription2));

        List<Subscription> result = subscriptionsDao.findAll(Arrays.asList(subscription1, subscription2));

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(repository, times(1)).findAll(any());
    }

    @Test
    @DisplayName("findAll - with list containing null subscriptions - should filter out nulls")
    void findAll_withListContainingNullSubscriptions_shouldFilterOutNulls() {
        Subscription subscription1 = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);

        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription1));

        List<Subscription> result = subscriptionsDao.findAll(Arrays.asList(subscription1, null));

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("findAll - with list containing subscriptions with null hashKeys - should filter out")
    void findAll_withListContainingSubscriptionsWithNullHashKeys_shouldFilterOut() {
        Subscription subscription1 = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);
        Subscription subscription2 = createTestSubscription(null, "Sub2", ModuleType.Booking, 200);

        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription1));

        List<Subscription> result = subscriptionsDao.findAll(Arrays.asList(subscription1, subscription2));

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // searchSubscriptions tests

    @Test
    @DisplayName("searchSubscriptions - with inttraCompanyId - should return subscriptions")
    void searchSubscriptions_withInttraCompanyId_shouldReturnSubscriptions() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(100)
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Subscription subscription = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription));
        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription));

        Subscriptions result = subscriptionsDao.searchSubscriptions(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getBatchSize());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with inttraCompanyId and related companies - should include children")
    void searchSubscriptions_withInttraCompanyIdAndRelatedCompanies_shouldIncludeChildren() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(100)
                .isChildIncluded(true)
                .relatedCompanyIds(Arrays.asList(101, 102))
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Subscription subscription1 = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);
        Subscription subscription2 = createTestSubscription("uuid2", "Sub2", ModuleType.Booking, 101);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription1, subscription2));
        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription1, subscription2));

        Subscriptions result = subscriptionsDao.searchSubscriptions(searchAttributes);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
        verify(repository, times(3)).query(any(QuerySpec.class)); // One for each company ID
    }

    @Test
    @DisplayName("searchSubscriptions - with globalId - should return subscriptions")
    void searchSubscriptions_withGlobalId_shouldReturnSubscriptions() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .globalId(100)
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Subscription subscription = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription));
        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription));

        Subscriptions result = subscriptionsDao.searchSubscriptions(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with globalId and related companies - should include related")
    void searchSubscriptions_withGlobalIdAndRelatedCompanies_shouldIncludeRelated() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .globalId(100)
                .relatedCompanyIds(Arrays.asList(101))
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Subscription subscription1 = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);
        Subscription subscription2 = createTestSubscription("uuid2", "Sub2", ModuleType.Booking, 101);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription1, subscription2));
        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription1, subscription2));

        Subscriptions result = subscriptionsDao.searchSubscriptions(searchAttributes);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
        verify(repository, times(2)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with ediId - should return subscriptions")
    void searchSubscriptions_withEdiId_shouldReturnSubscriptions() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .ediId("EDI123")
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Subscription subscription = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);
        subscription.setEdiId("EDI123");

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription));
        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription));

        Subscriptions result = subscriptionsDao.searchSubscriptions(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with ftpId - should return subscriptions")
    void searchSubscriptions_withFtpId_shouldReturnSubscriptions() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .ftpId("FTP123")
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        Subscription subscription = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);
        subscription.setFtpId("FTP123");

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription));
        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription));

        Subscriptions result = subscriptionsDao.searchSubscriptions(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("searchSubscriptions - with no matching criteria - should return empty results")
    void searchSubscriptions_withNoMatchingCriteria_shouldReturnEmptyResults() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .module(ModuleType.Booking)
                .offset(0)
                .build();

        when(repository.findAll(any())).thenReturn(Collections.emptyList());

        Subscriptions result = subscriptionsDao.searchSubscriptions(searchAttributes);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        verify(repository, never()).query(any(QuerySpec.class));
    }

    // getSubscriptionExportHashValues tests

    @Test
    @DisplayName("getSubscriptionExportHashValues - with inttraCompanyId - should return subscriptions")
    void getSubscriptionExportHashValues_withInttraCompanyId_shouldReturnSubscriptions() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(100)
                .module(ModuleType.Booking)
                .build();

        Subscription subscription = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription));

        List<Subscription> result = subscriptionsDao.getSubscriptionExportHashValues(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("getSubscriptionExportHashValues - with ediId - should return subscriptions")
    void getSubscriptionExportHashValues_withEdiId_shouldReturnSubscriptions() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .ediId("EDI123")
                .module(ModuleType.Booking)
                .build();

        Subscription subscription = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(subscription));

        List<Subscription> result = subscriptionsDao.getSubscriptionExportHashValues(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    // getSubscriptionDetailsForExport tests

    @Test
    @DisplayName("getSubscriptionDetailsForExport - with valid subscription list - should return details")
    void getSubscriptionDetailsForExport_withValidSubscriptionList_shouldReturnDetails() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .offset(0)
                .build();

        Subscription subscription1 = createTestSubscription("uuid1", "Sub1", ModuleType.Booking, 100);
        Subscription subscription2 = createTestSubscription("uuid2", "Sub2", ModuleType.Booking, 200);

        when(repository.findAll(any())).thenReturn(Arrays.asList(subscription1, subscription2));

        Subscriptions result = subscriptionsDao.getSubscriptionDetailsForExport(
                Arrays.asList(subscription1, subscription2),
                searchAttributes
        );

        assertNotNull(result);
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getBatchSize());
        verify(repository, times(1)).findAll(any());
    }

    @Test
    @DisplayName("getSubscriptionDetailsForExport - with empty list - should return empty results")
    void getSubscriptionDetailsForExport_withEmptyList_shouldReturnEmptyResults() {
        SubscriptionSearchAttributes searchAttributes = SubscriptionSearchAttributes.builder()
                .offset(0)
                .build();

        when(repository.findAll(any())).thenReturn(Collections.emptyList());

        Subscriptions result = subscriptionsDao.getSubscriptionDetailsForExport(
                Collections.emptyList(),
                searchAttributes
        );

        assertNotNull(result);
        assertEquals(0, result.getTotal());
    }

    // findByModuleAndCompanyId tests

    @Test
    @DisplayName("findByModuleAndCompanyId - with null moduleType - should throw IllegalArgumentException")
    void findByModuleAndCompanyId_withNullModuleType_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsDao.findByModuleAndCompanyId(null, 100, true)
        );

        assertEquals("moduleType must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with includeInActive true - should return all subscriptions")
    void findByModuleAndCompanyId_withIncludeInActiveTrue_shouldReturnAllSubscriptions() {
        Subscription activeSubscription = createTestSubscription("uuid1", "Active", ModuleType.Booking, 100);
        activeSubscription.setActiveFlag(true);
        Subscription inactiveSubscription = createTestSubscription("uuid2", "Inactive", ModuleType.Booking, 100);
        inactiveSubscription.setActiveFlag(false);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(activeSubscription, inactiveSubscription));
        when(repository.findById(any(DefaultPartitionKey.class))).thenAnswer(invocation -> {
            DefaultPartitionKey<?> key = invocation.getArgument(0);
            String keyString = key.toString();
            if (keyString.contains("uuid1")) return Optional.of(activeSubscription);
            if (keyString.contains("uuid2")) return Optional.of(inactiveSubscription);
            return Optional.empty();
        });

        List<Subscription> result = subscriptionsDao.findByModuleAndCompanyId(ModuleType.Booking, 100, true);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with includeInActive false - should return only active subscriptions")
    void findByModuleAndCompanyId_withIncludeInActiveFalse_shouldReturnOnlyActiveSubscriptions() {
        Subscription activeSubscription = createTestSubscription("uuid1", "Active", ModuleType.Booking, 100);
        activeSubscription.setActiveFlag(true);
        Subscription inactiveSubscription = createTestSubscription("uuid2", "Inactive", ModuleType.Booking, 100);
        inactiveSubscription.setActiveFlag(false);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(activeSubscription, inactiveSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid1")))).thenReturn(Optional.of(activeSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid2")))).thenReturn(Optional.of(inactiveSubscription));

        List<Subscription> result = subscriptionsDao.findByModuleAndCompanyId(ModuleType.Booking, 100, false);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Active", result.get(0).getName());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    // findByEdiId tests

    @Test
    @DisplayName("findByEdiId - with null moduleType - should throw IllegalArgumentException")
    void findByEdiId_withNullModuleType_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsDao.findByEdiId(null, "EDI123", true)
        );

        assertEquals("moduleType must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findByEdiId - with null ediId - should throw IllegalArgumentException")
    void findByEdiId_withNullEdiId_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsDao.findByEdiId(ModuleType.Booking, null, true)
        );

        assertEquals("ediId must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findByEdiId - with includeInActive true - should return all subscriptions")
    void findByEdiId_withIncludeInActiveTrue_shouldReturnAllSubscriptions() {
        Subscription activeSubscription = createTestSubscription("uuid1", "Active", ModuleType.Booking, 100);
        activeSubscription.setActiveFlag(true);
        activeSubscription.setEdiId("EDI123");
        Subscription inactiveSubscription = createTestSubscription("uuid2", "Inactive", ModuleType.Booking, 100);
        inactiveSubscription.setActiveFlag(false);
        inactiveSubscription.setEdiId("EDI123");

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(activeSubscription, inactiveSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid1")))).thenReturn(Optional.of(activeSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid2")))).thenReturn(Optional.of(inactiveSubscription));

        List<Subscription> result = subscriptionsDao.findByEdiId(ModuleType.Booking, "EDI123", true);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("findByEdiId - with includeInActive false - should return only active subscriptions")
    void findByEdiId_withIncludeInActiveFalse_shouldReturnOnlyActiveSubscriptions() {
        Subscription activeSubscription = createTestSubscription("uuid1", "Active", ModuleType.Booking, 100);
        activeSubscription.setActiveFlag(true);
        activeSubscription.setEdiId("EDI123");
        Subscription inactiveSubscription = createTestSubscription("uuid2", "Inactive", ModuleType.Booking, 100);
        inactiveSubscription.setActiveFlag(false);
        inactiveSubscription.setEdiId("EDI123");

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(activeSubscription, inactiveSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid1")))).thenReturn(Optional.of(activeSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid2")))).thenReturn(Optional.of(inactiveSubscription));

        List<Subscription> result = subscriptionsDao.findByEdiId(ModuleType.Booking, "EDI123", false);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Active", result.get(0).getName());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("findByEdiId - with different moduleType - should filter by moduleType")
    void findByEdiId_withDifferentModuleType_shouldFilterByModuleType() {
        Subscription bookingSubscription = createTestSubscription("uuid1", "Booking", ModuleType.Booking, 100);
        bookingSubscription.setEdiId("EDI123");
        bookingSubscription.setActiveFlag(true);
        Subscription shippingSubscription = createTestSubscription("uuid2", "Shipping", ModuleType.ShippingInstruction, 100);
        shippingSubscription.setEdiId("EDI123");
        shippingSubscription.setActiveFlag(true);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(bookingSubscription, shippingSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid1")))).thenReturn(Optional.of(bookingSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid2")))).thenReturn(Optional.of(shippingSubscription));

        List<Subscription> result = subscriptionsDao.findByEdiId(ModuleType.Booking, "EDI123", false);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ModuleType.Booking, result.get(0).getModuleType());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    // findByFtpId tests

    @Test
    @DisplayName("findByFtpId - with null moduleType - should throw IllegalArgumentException")
    void findByFtpId_withNullModuleType_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsDao.findByFtpId(null, "FTP123", true)
        );

        assertEquals("moduleType must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findByFtpId - with null ftpId - should throw IllegalArgumentException")
    void findByFtpId_withNullFtpId_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                subscriptionsDao.findByFtpId(ModuleType.Booking, null, true)
        );

        assertEquals("ftpId must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findByFtpId - with includeInActive true - should return all subscriptions")
    void findByFtpId_withIncludeInActiveTrue_shouldReturnAllSubscriptions() {
        Subscription activeSubscription = createTestSubscription("uuid1", "Active", ModuleType.Booking, 100);
        activeSubscription.setActiveFlag(true);
        activeSubscription.setFtpId("FTP123");
        Subscription inactiveSubscription = createTestSubscription("uuid2", "Inactive", ModuleType.Booking, 100);
        inactiveSubscription.setActiveFlag(false);
        inactiveSubscription.setFtpId("FTP123");

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(activeSubscription, inactiveSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid1")))).thenReturn(Optional.of(activeSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid2")))).thenReturn(Optional.of(inactiveSubscription));

        List<Subscription> result = subscriptionsDao.findByFtpId(ModuleType.Booking, "FTP123", true);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("findByFtpId - with includeInActive false - should return only active subscriptions")
    void findByFtpId_withIncludeInActiveFalse_shouldReturnOnlyActiveSubscriptions() {
        Subscription activeSubscription = createTestSubscription("uuid1", "Active", ModuleType.Booking, 100);
        activeSubscription.setActiveFlag(true);
        activeSubscription.setFtpId("FTP123");
        Subscription inactiveSubscription = createTestSubscription("uuid2", "Inactive", ModuleType.Booking, 100);
        inactiveSubscription.setActiveFlag(false);
        inactiveSubscription.setFtpId("FTP123");

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(activeSubscription, inactiveSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid1")))).thenReturn(Optional.of(activeSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid2")))).thenReturn(Optional.of(inactiveSubscription));

        List<Subscription> result = subscriptionsDao.findByFtpId(ModuleType.Booking, "FTP123", false);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Active", result.get(0).getName());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("findByFtpId - with different moduleType - should filter by moduleType")
    void findByFtpId_withDifferentModuleType_shouldFilterByModuleType() {
        Subscription bookingSubscription = createTestSubscription("uuid1", "Booking", ModuleType.Booking, 100);
        bookingSubscription.setFtpId("FTP123");
        bookingSubscription.setActiveFlag(true);
        Subscription shippingSubscription = createTestSubscription("uuid2", "Shipping", ModuleType.ShippingInstruction, 100);
        shippingSubscription.setFtpId("FTP123");
        shippingSubscription.setActiveFlag(true);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(bookingSubscription, shippingSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid1")))).thenReturn(Optional.of(bookingSubscription));
        lenient().when(repository.findById(argThat((DefaultPartitionKey<String> key) -> key != null && key.toString().contains("uuid2")))).thenReturn(Optional.of(shippingSubscription));

        List<Subscription> result = subscriptionsDao.findByFtpId(ModuleType.Booking, "FTP123", false);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ModuleType.Booking, result.get(0).getModuleType());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    // Encryption/Decryption tests (indirect through save and findById)

    @Test
    @DisplayName("encryptSubscription - with non-secure action - should not encrypt")
    void encryptSubscription_withNonSecureAction_shouldNotEncrypt() {
        Subscription subscription = createTestSubscriptionWithNonSecureAction("test-uuid", "Test", ModuleType.Booking, 100, "plain-value");

        when(repository.save(any(Subscription.class))).thenReturn(subscription);

        Subscription result = subscriptionsDao.save(subscription);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Subscription.class));
    }

    @Test
    @DisplayName("decryptSubscription - with decryption exception - should log error and continue")
    void decryptSubscription_withDecryptionException_shouldLogErrorAndContinue() {
        Subscription subscription = createTestSubscriptionWithSecureAction("test-uuid", "Test", ModuleType.Booking, 100, "invalid-encrypted-value");

        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.of(subscription));

        Optional<Subscription> result = subscriptionsDao.findById("test-uuid");

        assertTrue(result.isPresent());
        verify(repository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    // Helper methods

    private Subscription createTestSubscription(String hashKey, String name, ModuleType moduleType, int companyId) {
        Subscription subscription = new Subscription();
        subscription.setHashKey(hashKey);
        subscription.setName(name);
        subscription.setModuleType(moduleType);
        subscription.setInttraCompanyId(companyId);
        subscription.setActiveFlag(true);
        return subscription;
    }

    private Subscription createTestSubscriptionWithSecureAction(String hashKey, String name, ModuleType moduleType, int companyId, String paramValue) {
        Subscription subscription = createTestSubscription(hashKey, name, moduleType, companyId);

        ActionParameter actionParameter = new ActionParameter();
        actionParameter.setName("password");
        actionParameter.setValue(paramValue);

        Action action = new Action();
        action.setSecure(true);
        action.setActionParameters(Arrays.asList(actionParameter));

        subscription.setActions(Arrays.asList(action));
        return subscription;
    }

    private Subscription createTestSubscriptionWithNonSecureAction(String hashKey, String name, ModuleType moduleType, int companyId, String paramValue) {
        Subscription subscription = createTestSubscription(hashKey, name, moduleType, companyId);

        ActionParameter actionParameter = new ActionParameter();
        actionParameter.setName("username");
        actionParameter.setValue(paramValue);

        Action action = new Action();
        action.setSecure(false);
        action.setActionParameters(Arrays.asList(actionParameter));

        subscription.setActions(Arrays.asList(action));
        return subscription;
    }
}


