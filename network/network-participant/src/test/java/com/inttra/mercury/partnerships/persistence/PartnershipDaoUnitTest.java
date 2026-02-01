package com.inttra.mercury.partnerships.persistence;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("PartnershipDao - Unit Tests")
class PartnershipDaoUnitTest {

    @Mock
    private PartnershipMapper partnershipMapper;

    @InjectMocks
    private PartnershipDao partnershipDao;

    private InttraPrincipal testPrincipal;
    private Partnership testPartnership;
    private static final Integer SOURCE_PARTICIPANT_ID = 100;
    private static final Integer TARGET_PARTICIPANT_ID = 200;
    private static final String USER_ID = "test-user-123";

    @BeforeEach
    void setUp() {
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId(USER_ID);

        testPartnership = Partnership.builder()
                .sourceNetworkParticipantId(SOURCE_PARTICIPANT_ID)
                .targetNetworkParticipantId(TARGET_PARTICIPANT_ID)
                .build();
    }

    // ============ getPartnerships Tests ============

    @Test
    @DisplayName("getPartnerships - with valid participant id - should return partnerships")
    void getPartnerships_withValidParticipantId_shouldReturnPartnerships() {
        // Given
        List<Partnership> expectedPartnerships = createTestPartnerships();
        when(partnershipMapper.select(SOURCE_PARTICIPANT_ID)).thenReturn(expectedPartnerships);

        // When
        List<Partnership> result = partnershipDao.getPartnerships(SOURCE_PARTICIPANT_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(partnershipMapper, times(1)).select(SOURCE_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getPartnerships - with participant id having no partnerships - should return empty list")
    void getPartnerships_withParticipantIdHavingNoPartnerships_shouldReturnEmptyList() {
        // Given
        when(partnershipMapper.select(SOURCE_PARTICIPANT_ID)).thenReturn(Collections.emptyList());

        // When
        List<Partnership> result = partnershipDao.getPartnerships(SOURCE_PARTICIPANT_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(partnershipMapper, times(1)).select(SOURCE_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getPartnerships - with null participant id - should call mapper with null")
    void getPartnerships_withNullParticipantId_shouldCallMapperWithNull() {
        // Given
        when(partnershipMapper.select(null)).thenReturn(Collections.emptyList());

        // When
        List<Partnership> result = partnershipDao.getPartnerships(null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(partnershipMapper, times(1)).select(null);
    }

    @Test
    @DisplayName("getPartnerships - with zero participant id - should return partnerships")
    void getPartnerships_withZeroParticipantId_shouldReturnPartnerships() {
        // Given
        when(partnershipMapper.select(0)).thenReturn(Collections.emptyList());

        // When
        List<Partnership> result = partnershipDao.getPartnerships(0);

        // Then
        assertNotNull(result);
        verify(partnershipMapper, times(1)).select(0);
    }

    // ============ getPartnershipDetails Tests ============

    @Test
    @DisplayName("getPartnershipDetails - with valid participant id - should return partnership details")
    void getPartnershipDetails_withValidParticipantId_shouldReturnPartnershipDetails() {
        // Given
        List<Partnership> expectedDetails = createTestPartnershipsWithDetails();
        when(partnershipMapper.selectDetail(SOURCE_PARTICIPANT_ID)).thenReturn(expectedDetails);

        // When
        List<Partnership> result = partnershipDao.getPartnershipDetails(SOURCE_PARTICIPANT_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertNotNull(result.get(0).getLastModifiedBy());
        assertNotNull(result.get(0).getLastModifiedDateUtc());
        verify(partnershipMapper, times(1)).selectDetail(SOURCE_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getPartnershipDetails - with participant id having no partnerships - should return empty list")
    void getPartnershipDetails_withParticipantIdHavingNoPartnerships_shouldReturnEmptyList() {
        // Given
        when(partnershipMapper.selectDetail(SOURCE_PARTICIPANT_ID)).thenReturn(Collections.emptyList());

        // When
        List<Partnership> result = partnershipDao.getPartnershipDetails(SOURCE_PARTICIPANT_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(partnershipMapper, times(1)).selectDetail(SOURCE_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getPartnershipDetails - with null participant id - should call mapper with null")
    void getPartnershipDetails_withNullParticipantId_shouldCallMapperWithNull() {
        // Given
        when(partnershipMapper.selectDetail(null)).thenReturn(Collections.emptyList());

        // When
        List<Partnership> result = partnershipDao.getPartnershipDetails(null);

        // Then
        assertNotNull(result);
        verify(partnershipMapper, times(1)).selectDetail(null);
    }

    // ============ addParticipantPartnerships Tests ============

    @Test
    @DisplayName("addParticipantPartnerships - with new partnerships - should add all partnerships")
    void addParticipantPartnerships_withNewPartnerships_shouldAddAllPartnerships() {
        // Given
        List<Partnership> partnerships = createTestPartnerships();
        when(partnershipMapper.checkPartnershipExists(any(Partnership.class))).thenReturn(0);

        // When
        List<Partnership> result = partnershipDao.addParticipantPartnerships(testPrincipal, partnerships);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(partnershipMapper, times(2)).checkPartnershipExists(any(Partnership.class));
        verify(partnershipMapper, times(2)).addParticipantPartnership(any(Partnership.class));

        // Verify that lastModifiedDateUtc and lastModifiedBy were set
        ArgumentCaptor<Partnership> captor = ArgumentCaptor.forClass(Partnership.class);
        verify(partnershipMapper, times(2)).addParticipantPartnership(captor.capture());
        List<Partnership> capturedPartnerships = captor.getAllValues();
        
        for (Partnership p : capturedPartnerships) {
            assertNotNull(p.getLastModifiedDateUtc());
            assertEquals(USER_ID, p.getLastModifiedBy());
        }
    }

    @Test
    @DisplayName("addParticipantPartnerships - with existing partnerships - should skip existing")
    void addParticipantPartnerships_withExistingPartnerships_shouldSkipExisting() {
        // Given
        List<Partnership> partnerships = createTestPartnerships();
        when(partnershipMapper.checkPartnershipExists(any(Partnership.class))).thenReturn(1);

        // When
        List<Partnership> result = partnershipDao.addParticipantPartnerships(testPrincipal, partnerships);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(partnershipMapper, times(2)).checkPartnershipExists(any(Partnership.class));
        verify(partnershipMapper, never()).addParticipantPartnership(any(Partnership.class));
    }

    @Test
    @DisplayName("addParticipantPartnerships - with mixed new and existing - should add only new")
    void addParticipantPartnerships_withMixedNewAndExisting_shouldAddOnlyNew() {
        // Given
        List<Partnership> partnerships = createTestPartnerships();
        
        // First partnership doesn't exist, second one does
        when(partnershipMapper.checkPartnershipExists(partnerships.get(0))).thenReturn(0);
        when(partnershipMapper.checkPartnershipExists(partnerships.get(1))).thenReturn(1);

        // When
        List<Partnership> result = partnershipDao.addParticipantPartnerships(testPrincipal, partnerships);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(partnershipMapper, times(2)).checkPartnershipExists(any(Partnership.class));
        verify(partnershipMapper, times(1)).addParticipantPartnership(any(Partnership.class));
    }

    @Test
    @DisplayName("addParticipantPartnerships - with empty list - should return empty list")
    void addParticipantPartnerships_withEmptyList_shouldReturnEmptyList() {
        // Given
        List<Partnership> partnerships = Collections.emptyList();

        // When
        List<Partnership> result = partnershipDao.addParticipantPartnerships(testPrincipal, partnerships);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(partnershipMapper, never()).checkPartnershipExists(any(Partnership.class));
        verify(partnershipMapper, never()).addParticipantPartnership(any(Partnership.class));
    }

    @Test
    @DisplayName("addParticipantPartnerships - with single partnership - should add partnership")
    void addParticipantPartnerships_withSinglePartnership_shouldAddPartnership() {
        // Given
        List<Partnership> partnerships = List.of(testPartnership);
        when(partnershipMapper.checkPartnershipExists(any(Partnership.class))).thenReturn(0);

        // When
        List<Partnership> result = partnershipDao.addParticipantPartnerships(testPrincipal, partnerships);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(partnershipMapper, times(1)).checkPartnershipExists(any(Partnership.class));
        verify(partnershipMapper, times(1)).addParticipantPartnership(any(Partnership.class));
    }

    @Test
    @DisplayName("addParticipantPartnerships - should set lastModifiedDateUtc")
    void addParticipantPartnerships_shouldSetLastModifiedDateUtc() {
        // Given
        List<Partnership> partnerships = List.of(testPartnership);
        when(partnershipMapper.checkPartnershipExists(any(Partnership.class))).thenReturn(0);

        // When
        List<Partnership> result = partnershipDao.addParticipantPartnerships(testPrincipal, partnerships);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertNotNull(result.get(0).getLastModifiedDateUtc());
    }

    @Test
    @DisplayName("addParticipantPartnerships - should set lastModifiedBy from principal")
    void addParticipantPartnerships_shouldSetLastModifiedByFromPrincipal() {
        // Given
        List<Partnership> partnerships = List.of(testPartnership);
        when(partnershipMapper.checkPartnershipExists(any(Partnership.class))).thenReturn(0);

        // When
        List<Partnership> result = partnershipDao.addParticipantPartnerships(testPrincipal, partnerships);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(USER_ID, result.get(0).getLastModifiedBy());
    }

    // ============ deleteParticipantPartnerships Tests ============

    @Test
    @DisplayName("deleteParticipantPartnerships - with valid partnership - should delete partnership")
    void deleteParticipantPartnerships_withValidPartnership_shouldDeletePartnership() {
        // When
        partnershipDao.deleteParticipantPartnerships(testPartnership);

        // Then
        verify(partnershipMapper, times(1)).deleteParticipantPartnership(testPartnership);
    }

    @Test
    @DisplayName("deleteParticipantPartnerships - with partnership having null fields - should still delete")
    void deleteParticipantPartnerships_withPartnershipHavingNullFields_shouldStillDelete() {
        // Given
        Partnership partnership = Partnership.builder()
                .sourceNetworkParticipantId(null)
                .targetNetworkParticipantId(null)
                .build();

        // When
        partnershipDao.deleteParticipantPartnerships(partnership);

        // Then
        verify(partnershipMapper, times(1)).deleteParticipantPartnership(partnership);
    }

    @Test
    @DisplayName("deleteParticipantPartnerships - with partnership having only source id - should delete")
    void deleteParticipantPartnerships_withPartnershipHavingOnlySourceId_shouldDelete() {
        // Given
        Partnership partnership = Partnership.builder()
                .sourceNetworkParticipantId(SOURCE_PARTICIPANT_ID)
                .build();

        // When
        partnershipDao.deleteParticipantPartnerships(partnership);

        // Then
        verify(partnershipMapper, times(1)).deleteParticipantPartnership(partnership);
    }

    @Test
    @DisplayName("deleteParticipantPartnerships - with partnership having all fields - should delete")
    void deleteParticipantPartnerships_withPartnershipHavingAllFields_shouldDelete() {
        // Given
        Partnership partnership = Partnership.builder()
                .sourceNetworkParticipantId(SOURCE_PARTICIPANT_ID)
                .targetNetworkParticipantId(TARGET_PARTICIPANT_ID)
                .lastModifiedBy("user123")
                .lastModifiedDateUtc(new Date())
                .build();

        // When
        partnershipDao.deleteParticipantPartnerships(partnership);

        // Then
        verify(partnershipMapper, times(1)).deleteParticipantPartnership(partnership);
    }

    // ============ Helper Methods ============

    private List<Partnership> createTestPartnerships() {
        List<Partnership> partnerships = new ArrayList<>();
        partnerships.add(Partnership.builder()
                .sourceNetworkParticipantId(SOURCE_PARTICIPANT_ID)
                .targetNetworkParticipantId(TARGET_PARTICIPANT_ID)
                .build());
        partnerships.add(Partnership.builder()
                .sourceNetworkParticipantId(SOURCE_PARTICIPANT_ID)
                .targetNetworkParticipantId(300)
                .build());
        return partnerships;
    }

    private List<Partnership> createTestPartnershipsWithDetails() {
        List<Partnership> partnerships = new ArrayList<>();
        partnerships.add(Partnership.builder()
                .sourceNetworkParticipantId(SOURCE_PARTICIPANT_ID)
                .targetNetworkParticipantId(TARGET_PARTICIPANT_ID)
                .lastModifiedBy("user1")
                .lastModifiedDateUtc(new Date())
                .build());
        partnerships.add(Partnership.builder()
                .sourceNetworkParticipantId(SOURCE_PARTICIPANT_ID)
                .targetNetworkParticipantId(300)
                .lastModifiedBy("user2")
                .lastModifiedDateUtc(new Date())
                .build());
        return partnerships;
    }
}
