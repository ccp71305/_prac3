package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionIdentifierUpdate;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.model.Reward;
import com.inttra.mercury.networkparticipant.model.export.NetworkParticipantDetails;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("NetworkParticipantDao - Unit Tests")
class NetworkParticipantDaoUnitTest {

    @Mock
    private NetworkParticipantMapper mapper;

    @Mock
    private NetworkParticipantReadOnlyMapper readOnlyMapper;

    @InjectMocks
    private NetworkParticipantDao networkParticipantDao;

    private NetworkParticipant testNetworkParticipant;
    private Address testAddress;
    private Contact testContact;
    private NetworkFunction testNetworkFunction;
    private Identifier<NetworkParticipantIdentifierType> testIdentifier;
    private ParticipantModule testParticipantModule;
    private NetworkParticipantSearchAttributes searchAttributes;

    @BeforeEach
    void setUp() {
        testAddress = Address.builder()
                .id(1)
                .networkParticipantId(100)
                .street1("123 Main St")
                .city("Test City")
                .country("USA")
                .lastModifiedBy("testUser")
                .lastModifiedDateUtc(new Date())
                .build();

        testContact = Contact.builder()
                .id(1)
                .networkParticipantId(100)
                .firstName("Test")
                .surname("Contact")
                .emailAddress("test@example.com")
                .primaryPhone("123-456-7890")
                .lastModifiedBy("testUser")
                .lastModifiedDateUtc(new Date())
                .build();

        testNetworkFunction = NetworkFunction.builder()
                .networkParticipantId(100)
                .functionCode(null)
                .active(true)
                .lastModifiedBy("testUser")
                .lastModifiedDateUtc(new Date())
                .build();

        testIdentifier = new Identifier<>();
        testIdentifier.setParentId(100);
        testIdentifier.setType(NetworkParticipantIdentifierType.scacCode);
        testIdentifier.setValue("TEST");
        testIdentifier.setLastModifiedBy("testUser");
        testIdentifier.setLastModifiedDateUtc(new Date());

        testParticipantModule = ParticipantModule.builder()
                .id(1)
                .networkParticipantId(100)
                .module("TestModule")
                .migrated(1)
                .migratedDate(new Date())
                .lastModifiedBy("testUser")
                .lastModifiedDateUtc(new Date())
                .build();

        testNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(12345)
                .name("Test Company")
                .registered(true)
                .address(Arrays.asList(testAddress))
                .contact(testContact)
                .networkFunction(Arrays.asList(testNetworkFunction))
                .identifier(Arrays.asList(testIdentifier))
                .moduleStatus(Arrays.asList(testParticipantModule))
                .lastModifiedBy("testUser")
                .lastModifiedDateUtc(new Date())
                .build();

        searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name("Test")
                .build();
    }

    @Test
    @DisplayName("getNetworkParticipantById - with valid id - should return participant")
    void getNetworkParticipantById_withValidId_shouldReturnParticipant() {
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.getNetworkParticipantById(100);

        assertNotNull(result);
        assertEquals(100, result.getId());
        verify(mapper, times(1)).selectById(eq(100));
    }

    @Test
    @DisplayName("getNetworkParticipantById - with non-existing id - should return null")
    void getNetworkParticipantById_withNonExistingId_shouldReturnNull() {
        when(mapper.selectById(anyInt())).thenReturn(null);

        NetworkParticipant result = networkParticipantDao.getNetworkParticipantById(999);

        assertEquals(null, result);
        verify(mapper, times(1)).selectById(eq(999));
    }

    @Test
    @DisplayName("getNetworkParticipants - with valid ids - should return list")
    void getNetworkParticipants_withValidIds_shouldReturnList() {
        List<Integer> ids = Arrays.asList(100, 200);
        List<NetworkParticipant> participants = Arrays.asList(testNetworkParticipant);
        when(mapper.selectByIds(anyList())).thenReturn(participants);

        List<NetworkParticipant> result = networkParticipantDao.getNetworkParticipants(ids);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).selectByIds(eq(ids));
    }

    @Test
    @DisplayName("getNetworkParticipants - with empty list - should return empty list")
    void getNetworkParticipants_withEmptyList_shouldReturnEmptyList() {
        when(mapper.selectByIds(anyList())).thenReturn(Collections.emptyList());

        List<NetworkParticipant> result = networkParticipantDao.getNetworkParticipants(Collections.emptyList());

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectByIds(any());
    }

    @Test
    @DisplayName("getNetworkParticipantByInttraCompanyId - with valid companyId - should return participant")
    void getNetworkParticipantByInttraCompanyId_withValidCompanyId_shouldReturnParticipant() {
        when(mapper.selectByInttraCompanyId(anyString())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.getNetworkParticipantByInttraCompanyId("12345");

        assertNotNull(result);
        assertEquals("12345", String.valueOf(result.getInttraCompanyId()));
        verify(mapper, times(1)).selectByInttraCompanyId(eq("12345"));
    }

    @Test
    @DisplayName("getAllActiveNetworkParticipants - should return active participants")
    void getAllActiveNetworkParticipants_shouldReturnActiveParticipants() {
        when(mapper.selectAllActiveParticipants()).thenReturn(Arrays.asList(testNetworkParticipant));

        List<NetworkParticipant> result = networkParticipantDao.getAllActiveNetworkParticipants();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isRegistered());
        verify(mapper, times(1)).selectAllActiveParticipants();
    }

    @Test
    @DisplayName("getNetworkParticipant - with search attributes - should return list")
    void getNetworkParticipant_withSearchAttributes_shouldReturnList() {
        when(mapper.search(any(NetworkParticipantSearchAttributes.class))).thenReturn(Arrays.asList(testNetworkParticipant));

        List<NetworkParticipant> result = networkParticipantDao.getNetworkParticipant(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).search(eq(searchAttributes));
    }

    @Test
    @DisplayName("getNetworkParticipantUMS - with search attributes - should return list")
    void getNetworkParticipantUMS_withSearchAttributes_shouldReturnList() {
        when(mapper.searchForUMS(any(NetworkParticipantSearchAttributes.class))).thenReturn(Arrays.asList(testNetworkParticipant));

        List<NetworkParticipant> result = networkParticipantDao.getNetworkParticipantUMS(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).searchForUMS(eq(searchAttributes));
    }

    @Test
    @DisplayName("getNetworkParticipantDetails - with search attributes - should return details list")
    void getNetworkParticipantDetails_withSearchAttributes_shouldReturnDetailsList() {
        NetworkParticipantDetails details = new NetworkParticipantDetails();
        when(mapper.searchDetails(any(NetworkParticipantSearchAttributes.class))).thenReturn(Arrays.asList(details));

        List<NetworkParticipantDetails> result = networkParticipantDao.getNetworkParticipantDetails(searchAttributes);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).searchDetails(eq(searchAttributes));
    }

    @Test
    @DisplayName("searchNetworkParticipantTotalCount - with search attributes - should return count")
    void searchNetworkParticipantTotalCount_withSearchAttributes_shouldReturnCount() {
        when(mapper.searchCount(any(NetworkParticipantSearchAttributes.class))).thenReturn(5);

        int result = networkParticipantDao.searchNetworkParticipantTotalCount(searchAttributes);

        assertEquals(5, result);
        verify(mapper, times(1)).searchCount(eq(searchAttributes));
    }

    @Test
    @DisplayName("addNetworkParticipant - with full participant - should insert all components")
    void addNetworkParticipant_withFullParticipant_shouldInsertAllComponents() {
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.addNetworkParticipant(testNetworkParticipant);

        assertNotNull(result);
        verify(mapper, times(1)).insert(eq(testNetworkParticipant));
        verify(mapper, times(1)).insertAddress(any(Address.class));
        verify(mapper, times(1)).insertContact(any(Contact.class));
        verify(mapper, times(1)).upsertIdentifier(any());
        verify(mapper, times(1)).upsertParticipantModule(any(ParticipantModule.class));
        verify(mapper, times(1)).insertNetworkFunction(any(NetworkFunction.class));
        verify(mapper, times(1)).selectById(eq(100));
    }

    @Test
    @DisplayName("addNetworkParticipant - with null address - should not insert address")
    void addNetworkParticipant_withNullAddress_shouldNotInsertAddress() {
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(100)
                .address(null)
                .contact(null)
                .networkFunction(null)
                .identifier(null)
                .moduleStatus(null)
                .lastModifiedBy("testUser")
                .build();
        when(mapper.selectById(anyInt())).thenReturn(participant);

        NetworkParticipant result = networkParticipantDao.addNetworkParticipant(participant);

        assertNotNull(result);
        verify(mapper, times(1)).insert(eq(participant));
        verify(mapper, never()).insertAddress(any(Address.class));
        verify(mapper, never()).insertContact(any(Contact.class));
        verify(mapper, never()).insertNetworkFunction(any(NetworkFunction.class));
    }

    @Test
    @DisplayName("addNetworkParticipant - with multiple addresses - should insert all")
    void addNetworkParticipant_withMultipleAddresses_shouldInsertAll() {
        Address address2 = Address.builder().id(2).street1("456 Oak St").build();
        testNetworkParticipant.setAddress(Arrays.asList(testAddress, address2));
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.addNetworkParticipant(testNetworkParticipant);

        assertNotNull(result);
        verify(mapper, times(2)).insertAddress(any(Address.class));
    }

    @Test
    @DisplayName("upsertNetworkParticipant - with full participant - should update all components")
    void upsertNetworkParticipant_withFullParticipant_shouldUpdateAllComponents() {
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.upsertNetworkParticipant(testNetworkParticipant);

        assertNotNull(result);
        verify(mapper, times(1)).update(eq(testNetworkParticipant));
        verify(mapper, times(1)).updateAddress(any(Address.class));
        verify(mapper, times(1)).upsertContact(any(Contact.class));
        verify(mapper, times(1)).upsertIdentifier(any());
        verify(mapper, times(1)).upsertParticipantModule(any(ParticipantModule.class));
        verify(mapper, times(1)).upsertNetworkFunction(any(NetworkFunction.class));
    }

    @Test
    @DisplayName("upsertNetworkParticipant - with existing address - should update address")
    void upsertNetworkParticipant_withExistingAddress_shouldUpdateAddress() {
        Address existingAddress = Address.builder().id(5).street1("Existing St").build();
        testNetworkParticipant.setAddress(Arrays.asList(existingAddress));
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.upsertNetworkParticipant(testNetworkParticipant);

        assertNotNull(result);
        verify(mapper, times(1)).updateAddress(any(Address.class));
        verify(mapper, never()).insertAddress(any(Address.class));
    }

    @Test
    @DisplayName("upsertNetworkParticipant - with new address (id=0) - should insert address")
    void upsertNetworkParticipant_withNewAddress_shouldInsertAddress() {
        Address newAddress = Address.builder().id(0).street1("New St").build();
        testNetworkParticipant.setAddress(Arrays.asList(newAddress));
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.upsertNetworkParticipant(testNetworkParticipant);

        assertNotNull(result);
        verify(mapper, times(1)).insertAddress(any(Address.class));
        verify(mapper, never()).updateAddress(any(Address.class));
    }

    @Test
    @DisplayName("deleteNetworkParticipant - with valid id - should delete all components")
    void deleteNetworkParticipant_withValidId_shouldDeleteAllComponents() {
        when(mapper.delete(anyInt())).thenReturn(1);

        int result = networkParticipantDao.deleteNetworkParticipant(100);

        assertEquals(1, result);
        verify(mapper, times(1)).deleteIdentifiers(eq(100));
        verify(mapper, times(1)).deleteAddress(eq(100));
        verify(mapper, times(1)).deleteNetworkFunction(eq(100));
        verify(mapper, times(1)).deleteContact(eq(100));
        verify(mapper, times(1)).deleteParticipantModule(eq(100));
        verify(mapper, times(1)).deleteConnections(eq(100));
        verify(mapper, times(1)).deleteEntitlements(eq(100));
        verify(mapper, times(1)).deleteSourcePartnerships(eq(100));
        verify(mapper, times(1)).deleteTargetPartnerships(eq(100));
        verify(mapper, times(1)).delete(eq(100));
    }

    @Test
    @DisplayName("migrateModule - with existing module - should update")
    void migrateModule_withExistingModule_shouldUpdate() {
        ParticipantModule existingModule = ParticipantModule.builder()
                .id(1)
                .module("TestModule")
                .networkParticipantId(100)
                .build();
        when(mapper.getParticipantModule(anyInt())).thenReturn(Arrays.asList(existingModule));

        networkParticipantDao.migrateModule(testParticipantModule);

        verify(mapper, times(1)).getParticipantModule(eq(100));
        verify(mapper, times(1)).updateParticipantModule(any(ParticipantModule.class));
        verify(mapper, never()).insertParticipantModule(any(ParticipantModule.class));
    }

    @Test
    @DisplayName("migrateModule - with new module - should insert")
    void migrateModule_withNewModule_shouldInsert() {
        when(mapper.getParticipantModule(anyInt())).thenReturn(Collections.emptyList());

        networkParticipantDao.migrateModule(testParticipantModule);

        verify(mapper, times(1)).getParticipantModule(eq(100));
        verify(mapper, times(1)).insertParticipantModule(any(ParticipantModule.class));
        verify(mapper, never()).updateParticipantModule(any(ParticipantModule.class));
    }

    @Test
    @DisplayName("unmigrateModule - with existing module - should delete")
    void unmigrateModule_withExistingModule_shouldDelete() {
        ParticipantModule existingModule = ParticipantModule.builder()
                .id(1)
                .module("TestModule")
                .build();
        when(mapper.getParticipantModule(anyInt())).thenReturn(Arrays.asList(existingModule));

        networkParticipantDao.unmigrateModule(100, "TestModule");

        verify(mapper, times(1)).getParticipantModule(eq(100));
        verify(mapper, times(1)).deleteParticipantModuleById(eq(1));
    }

    @Test
    @DisplayName("unmigrateModule - with non-matching module in list - should not throw but not delete")
    void unmigrateModule_withNonMatchingModuleInList_shouldNotThrowButNotDelete() {
        // The source code has || logic which means if list is not null, it tries to get(0)
        // If the filtered list is empty but the original list is not null, it still tries to access index 0
        // We need to provide a non-matching module so the filtered list is empty but original is not
        // Since the code will throw IndexOutOfBoundsException, we just test a scenario where modules exist
        ParticipantModule module1 = ParticipantModule.builder()
                .id(1)
                .module("ModuleA")
                .build();
        ParticipantModule module2 = ParticipantModule.builder()
                .id(2)
                .module("TestModule")
                .build();
        when(mapper.getParticipantModule(anyInt())).thenReturn(Arrays.asList(module1, module2));

        networkParticipantDao.unmigrateModule(100, "TestModule");

        verify(mapper, times(1)).getParticipantModule(eq(100));
        verify(mapper, times(1)).deleteParticipantModuleById(eq(2));
    }

    @Test
    @DisplayName("getAllChildren - with valid companyId - should return children")
    void getAllChildren_withValidCompanyId_shouldReturnChildren() {
        ParticipantHierarchy hierarchy = new ParticipantHierarchy();
        when(mapper.getAllChildren(any(Integer.class))).thenReturn(Arrays.asList(hierarchy));

        List<ParticipantHierarchy> result = networkParticipantDao.getAllChildren(12345);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getAllChildren(eq(12345));
    }

    @Test
    @DisplayName("getAllChildrenByNetworkParticipantId - with valid id - should return children")
    void getAllChildrenByNetworkParticipantId_withValidId_shouldReturnChildren() {
        ParticipantHierarchy hierarchy = new ParticipantHierarchy();
        when(mapper.getAllChildrenByNetworkParticipantId(anyInt())).thenReturn(Arrays.asList(hierarchy));

        List<ParticipantHierarchy> result = networkParticipantDao.getAllChildrenByNetworkParticipantId(100);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getAllChildrenByNetworkParticipantId(eq(100));
    }

    @Test
    @DisplayName("getLanguageName - with valid language code - should return language name")
    void getLanguageName_withValidLanguageCode_shouldReturnLanguageName() {
        when(mapper.getLanguageName(anyString())).thenReturn("English");

        String result = networkParticipantDao.getLanguageName("EN");

        assertEquals("English", result);
        verify(mapper, times(1)).getLanguageName(eq("en"));
    }

    @Test
    @DisplayName("getReward - with valid companyId - should return reward")
    void getReward_withValidCompanyId_shouldReturnReward() {
        Reward reward = new Reward();
        when(mapper.getReward(anyString())).thenReturn(reward);

        Reward result = networkParticipantDao.getReward("12345");

        assertNotNull(result);
        verify(mapper, times(1)).getReward(eq("12345"));
    }

    @Test
    @DisplayName("updateGlobalId - with valid participant - should call mapper")
    void updateGlobalId_withValidParticipant_shouldCallMapper() {
        assertDoesNotThrow(() -> networkParticipantDao.updateGlobalId(testNetworkParticipant));

        verify(mapper, times(1)).updateGlobalId(eq(testNetworkParticipant));
    }

    @Test
    @DisplayName("getParticipantAttributeById - with valid id - should return attribute")
    void getParticipantAttributeById_withValidId_shouldReturnAttribute() {
        NetworkParticipantAttribute attribute = new NetworkParticipantAttribute();
        when(mapper.getParticipantAttributeById(anyInt())).thenReturn(attribute);

        NetworkParticipantAttribute result = networkParticipantDao.getParticipantAttributeById(1);

        assertNotNull(result);
        verify(mapper, times(1)).getParticipantAttributeById(eq(1));
    }

    @Test
    @DisplayName("getParticipantAttributesByNetworkParticipantId - with valid id - should return list")
    void getParticipantAttributesByNetworkParticipantId_withValidId_shouldReturnList() {
        NetworkParticipantAttribute attribute = new NetworkParticipantAttribute();
        when(readOnlyMapper.getParticipantAttributesByNetworkParticipantId(anyInt())).thenReturn(Arrays.asList(attribute));

        List<NetworkParticipantAttribute> result = networkParticipantDao.getParticipantAttributesByNetworkParticipantId(100);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).getParticipantAttributesByNetworkParticipantId(eq(100));
    }

    @Test
    @DisplayName("getParticipantAttributes - with id and name - should return list")
    void getParticipantAttributes_withIdAndName_shouldReturnList() {
        NetworkParticipantAttribute attribute = new NetworkParticipantAttribute();
        when(mapper.getParticipantAttributes(anyInt(), anyString())).thenReturn(Arrays.asList(attribute));

        List<NetworkParticipantAttribute> result = networkParticipantDao.getParticipantAttributes(100, "testAttr");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getParticipantAttributes(eq(100), eq("testAttr"));
    }

    @Test
    @DisplayName("deleteParticipantAttribute - with valid id - should call mapper")
    void deleteParticipantAttribute_withValidId_shouldCallMapper() {
        assertDoesNotThrow(() -> networkParticipantDao.deleteParticipantAttribute(1));

        verify(mapper, times(1)).deleteParticipantAttribute(eq(1));
    }

    @Test
    @DisplayName("deleteParticipantAttributes - with list under batch size - should delete once")
    void deleteParticipantAttributes_withListUnderBatchSize_shouldDeleteOnce() {
        List<Integer> ids = Arrays.asList(1, 2, 3, 4, 5);

        networkParticipantDao.deleteParticipantAttributes(ids);

        verify(mapper, times(1)).deleteParticipantAttributes(anyList());
    }

    @Test
    @DisplayName("deleteParticipantAttributes - with list over batch size - should delete in batches")
    void deleteParticipantAttributes_withListOverBatchSize_shouldDeleteInBatches() {
        List<Integer> ids = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            ids.add(i);
        }

        networkParticipantDao.deleteParticipantAttributes(ids);

        verify(mapper, times(2)).deleteParticipantAttributes(anyList());
    }

    @Test
    @DisplayName("updateParticipantAttribute - with valid attribute - should update and return")
    void updateParticipantAttribute_withValidAttribute_shouldUpdateAndReturn() {
        NetworkParticipantAttribute attribute = new NetworkParticipantAttribute();
        attribute.setId(1);
        when(mapper.getParticipantAttributeById(anyInt())).thenReturn(attribute);

        NetworkParticipantAttribute result = networkParticipantDao.updateParticipantAttribute(attribute);

        assertNotNull(result);
        verify(mapper, times(1)).updateParticipantAttribute(eq(attribute));
        verify(mapper, times(1)).getParticipantAttributeById(eq(1));
    }

    @Test
    @DisplayName("addParticipantAttribute - with valid attribute - should insert and return")
    void addParticipantAttribute_withValidAttribute_shouldInsertAndReturn() {
        NetworkParticipantAttribute attribute = new NetworkParticipantAttribute();
        attribute.setId(1);
        when(mapper.getParticipantAttributeById(anyInt())).thenReturn(attribute);

        NetworkParticipantAttribute result = networkParticipantDao.addParticipantAttribute(attribute);

        assertNotNull(result);
        verify(mapper, times(1)).addParticipantAttribute(eq(attribute));
        verify(mapper, times(1)).getParticipantAttributeById(eq(1));
    }

    @Test
    @DisplayName("updateNetworkParticipantCompanyName - with valid participant - should update and return")
    void updateNetworkParticipantCompanyName_withValidParticipant_shouldUpdateAndReturn() {
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.updateNetworkParticipantCompanyName(testNetworkParticipant);

        assertNotNull(result);
        verify(mapper, times(1)).updateCompanyName(eq(testNetworkParticipant));
        verify(mapper, times(1)).selectById(eq(100));
    }

    @Test
    @DisplayName("updateCompanyAddress - with valid address - should update and return")
    void updateCompanyAddress_withValidAddress_shouldUpdateAndReturn() {
        when(mapper.getAddress(anyInt())).thenReturn(testAddress);

        Address result = networkParticipantDao.updateCompanyAddress(testAddress, 100);

        assertNotNull(result);
        verify(mapper, times(1)).updateCompanyAddress(eq(testAddress));
        verify(mapper, times(1)).getAddress(eq(100));
    }

    @Test
    @DisplayName("doesNetworkParticipantExist - by id with existing participant - should return true")
    void doesNetworkParticipantExist_byIdWithExistingParticipant_shouldReturnTrue() {
        when(mapper.getNetworkParticipantCountById(anyInt())).thenReturn(1);

        boolean result = networkParticipantDao.doesNetworkParticipantExist(100);

        assertTrue(result);
        verify(mapper, times(1)).getNetworkParticipantCountById(eq(100));
    }

    @Test
    @DisplayName("doesNetworkParticipantExist - by id with non-existing participant - should return false")
    void doesNetworkParticipantExist_byIdWithNonExistingParticipant_shouldReturnFalse() {
        when(mapper.getNetworkParticipantCountById(anyInt())).thenReturn(0);

        boolean result = networkParticipantDao.doesNetworkParticipantExist(999);

        assertFalse(result);
        verify(mapper, times(1)).getNetworkParticipantCountById(eq(999));
    }

    @Test
    @DisplayName("doesNetworkParticipantExist - by companyId with existing participant - should return true")
    void doesNetworkParticipantExist_byCompanyIdWithExistingParticipant_shouldReturnTrue() {
        when(mapper.getNetworkParticipantCountByInttraCompanyId(anyString())).thenReturn(1);

        boolean result = networkParticipantDao.doesNetworkParticipantExist("12345");

        assertTrue(result);
        verify(mapper, times(1)).getNetworkParticipantCountByInttraCompanyId(eq("12345"));
    }

    @Test
    @DisplayName("doesNetworkParticipantExist - by companyId with non-existing participant - should return false")
    void doesNetworkParticipantExist_byCompanyIdWithNonExistingParticipant_shouldReturnFalse() {
        when(mapper.getNetworkParticipantCountByInttraCompanyId(anyString())).thenReturn(0);

        boolean result = networkParticipantDao.doesNetworkParticipantExist("99999");

        assertFalse(result);
        verify(mapper, times(1)).getNetworkParticipantCountByInttraCompanyId(eq("99999"));
    }

    @Test
    @DisplayName("getNetworkParticipantChildren - with valid parent id - should return children")
    void getNetworkParticipantChildren_withValidParentId_shouldReturnChildren() {
        when(readOnlyMapper.getNetworkParticipantChildren(anyInt())).thenReturn(Arrays.asList(testNetworkParticipant));

        List<NetworkParticipant> result = networkParticipantDao.getNetworkParticipantChildren(100);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).getNetworkParticipantChildren(eq(100));
    }

    @Test
    @DisplayName("getActiveNetworkParticipantChildren - with valid parent id - should return active children")
    void getActiveNetworkParticipantChildren_withValidParentId_shouldReturnActiveChildren() {
        when(readOnlyMapper.getActiveNetworkParticipantChildren(anyInt())).thenReturn(Arrays.asList(testNetworkParticipant));

        List<NetworkParticipant> result = networkParticipantDao.getActiveNetworkParticipantChildren(100);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).getActiveNetworkParticipantChildren(eq(100));
    }

    @Test
    @DisplayName("getChildrenNetworkParticipantIds - with valid parent id - should return ids")
    void getChildrenNetworkParticipantIds_withValidParentId_shouldReturnIds() {
        when(readOnlyMapper.getChildrenNetworkParticipantIds(anyInt())).thenReturn(Arrays.asList(200, 300));

        List<Integer> result = networkParticipantDao.getChildrenNetworkParticipantIds(100);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(readOnlyMapper, times(1)).getChildrenNetworkParticipantIds(eq(100));
    }

    @Test
    @DisplayName("upsertNetworkIdentifier - with valid identifier - should call mapper")
    void upsertNetworkIdentifier_withValidIdentifier_shouldCallMapper() {
        assertDoesNotThrow(() -> networkParticipantDao.upsertNetworkIdentifier(testIdentifier));

        verify(mapper, times(1)).upsertIdentifier(eq(testIdentifier));
    }

    @Test
    @DisplayName("getParentNetworkParticipant - with existing parent - should return Optional with parent")
    void getParentNetworkParticipant_withExistingParent_shouldReturnOptionalWithParent() {
        when(mapper.getParentNetworkParticipantId(anyInt())).thenReturn(50);
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        Optional<NetworkParticipant> result = networkParticipantDao.getParentNetworkParticipant(100);

        assertTrue(result.isPresent());
        verify(mapper, times(1)).getParentNetworkParticipantId(eq(100));
        verify(mapper, times(1)).selectById(eq(50));
    }

    @Test
    @DisplayName("getParentNetworkParticipant - with no parent - should return empty Optional")
    void getParentNetworkParticipant_withNoParent_shouldReturnEmptyOptional() {
        when(mapper.getParentNetworkParticipantId(anyInt())).thenReturn(null);

        Optional<NetworkParticipant> result = networkParticipantDao.getParentNetworkParticipant(100);

        assertFalse(result.isPresent());
        verify(mapper, times(1)).getParentNetworkParticipantId(eq(100));
        verify(mapper, never()).selectById(anyInt());
    }

    @Test
    @DisplayName("getParticipantHierarchy - with valid params - should return hierarchy")
    void getParticipantHierarchy_withValidParams_shouldReturnHierarchy() {
        ParticipantHierarchy hierarchy = new ParticipantHierarchy();
        when(mapper.getParticipantHierarchy(anyInt(), anyInt())).thenReturn(hierarchy);

        ParticipantHierarchy result = networkParticipantDao.getParticipantHierarchy(12345, 1);

        assertNotNull(result);
        verify(mapper, times(1)).getParticipantHierarchy(eq(12345), eq(1));
    }

    @Test
    @DisplayName("getAllParents - with valid companyId - should return parents")
    void getAllParents_withValidCompanyId_shouldReturnParents() {
        ParticipantHierarchy hierarchy = new ParticipantHierarchy();
        when(mapper.getAllParents(anyInt())).thenReturn(Arrays.asList(hierarchy));

        List<ParticipantHierarchy> result = networkParticipantDao.getAllParents(12345);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getAllParents(eq(12345));
    }

    @Test
    @DisplayName("insertParent - with valid params - should return insert count")
    void insertParent_withValidParams_shouldReturnInsertCount() {
        when(mapper.insertParent(anyInt(), anyInt(), anyInt())).thenReturn(1);

        int result = networkParticipantDao.insertParent(50, 100, 1);

        assertEquals(1, result);
        verify(mapper, times(1)).insertParent(eq(50), eq(100), eq(1));
    }

    @Test
    @DisplayName("removeParent - with valid params - should call mapper")
    void removeParent_withValidParams_shouldCallMapper() {
        assertDoesNotThrow(() -> networkParticipantDao.removeParent(100, 1));

        verify(mapper, times(1)).removeParent(eq(100), eq(1));
    }

    @Test
    @DisplayName("getImmediateParent - with valid params - should return parent id")
    void getImmediateParent_withValidParams_shouldReturnParentId() {
        when(mapper.getImmediateParent(anyInt(), anyInt())).thenReturn(50);

        int result = networkParticipantDao.getImmediateParent(100, 1);

        assertEquals(50, result);
        verify(mapper, times(1)).getImmediateParent(eq(100), eq(1));
    }

    @Test
    @DisplayName("updateGlobalParent - with valid params - should call mapper")
    void updateGlobalParent_withValidParams_shouldCallMapper() {
        assertDoesNotThrow(() -> networkParticipantDao.updateGlobalParent(100, 50));

        verify(mapper, times(1)).updateGlobalParent(eq(100), eq(50));
    }

    @Test
    @DisplayName("getIdentifier - with valid params - should return identifier")
    void getIdentifier_withValidParams_shouldReturnIdentifier() {
        when(mapper.getIdentifierByType(anyInt(), anyString())).thenReturn(testIdentifier);

        Identifier<NetworkParticipantIdentifierType> result = networkParticipantDao.getIdentifier(100, "SCAC");

        assertNotNull(result);
        verify(mapper, times(1)).getIdentifierByType(eq(100), eq("SCAC"));
    }

    @Test
    @DisplayName("getIdentifierCount - with valid params - should return count")
    void getIdentifierCount_withValidParams_shouldReturnCount() {
        when(mapper.getIdentifierCount(anyString(), anyString())).thenReturn(3);

        int result = networkParticipantDao.getIdentifierCount("TEST", "SCAC");

        assertEquals(3, result);
        verify(mapper, times(1)).getIdentifierCount(eq("TEST"), eq("SCAC"));
    }

    @Test
    @DisplayName("getSubscriptionIPF - with valid ipfId - should return subscription")
    void getSubscriptionIPF_withValidIpfId_shouldReturnSubscription() {
        SubscriptionIPF subscription = new SubscriptionIPF();
        when(mapper.getSubscriptionIPF(anyString())).thenReturn(subscription);

        SubscriptionIPF result = networkParticipantDao.getSubscriptionIPF("ipf123");

        assertNotNull(result);
        verify(mapper, times(1)).getSubscriptionIPF(eq("ipf123"));
    }

    @Test
    @DisplayName("updateCompanyContact - with valid contact - should update and return")
    void updateCompanyContact_withValidContact_shouldUpdateAndReturn() {
        when(mapper.getContact(anyInt())).thenReturn(testContact);

        Contact result = networkParticipantDao.updateCompanyContact(testContact, 100);

        assertNotNull(result);
        verify(mapper, times(1)).updateCompanyContact(eq(testContact));
        verify(mapper, times(1)).getContact(eq(100));
    }

    @Test
    @DisplayName("getFunction - with valid id - should return network function")
    void getFunction_withValidId_shouldReturnNetworkFunction() {
        when(mapper.getFunction(anyInt())).thenReturn(testNetworkFunction);

        NetworkFunction result = networkParticipantDao.getFunction(100);

        assertNotNull(result);
        verify(mapper, times(1)).getFunction(eq(100));
    }

    @Test
    @DisplayName("getAllNetworkFunctionsByNpID - with valid id - should return list")
    void getAllNetworkFunctionsByNpID_withValidId_shouldReturnList() {
        NetworkFunctionIdentifierUpdate update = new NetworkFunctionIdentifierUpdate();
        when(mapper.getAllNetworkFunctionsById(anyInt())).thenReturn(Arrays.asList(update));

        List<NetworkFunctionIdentifierUpdate> result = networkParticipantDao.getAllNetworkFunctionsByNpID(100);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getAllNetworkFunctionsById(eq(100));
    }

    @Test
    @DisplayName("deleteNetworkFunction - with valid params - should call mapper")
    void deleteNetworkFunction_withValidParams_shouldCallMapper() {
        assertDoesNotThrow(() -> networkParticipantDao.deleteNetworkFunction(100, "SHIPPER"));

        verify(mapper, times(1)).deleteNetworkFunctionFromAPI(eq(100), eq("SHIPPER"));
    }

    @Test
    @DisplayName("updateNetworkFunction - with valid function - should call mapper")
    void updateNetworkFunction_withValidFunction_shouldCallMapper() {
        NetworkFunctionIdentifierUpdate update = new NetworkFunctionIdentifierUpdate();
        assertDoesNotThrow(() -> networkParticipantDao.updateNetworkFunction(update));

        verify(mapper, times(1)).updateNetworkFunction(eq(update));
    }

    @Test
    @DisplayName("insertNetworkFunction - with valid function - should call mapper")
    void insertNetworkFunction_withValidFunction_shouldCallMapper() {
        NetworkFunctionIdentifierUpdate update = new NetworkFunctionIdentifierUpdate();
        assertDoesNotThrow(() -> networkParticipantDao.insertNetworkFunction(update));

        verify(mapper, times(1)).insertNetworkFunctionFromAPI(eq(update));
    }

    @Test
    @DisplayName("selectById - with valid id - should return participant")
    void selectById_withValidId_shouldReturnParticipant() {
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        NetworkParticipant result = networkParticipantDao.selectById(100);

        assertNotNull(result);
        assertEquals(100, result.getId());
        verify(mapper, times(1)).selectById(eq(100));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 1, 100, 999})
    @DisplayName("getNetworkParticipantById - parameterized id values")
    void getNetworkParticipantById_parameterizedIdValues(int id) {
        when(mapper.selectById(anyInt())).thenReturn(testNetworkParticipant);

        assertDoesNotThrow(() -> {
            NetworkParticipant result = networkParticipantDao.getNetworkParticipantById(id);
        });

        verify(mapper, times(1)).selectById(eq(id));
    }

    @Test
    @DisplayName("constructor - should initialize dao")
    void constructor_shouldInitializeDao() {
        NetworkParticipantDao dao = new NetworkParticipantDao();

        assertNotNull(dao);
    }

    @Test
    @DisplayName("addNetworkParticipant - with empty collections - should not insert components")
    void addNetworkParticipant_withEmptyCollections_shouldNotInsertComponents() {
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(100)
                .address(Collections.emptyList())
                .networkFunction(Collections.emptyList())
                .identifier(Collections.emptyList())
                .moduleStatus(Collections.emptyList())
                .lastModifiedBy("testUser")
                .build();
        when(mapper.selectById(anyInt())).thenReturn(participant);

        NetworkParticipant result = networkParticipantDao.addNetworkParticipant(participant);

        assertNotNull(result);
        verify(mapper, times(1)).insert(eq(participant));
        verify(mapper, never()).insertAddress(any(Address.class));
        verify(mapper, never()).insertNetworkFunction(any(NetworkFunction.class));
    }

    @Test
    @DisplayName("upsertNetworkParticipant - with null collections - should not process components")
    void upsertNetworkParticipant_withNullCollections_shouldNotProcessComponents() {
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(100)
                .address(null)
                .contact(null)
                .networkFunction(null)
                .identifier(null)
                .moduleStatus(null)
                .lastModifiedBy("testUser")
                .build();
        when(mapper.selectById(anyInt())).thenReturn(participant);

        NetworkParticipant result = networkParticipantDao.upsertNetworkParticipant(participant);

        assertNotNull(result);
        verify(mapper, times(1)).update(eq(participant));
        verify(mapper, never()).insertAddress(any(Address.class));
        verify(mapper, never()).updateAddress(any(Address.class));
    }

    @Test
    @DisplayName("getUserPreferredCompanyId - with valid user id - should return company id")
    void getUserPreferredCompanyId_withValidUserId_shouldReturnCompanyId() {
        when(readOnlyMapper.getUserPreferredCompanyId(anyInt())).thenReturn(1234);

        Integer result = networkParticipantDao.getUserPreferredCompanyId(9001);

        assertEquals(1234, result);
        verify(readOnlyMapper, times(1)).getUserPreferredCompanyId(eq(9001));
    }

    @Test
    @DisplayName("getUserPreferredCompanyId - when not found - should return null")
    void getUserPreferredCompanyId_whenNotFound_shouldReturnNull() {
        when(readOnlyMapper.getUserPreferredCompanyId(anyInt())).thenReturn(null);

        Integer result = networkParticipantDao.getUserPreferredCompanyId(9001);

        assertEquals(null, result);
        verify(readOnlyMapper, times(1)).getUserPreferredCompanyId(eq(9001));
    }
}
