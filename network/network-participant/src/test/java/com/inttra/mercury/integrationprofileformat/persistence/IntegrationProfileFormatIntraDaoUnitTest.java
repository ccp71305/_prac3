package com.inttra.mercury.integrationprofileformat.persistence;

import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.IntegrationProfileFormatInttraMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("IntegrationProfileFormatInttraDao - Unit Tests")
class IntegrationProfileFormatIntraDaoUnitTest {

    @Mock
    private IntegrationProfileFormatInttraMapper mapper;

    @InjectMocks
    private IntegrationProfileFormatInttraDao dao;

    private SubscriptionIPF testSubscriptionIPF1;
    private SubscriptionIPF testSubscriptionIPF2;

    @BeforeEach
    void setUp() {
        testSubscriptionIPF1 = createTestSubscriptionIPF(1, "EDI001", "MFT001", "FORMAT_CODE_1");
        testSubscriptionIPF2 = createTestSubscriptionIPF(2, "EDI002", "MFT002", "FORMAT_CODE_2");
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with valid parameters - should return list")
    void getIntegrationProfileFormatsByCompany_withValidParameters_shouldReturnList() {
        // Given
        int inttraCompanyId = 1000;
        int serviceId = 5;
        List<SubscriptionIPF> expectedList = Arrays.asList(testSubscriptionIPF1, testSubscriptionIPF2);
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedList, result);
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with zero company id - should not throw")
    void getIntegrationProfileFormatsByCompany_withZeroCompanyId_shouldNotThrow() {
        // Given
        int inttraCompanyId = 0;
        int serviceId = 5;
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> {
            List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with negative company id - should not throw")
    void getIntegrationProfileFormatsByCompany_withNegativeCompanyId_shouldNotThrow() {
        // Given
        int inttraCompanyId = -1;
        int serviceId = 5;
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> {
            List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
            assertNotNull(result);
        });
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with zero service id - should not throw")
    void getIntegrationProfileFormatsByCompany_withZeroServiceId_shouldNotThrow() {
        // Given
        int inttraCompanyId = 1000;
        int serviceId = 0;
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> {
            List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
            assertNotNull(result);
        });
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with negative service id - should not throw")
    void getIntegrationProfileFormatsByCompany_withNegativeServiceId_shouldNotThrow() {
        // Given
        int inttraCompanyId = 1000;
        int serviceId = -5;
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> {
            List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
            assertNotNull(result);
        });
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    @ParameterizedTest
    @CsvSource({
            "1000, 5",
            "0, 0",
            "999999, 1",
            "100, 100",
            "-1, 5"
    })
    @DisplayName("getIntegrationProfileFormatsByCompany - parameterized test - should call mapper")
    void getIntegrationProfileFormatsByCompany_parameterizedTest_shouldCallMapper(int companyId, int serviceId) {
        // Given
        when(mapper.getIntegrationProfileFormatsByCompany(companyId, serviceId))
                .thenReturn(new ArrayList<>());

        // When
        List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(companyId, serviceId);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(companyId, serviceId);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with empty result - should return empty list")
    void getIntegrationProfileFormatsByCompany_withEmptyResult_shouldReturnEmptyList() {
        // Given
        int inttraCompanyId = 1000;
        int serviceId = 5;
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(Collections.emptyList());

        // When
        List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with single result - should return list with one item")
    void getIntegrationProfileFormatsByCompany_withSingleResult_shouldReturnListWithOneItem() {
        // Given
        int inttraCompanyId = 1000;
        int serviceId = 5;
        List<SubscriptionIPF> expectedList = Collections.singletonList(testSubscriptionIPF1);
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testSubscriptionIPF1, result.get(0));
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with multiple results - should return full list")
    void getIntegrationProfileFormatsByCompany_withMultipleResults_shouldReturnFullList() {
        // Given
        int inttraCompanyId = 1000;
        int serviceId = 5;
        SubscriptionIPF ipf3 = createTestSubscriptionIPF(3, "EDI003", "MFT003", "FORMAT_CODE_3");
        List<SubscriptionIPF> expectedList = Arrays.asList(testSubscriptionIPF1, testSubscriptionIPF2, ipf3);
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedList, result);
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - should return list")
    void getAllShippingInstructionIntegrationProfileFormats_shouldReturnList() {
        // Given
        List<SubscriptionIPF> expectedList = Arrays.asList(testSubscriptionIPF1, testSubscriptionIPF2);
        when(mapper.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = dao.getAllShippingInstructionIntegrationProfileFormats();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedList, result);
        verify(mapper, times(1)).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - with empty result - should return empty list")
    void getAllShippingInstructionIntegrationProfileFormats_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(mapper.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(Collections.emptyList());

        // When
        List<SubscriptionIPF> result = dao.getAllShippingInstructionIntegrationProfileFormats();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - with single result - should return list with one item")
    void getAllShippingInstructionIntegrationProfileFormats_withSingleResult_shouldReturnListWithOneItem() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(testSubscriptionIPF1);
        when(mapper.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = dao.getAllShippingInstructionIntegrationProfileFormats();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testSubscriptionIPF1, result.get(0));
        verify(mapper, times(1)).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - with multiple results - should return full list")
    void getAllShippingInstructionIntegrationProfileFormats_withMultipleResults_shouldReturnFullList() {
        // Given
        SubscriptionIPF ipf3 = createTestSubscriptionIPF(3, "EDI003", "MFT003", "FORMAT_CODE_3");
        SubscriptionIPF ipf4 = createTestSubscriptionIPF(4, "EDI004", "MFT004", "FORMAT_CODE_4");
        List<SubscriptionIPF> expectedList = Arrays.asList(testSubscriptionIPF1, testSubscriptionIPF2, ipf3, ipf4);
        when(mapper.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = dao.getAllShippingInstructionIntegrationProfileFormats();

        // Then
        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals(expectedList, result);
        verify(mapper, times(1)).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - multiple calls - should call mapper each time")
    void getAllShippingInstructionIntegrationProfileFormats_multipleCalls_shouldCallMapperEachTime() {
        // Given
        when(mapper.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(Collections.emptyList());

        // When
        dao.getAllShippingInstructionIntegrationProfileFormats();
        dao.getAllShippingInstructionIntegrationProfileFormats();
        dao.getAllShippingInstructionIntegrationProfileFormats();

        // Then
        verify(mapper, times(3)).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - multiple calls with different parameters - should call mapper each time")
    void getIntegrationProfileFormatsByCompany_multipleCallsWithDifferentParameters_shouldCallMapperEachTime() {
        // Given
        when(mapper.getIntegrationProfileFormatsByCompany(1000, 5))
                .thenReturn(Collections.emptyList());
        when(mapper.getIntegrationProfileFormatsByCompany(2000, 10))
                .thenReturn(Collections.emptyList());

        // When
        dao.getIntegrationProfileFormatsByCompany(1000, 5);
        dao.getIntegrationProfileFormatsByCompany(2000, 10);

        // Then
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(1000, 5);
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(2000, 10);
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - with complete SubscriptionIPF data - should return all fields")
    void getAllShippingInstructionIntegrationProfileFormats_withCompleteData_shouldReturnAllFields() {
        // Given
        SubscriptionIPF completeIPF = createCompleteSubscriptionIPF();
        List<SubscriptionIPF> expectedList = Collections.singletonList(completeIPF);
        when(mapper.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = dao.getAllShippingInstructionIntegrationProfileFormats();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        SubscriptionIPF resultIPF = result.get(0);
        assertEquals(completeIPF.getNetworkParticipantId(), resultIPF.getNetworkParticipantId());
        assertEquals(completeIPF.getEdiId(), resultIPF.getEdiId());
        assertEquals(completeIPF.getMftId(), resultIPF.getMftId());
        assertEquals(completeIPF.getFormatCode(), resultIPF.getFormatCode());
        assertEquals(completeIPF.isActive(), resultIPF.isActive());
        verify(mapper, times(1)).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with complete SubscriptionIPF data - should return all fields")
    void getIntegrationProfileFormatsByCompany_withCompleteData_shouldReturnAllFields() {
        // Given
        int inttraCompanyId = 1000;
        int serviceId = 5;
        SubscriptionIPF completeIPF = createCompleteSubscriptionIPF();
        List<SubscriptionIPF> expectedList = Collections.singletonList(completeIPF);
        when(mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = dao.getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        SubscriptionIPF resultIPF = result.get(0);
        assertEquals(completeIPF.getNetworkParticipantId(), resultIPF.getNetworkParticipantId());
        assertEquals(completeIPF.getEdiId(), resultIPF.getEdiId());
        assertEquals(completeIPF.getMftId(), resultIPF.getMftId());
        assertEquals(completeIPF.getFormatCode(), resultIPF.getFormatCode());
        assertEquals(completeIPF.isActive(), resultIPF.isActive());
        verify(mapper, times(1)).getIntegrationProfileFormatsByCompany(inttraCompanyId, serviceId);
    }

    // Helper methods
    private SubscriptionIPF createTestSubscriptionIPF(int id, String ediId, String mftId, String formatCode) {
        return SubscriptionIPF.builder()
                .networkParticipantId(id)
                .integrationProfileFormatId(id + 100)
                .integrationProfileId(id + 200)
                .ediId(ediId)
                .mftId(mftId)
                .formatId(id + 300)
                .formatCode(formatCode)
                .formatDescription("Description for " + formatCode)
                .active(true)
                .createdBy("testUser")
                .isParent(false)
                .actionType("CREATE")
                .refId("REF" + id)
                .envelope("ENVELOPE" + id)
                .transformerName("transformer" + id)
                .createdDateUtc(new Date())
                .lastModifiedBy("testUser")
                .lastModifiedByDateUtc(new Date())
                .build();
    }

    private SubscriptionIPF createCompleteSubscriptionIPF() {
        return SubscriptionIPF.builder()
                .networkParticipantId(999)
                .integrationProfileFormatId(1099)
                .integrationProfileId(1199)
                .ediId("EDI999")
                .mftId("MFT999")
                .formatId(1299)
                .formatCode("COMPLETE_FORMAT")
                .formatDescription("Complete Format Description")
                .active(true)
                .createdBy("completeUser")
                .isParent(true)
                .actionType("UPDATE")
                .refId("REFCOMPLETE")
                .envelope("ENVELOPE_COMPLETE")
                .transformerName("completeTransformer")
                .createdDateUtc(new Date())
                .lastModifiedBy("completeModifier")
                .lastModifiedByDateUtc(new Date())
                .build();
    }
}
