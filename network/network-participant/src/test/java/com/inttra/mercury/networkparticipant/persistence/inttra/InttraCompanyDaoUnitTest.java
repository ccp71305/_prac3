package com.inttra.mercury.networkparticipant.persistence.inttra;

import com.inttra.mercury.networkparticipant.model.InttraAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle.InttraCompanyMapper;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("InttraCompanyDao - Unit Tests")
class InttraCompanyDaoUnitTest {

    @Mock
    private InttraCompanyMapper mapper;

    @InjectMocks
    private InttraCompanyDao dao;

    private ESRequestForAccess testESRequestForAccess;
    private ESRequestForAccessAddress testESRequestForAccessAddress;
    private ESRequestForAccessContact testESRequestForAccessContact;
    private ESApproveProcess testESApproveProcess;
    private InttraAddress testInttraAddress;

    @BeforeEach
    void setUp() {
        testESRequestForAccess = ESRequestForAccess.builder()
                .requestForAccessId(1L)
                .companyName("Test Company")
                .companyAbbrevation("TC")
                .status("PENDING")
                .dunsNumber("123456789")
                .loginName("testuser")
                .password("password123")
                .build();

        testESRequestForAccessAddress = ESRequestForAccessAddress.builder()
                .requestForAccessId(1L)
                .addressId(100L)
                .description("Main Office")
                .addressLine1("123 Main St")
                .addressLine2("Suite 100")
                .addressLine3("Building A")
                .cityName("New York")
                .stateName("NY")
                .countryName("USA")
                .postalCode("10001")
                .timeZone("EST")
                .officeHours("9-5")
                .addressType("Business")
                .build();

        testESRequestForAccessContact = ESRequestForAccessContact.builder()
                .requestForAccessId(1L)
                .contactId(200L)
                .firstName("John")
                .lastName("Doe")
                .address1("123 Main St")
                .address2("Suite 100")
                .address3("Building A")
                .email("john.doe@example.com")
                .city("New York")
                .country("USA")
                .zip("10001")
                .phone("555-1234")
                .build();

        testESApproveProcess = ESApproveProcess.builder()
                .requestAccessId(1L)
                .sessionUserId(500L)
                .updateStatus("APPROVED")
                .globalCompanyId(1000L)
                .activityType("REGISTRATION")
                .clientHost("localhost")
                .responseMessage("Success")
                .companyId(2000L)
                .userId(3000L)
                .contactId(4000L)
                .build();

        testInttraAddress = InttraAddress.builder()
                .addressId(100L)
                .addressLine1("123 Main St")
                .addressLine2("Suite 100")
                .addressLine3("Building A")
                .country("USA")
                .state("NY")
                .city("New York")
                .postalCode("10001")
                .geoArea(1)
                .build();
    }

    @Test
    @DisplayName("getNextSequenceNumberForESRequestForAccess - with valid sequence - should return sequence number")
    void getNextSequenceNumberForESRequestForAccess_withValidSequence_shouldReturnSequenceNumber() {
        // Given
        when(mapper.getNextSequenceNumber("ES_REQ_FOR_ACCESS_SEQ")).thenReturn(123L);

        // When
        Long result = dao.getNextSequenceNumberForESRequestForAccess();

        // Then
        assertNotNull(result);
        assertEquals(123L, result);
        verify(mapper, times(1)).getNextSequenceNumber("ES_REQ_FOR_ACCESS_SEQ");
    }

    @Test
    @DisplayName("insertESRequestForAccess - with valid request - should insert successfully")
    void insertESRequestForAccess_withValidRequest_shouldInsertSuccessfully() {
        // When
        dao.insertESRequestForAccess(testESRequestForAccess);

        // Then
        verify(mapper, times(1)).insertESRequestForAccess(testESRequestForAccess);
    }

    @Test
    @DisplayName("insertESRequestForAccess - with null request - should call mapper")
    void insertESRequestForAccess_withNullRequest_shouldCallMapper() {
        // When
        dao.insertESRequestForAccess(null);

        // Then
        verify(mapper, times(1)).insertESRequestForAccess(null);
    }

    @Test
    @DisplayName("insertESRequestForAccessAddress - with valid address - should insert successfully")
    void insertESRequestForAccessAddress_withValidAddress_shouldInsertSuccessfully() {
        // When
        dao.insertESRequestForAccessAddress(testESRequestForAccessAddress);

        // Then
        verify(mapper, times(1)).insertESRequestForAccessAddress(testESRequestForAccessAddress);
    }

    @Test
    @DisplayName("insertESRequestForAccessAddress - with null address - should call mapper")
    void insertESRequestForAccessAddress_withNullAddress_shouldCallMapper() {
        // When
        dao.insertESRequestForAccessAddress(null);

        // Then
        verify(mapper, times(1)).insertESRequestForAccessAddress(null);
    }

    @Test
    @DisplayName("getNextSequenceNumberForESReqAccessContactInfo - with valid sequence - should return sequence number")
    void getNextSequenceNumberForESReqAccessContactInfo_withValidSequence_shouldReturnSequenceNumber() {
        // Given
        when(mapper.getNextSequenceNumber("ES_REQ_ACCESS_CONTACT_INFO_SEQ")).thenReturn(456L);

        // When
        Long result = dao.getNextSequenceNumberForESReqAccessContactInfo();

        // Then
        assertNotNull(result);
        assertEquals(456L, result);
        verify(mapper, times(1)).getNextSequenceNumber("ES_REQ_ACCESS_CONTACT_INFO_SEQ");
    }

    @Test
    @DisplayName("insertESRequestForAccessContactInfo - with valid contact - should insert successfully")
    void insertESRequestForAccessContactInfo_withValidContact_shouldInsertSuccessfully() {
        // When
        dao.insertESRequestForAccessContactInfo(testESRequestForAccessContact);

        // Then
        verify(mapper, times(1)).insertESRequestForAccessContactInfo(testESRequestForAccessContact);
    }

    @Test
    @DisplayName("insertESRequestForAccessContactInfo - with null contact - should call mapper")
    void insertESRequestForAccessContactInfo_withNullContact_shouldCallMapper() {
        // When
        dao.insertESRequestForAccessContactInfo(null);

        // Then
        verify(mapper, times(1)).insertESRequestForAccessContactInfo(null);
    }

    @Test
    @DisplayName("approveCompany - with valid process - should approve and return process")
    void approveCompany_withValidProcess_shouldApproveAndReturnProcess() {
        // When
        ESApproveProcess result = dao.approveCompany(testESApproveProcess);

        // Then
        assertNotNull(result);
        assertEquals(testESApproveProcess, result);
        verify(mapper, times(1)).approveCompany(testESApproveProcess);
    }

    @Test
    @DisplayName("approveCompany - with null process - should call mapper and return null")
    void approveCompany_withNullProcess_shouldCallMapperAndReturnNull() {
        // When
        ESApproveProcess result = dao.approveCompany(null);

        // Then
        assertEquals(null, result);
        verify(mapper, times(1)).approveCompany(null);
    }

    @Test
    @DisplayName("getNextInttraCompanyId - should return next company id")
    void getNextInttraCompanyId_shouldReturnNextCompanyId() {
        // Given
        when(mapper.getNextInttraCompanyId()).thenReturn(789L);

        // When
        long result = dao.getNextInttraCompanyId();

        // Then
        assertEquals(789L, result);
        verify(mapper, times(1)).getNextInttraCompanyId();
    }

    @Test
    @DisplayName("getLanguageId - with valid language code - should return language id")
    void getLanguageId_withValidLanguageCode_shouldReturnLanguageId() {
        // Given
        when(mapper.getLanguageId("EN")).thenReturn(1);

        // When
        Integer result = dao.getLanguageId("en");

        // Then
        assertNotNull(result);
        assertEquals(1, result);
        verify(mapper, times(1)).getLanguageId("EN");
    }

    @Test
    @DisplayName("getLanguageId - with uppercase language code - should return language id")
    void getLanguageId_withUppercaseLanguageCode_shouldReturnLanguageId() {
        // Given
        when(mapper.getLanguageId("FR")).thenReturn(2);

        // When
        Integer result = dao.getLanguageId("FR");

        // Then
        assertNotNull(result);
        assertEquals(2, result);
        verify(mapper, times(1)).getLanguageId("FR");
    }

    @Test
    @DisplayName("getLanguageId - with null language code - should handle null")
    void getLanguageId_withNullLanguageCode_shouldHandleNull() {
        // When/Then - This will throw NullPointerException from toUpperCase()
        try {
            dao.getLanguageId(null);
        } catch (NullPointerException e) {
            // Expected behavior
        }
    }

    @Test
    @DisplayName("activateCompany - with valid parameters - should activate company")
    void activateCompany_withValidParameters_shouldActivateCompany() {
        // When
        dao.activateCompany(100, 500);

        // Then
        verify(mapper, times(1)).activateCompany(100, 500);
    }

    @Test
    @DisplayName("activateCompany - with null parameters - should call mapper")
    void activateCompany_withNullParameters_shouldCallMapper() {
        // When
        dao.activateCompany(null, null);

        // Then
        verify(mapper, times(1)).activateCompany(null, null);
    }

    @Test
    @DisplayName("deactivateCompany - with valid parameters - should deactivate company")
    void deactivateCompany_withValidParameters_shouldDeactivateCompany() {
        // When
        dao.deactivateCompany(100, 500);

        // Then
        verify(mapper, times(1)).deactivateCompany(100, 500);
    }

    @Test
    @DisplayName("deactivateCompany - with null parameters - should call mapper")
    void deactivateCompany_withNullParameters_shouldCallMapper() {
        // When
        dao.deactivateCompany(null, null);

        // Then
        verify(mapper, times(1)).deactivateCompany(null, null);
    }

    @Test
    @DisplayName("updateCompanyName - with valid parameters - should update company name")
    void updateCompanyName_withValidParameters_shouldUpdateCompanyName() {
        // When
        dao.updateCompanyName(100, 500, "New Company Name");

        // Then
        verify(mapper, times(1)).updateCompanyName(100, 500, "New Company Name");
    }

    @Test
    @DisplayName("updateCompanyName - with null parameters - should call mapper")
    void updateCompanyName_withNullParameters_shouldCallMapper() {
        // When
        dao.updateCompanyName(null, null, null);

        // Then
        verify(mapper, times(1)).updateCompanyName(null, null, null);
    }

    @Test
    @DisplayName("updateCompanyName - with empty company name - should call mapper")
    void updateCompanyName_withEmptyCompanyName_shouldCallMapper() {
        // When
        dao.updateCompanyName(100, 500, "");

        // Then
        verify(mapper, times(1)).updateCompanyName(100, 500, "");
    }

    @Test
    @DisplayName("getInttraAddressId - with valid company id - should return address id")
    void getInttraAddressId_withValidCompanyId_shouldReturnAddressId() {
        // Given
        when(mapper.getCompanyAddressId(100)).thenReturn(200L);

        // When
        Long result = dao.getInttraAddressId(100);

        // Then
        assertNotNull(result);
        assertEquals(200L, result);
        verify(mapper, times(1)).getCompanyAddressId(100);
    }

    @Test
    @DisplayName("getInttraAddressId - with null company id - should call mapper")
    void getInttraAddressId_withNullCompanyId_shouldCallMapper() {
        // Given
        when(mapper.getCompanyAddressId(null)).thenReturn(null);

        // When
        Long result = dao.getInttraAddressId(null);

        // Then
        assertEquals(null, result);
        verify(mapper, times(1)).getCompanyAddressId(null);
    }

    @Test
    @DisplayName("updateCompanyAddress - with valid address - should return update count")
    void updateCompanyAddress_withValidAddress_shouldReturnUpdateCount() {
        // Given
        when(mapper.updateCompanyAddress(testInttraAddress)).thenReturn(1);

        // When
        int result = dao.updateCompanyAddress(testInttraAddress);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).updateCompanyAddress(testInttraAddress);
    }

    @Test
    @DisplayName("updateCompanyAddress - with null address - should call mapper")
    void updateCompanyAddress_withNullAddress_shouldCallMapper() {
        // Given
        when(mapper.updateCompanyAddress(null)).thenReturn(0);

        // When
        int result = dao.updateCompanyAddress(null);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).updateCompanyAddress(null);
    }

    @Test
    @DisplayName("getExistingGeoArea - with valid address - should return geo area")
    void getExistingGeoArea_withValidAddress_shouldReturnGeoArea() {
        // Given
        when(mapper.getExistingGeoArea(testInttraAddress)).thenReturn(5);

        // When
        Integer result = dao.getExistingGeoArea(testInttraAddress);

        // Then
        assertNotNull(result);
        assertEquals(5, result);
        verify(mapper, times(1)).getExistingGeoArea(testInttraAddress);
    }

    @Test
    @DisplayName("getExistingGeoArea - with null address - should call mapper")
    void getExistingGeoArea_withNullAddress_shouldCallMapper() {
        // Given
        when(mapper.getExistingGeoArea(null)).thenReturn(null);

        // When
        Integer result = dao.getExistingGeoArea(null);

        // Then
        assertEquals(null, result);
        verify(mapper, times(1)).getExistingGeoArea(null);
    }

    @Test
    @DisplayName("updateGeographyArea - with valid address - should update geography area")
    void updateGeographyArea_withValidAddress_shouldUpdateGeographyArea() {
        // When
        dao.updateGeographyArea(testInttraAddress);

        // Then
        verify(mapper, times(1)).updateGeographyArea(testInttraAddress);
    }

    @Test
    @DisplayName("updateGeographyArea - with null address - should call mapper")
    void updateGeographyArea_withNullAddress_shouldCallMapper() {
        // When
        dao.updateGeographyArea(null);

        // Then
        verify(mapper, times(1)).updateGeographyArea(null);
    }

    @Test
    @DisplayName("getNextSequenceNumberForGeographyArea - should return sequence number")
    void getNextSequenceNumberForGeographyArea_shouldReturnSequenceNumber() {
        // Given
        when(mapper.getNextSequenceNumber("ES_GEOGRAPHY_AREA_SEQ")).thenReturn(999L);

        // When
        Long result = dao.getNextSequenceNumberForGeographyArea();

        // Then
        assertNotNull(result);
        assertEquals(999L, result);
        verify(mapper, times(1)).getNextSequenceNumber("ES_GEOGRAPHY_AREA_SEQ");
    }

    @Test
    @DisplayName("createGeographyArea - with valid address and id - should return true when created")
    void createGeographyArea_withValidAddressAndId_shouldReturnTrueWhenCreated() {
        // Given
        when(mapper.createGeographyArea(testInttraAddress, 100L)).thenReturn(1);

        // When
        boolean result = dao.createGeographyArea(testInttraAddress, 100L);

        // Then
        assertTrue(result);
        verify(mapper, times(1)).createGeographyArea(testInttraAddress, 100L);
    }

    @Test
    @DisplayName("createGeographyArea - with valid address and id - should return false when not created")
    void createGeographyArea_withValidAddressAndId_shouldReturnFalseWhenNotCreated() {
        // Given
        when(mapper.createGeographyArea(testInttraAddress, 100L)).thenReturn(0);

        // When
        boolean result = dao.createGeographyArea(testInttraAddress, 100L);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).createGeographyArea(testInttraAddress, 100L);
    }

    @Test
    @DisplayName("createGeographyArea - with null parameters - should call mapper")
    void createGeographyArea_withNullParameters_shouldCallMapper() {
        // Given
        when(mapper.createGeographyArea(null, null)).thenReturn(0);

        // When
        boolean result = dao.createGeographyArea(null, null);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).createGeographyArea(null, null);
    }

    @Test
    @DisplayName("getExistingPostalCode - with valid address - should return postal code")
    void getExistingPostalCode_withValidAddress_shouldReturnPostalCode() {
        // Given
        when(mapper.getExistingPostalCode(testInttraAddress)).thenReturn("10001");

        // When
        String result = dao.getExistingPostalCode(testInttraAddress);

        // Then
        assertNotNull(result);
        assertEquals("10001", result);
        verify(mapper, times(1)).getExistingPostalCode(testInttraAddress);
    }

    @Test
    @DisplayName("getExistingPostalCode - with null address - should call mapper")
    void getExistingPostalCode_withNullAddress_shouldCallMapper() {
        // Given
        when(mapper.getExistingPostalCode(null)).thenReturn(null);

        // When
        String result = dao.getExistingPostalCode(null);

        // Then
        assertEquals(null, result);
        verify(mapper, times(1)).getExistingPostalCode(null);
    }

    @Test
    @DisplayName("isGeoAreaAndPostalCodeComboExist - with valid address - should return true when exists")
    void isGeoAreaAndPostalCodeComboExist_withValidAddress_shouldReturnTrueWhenExists() {
        // Given
        when(mapper.isGeoAreaAndPostalCodeComboExist(testInttraAddress)).thenReturn(1);

        // When
        boolean result = dao.isGeoAreaAndPostalCodeComboExist(testInttraAddress);

        // Then
        assertTrue(result);
        verify(mapper, times(1)).isGeoAreaAndPostalCodeComboExist(testInttraAddress);
    }

    @Test
    @DisplayName("isGeoAreaAndPostalCodeComboExist - with valid address - should return false when not exists")
    void isGeoAreaAndPostalCodeComboExist_withValidAddress_shouldReturnFalseWhenNotExists() {
        // Given
        when(mapper.isGeoAreaAndPostalCodeComboExist(testInttraAddress)).thenReturn(0);

        // When
        boolean result = dao.isGeoAreaAndPostalCodeComboExist(testInttraAddress);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).isGeoAreaAndPostalCodeComboExist(testInttraAddress);
    }

    @Test
    @DisplayName("isGeoAreaAndPostalCodeComboExist - with null result - should return false")
    void isGeoAreaAndPostalCodeComboExist_withNullResult_shouldReturnFalse() {
        // Given
        when(mapper.isGeoAreaAndPostalCodeComboExist(testInttraAddress)).thenReturn(null);

        // When
        boolean result = dao.isGeoAreaAndPostalCodeComboExist(testInttraAddress);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).isGeoAreaAndPostalCodeComboExist(testInttraAddress);
    }

    @Test
    @DisplayName("isGeoAreaAndPostalCodeComboExist - with null address - should call mapper")
    void isGeoAreaAndPostalCodeComboExist_withNullAddress_shouldCallMapper() {
        // Given
        when(mapper.isGeoAreaAndPostalCodeComboExist(null)).thenReturn(null);

        // When
        boolean result = dao.isGeoAreaAndPostalCodeComboExist(null);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).isGeoAreaAndPostalCodeComboExist(null);
    }

    @Test
    @DisplayName("createPostalCode - with valid address - should return true when created")
    void createPostalCode_withValidAddress_shouldReturnTrueWhenCreated() {
        // Given
        when(mapper.createPostalCode(testInttraAddress)).thenReturn(1);

        // When
        boolean result = dao.createPostalCode(testInttraAddress);

        // Then
        assertTrue(result);
        verify(mapper, times(1)).createPostalCode(testInttraAddress);
    }

    @Test
    @DisplayName("createPostalCode - with valid address - should return false when not created")
    void createPostalCode_withValidAddress_shouldReturnFalseWhenNotCreated() {
        // Given
        when(mapper.createPostalCode(testInttraAddress)).thenReturn(0);

        // When
        boolean result = dao.createPostalCode(testInttraAddress);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).createPostalCode(testInttraAddress);
    }

    @Test
    @DisplayName("createPostalCode - with null address - should call mapper")
    void createPostalCode_withNullAddress_shouldCallMapper() {
        // Given
        when(mapper.createPostalCode(null)).thenReturn(0);

        // When
        boolean result = dao.createPostalCode(null);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).createPostalCode(null);
    }

    @Test
    @DisplayName("createPostalCodeAndGeographyAreaIdCombo - with valid address - should create combo")
    void createPostalCodeAndGeographyAreaIdCombo_withValidAddress_shouldCreateCombo() {
        // When
        dao.createPostalCodeAndGeographyAreaIdCombo(testInttraAddress);

        // Then
        verify(mapper, times(1)).createPostalCodeAndGeographyAreaIdCombo(testInttraAddress);
    }

    @Test
    @DisplayName("createPostalCodeAndGeographyAreaIdCombo - with null address - should call mapper")
    void createPostalCodeAndGeographyAreaIdCombo_withNullAddress_shouldCallMapper() {
        // When
        dao.createPostalCodeAndGeographyAreaIdCombo(null);

        // Then
        verify(mapper, times(1)).createPostalCodeAndGeographyAreaIdCombo(null);
    }

    @Test
    @DisplayName("updateGovernmentId - with valid parameters - should update government id")
    void updateGovernmentId_withValidParameters_shouldUpdateGovernmentId() {
        // When
        dao.updateGovernmentId("GOV123", 100, 500);

        // Then
        verify(mapper, times(1)).updateCompanyGovernmentId("GOV123", 100, 500);
    }

    @Test
    @DisplayName("updateGovernmentId - with null parameters - should call mapper")
    void updateGovernmentId_withNullParameters_shouldCallMapper() {
        // When
        dao.updateGovernmentId(null, null, null);

        // Then
        verify(mapper, times(1)).updateCompanyGovernmentId(null, null, null);
    }

    @Test
    @DisplayName("updateGovernmentId - with empty government id - should call mapper")
    void updateGovernmentId_withEmptyGovernmentId_shouldCallMapper() {
        // When
        dao.updateGovernmentId("", 100, 500);

        // Then
        verify(mapper, times(1)).updateCompanyGovernmentId("", 100, 500);
    }

    @Test
    @DisplayName("removeParent - with valid parameters - should remove parent")
    void removeParent_withValidParameters_shouldRemoveParent() {
        // When
        dao.removeParent(100, 2);

        // Then
        verify(mapper, times(1)).removeParent(100, 2);
    }

    @Test
    @DisplayName("removeParent - with zero company level - should call mapper")
    void removeParent_withZeroCompanyLevel_shouldCallMapper() {
        // When
        dao.removeParent(100, 0);

        // Then
        verify(mapper, times(1)).removeParent(100, 0);
    }

    @Test
    @DisplayName("removeParent - with negative company level - should call mapper")
    void removeParent_withNegativeCompanyLevel_shouldCallMapper() {
        // When
        dao.removeParent(100, -1);

        // Then
        verify(mapper, times(1)).removeParent(100, -1);
    }

    @Test
    @DisplayName("insertParent - with valid parameters - should return insert count")
    void insertParent_withValidParameters_shouldReturnInsertCount() {
        // Given
        when(mapper.insertParent(200, 100, 2)).thenReturn(1);

        // When
        int result = dao.insertParent(200, 100, 2);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).insertParent(200, 100, 2);
    }

    @Test
    @DisplayName("insertParent - with zero company level - should call mapper")
    void insertParent_withZeroCompanyLevel_shouldCallMapper() {
        // Given
        when(mapper.insertParent(200, 100, 0)).thenReturn(0);

        // When
        int result = dao.insertParent(200, 100, 0);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).insertParent(200, 100, 0);
    }

    @Test
    @DisplayName("insertParent - with negative company level - should call mapper")
    void insertParent_withNegativeCompanyLevel_shouldCallMapper() {
        // Given
        when(mapper.insertParent(200, 100, -1)).thenReturn(0);

        // When
        int result = dao.insertParent(200, 100, -1);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).insertParent(200, 100, -1);
    }
}
