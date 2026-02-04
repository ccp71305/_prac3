package com.inttra.mercury.common.networkservices.alias;

import com.inttra.mercury.common.networkservices.ServiceCache;
import com.inttra.mercury.common.networkservices.alias.model.Alias;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParticipantsAliasServiceCacheImplTest {

    private static final String ALIAS_NAME = "test-alias";
    private static final int OWNER_ID = 123;
    private static final int PARTICIPANT_ID = 456;

    @Mock
    private ServiceCache<ParticipantAliasCacheKey, Alias> serviceCache;

    private ParticipantsAliasServiceCacheImpl service;

    @BeforeEach
    void setUp() {
        service = new ParticipantsAliasServiceCacheImpl(serviceCache);
    }

    // ==================== Tests for getByAliasName ====================

    @Test
    void testGetByAliasName_WhenAliasFound_ShouldReturnAlias() {
        // Given
        Alias expectedAlias = new Alias();
        when(serviceCache.getValue(any(ParticipantAliasCacheKey.class)))
            .thenReturn(Optional.of(expectedAlias));

        // When
        Optional<Alias> result = service.getByAliasName(ALIAS_NAME, OWNER_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(expectedAlias, result.get());
    }

    @Test
    void testGetByAliasName_WhenAliasNotFound_ShouldReturnEmpty() {
        // Given
        when(serviceCache.getValue(any(ParticipantAliasCacheKey.class)))
            .thenReturn(Optional.empty());

        // When
        Optional<Alias> result = service.getByAliasName(ALIAS_NAME, OWNER_ID);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void testGetByAliasName_ShouldBuildCorrectCacheKey() {
        // Given
        ArgumentCaptor<ParticipantAliasCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAliasCacheKey.class);
        when(serviceCache.getValue(keyCaptor.capture()))
            .thenReturn(Optional.empty());

        // When
        service.getByAliasName(ALIAS_NAME, OWNER_ID);

        // Then
        ParticipantAliasCacheKey capturedKey = keyCaptor.getValue();
        assertEquals(ALIAS_NAME, capturedKey.getAliasName());
        assertEquals(OWNER_ID, capturedKey.getOwnerId());
    }

    @Test
    void testGetByAliasName_ShouldCallServiceCacheGetValue() {
        // Given
        when(serviceCache.getValue(any(ParticipantAliasCacheKey.class)))
            .thenReturn(Optional.empty());

        // When
        service.getByAliasName(ALIAS_NAME, OWNER_ID);

        // Then
        verify(serviceCache).getValue(any(ParticipantAliasCacheKey.class));
    }

    // ==================== Tests for getByParticipantId ====================

    @Test
    void testGetByParticipantId_WhenAliasFound_ShouldReturnAlias() {
        // Given
        Alias expectedAlias = new Alias();
        when(serviceCache.getValue(any(ParticipantAliasCacheKey.class)))
            .thenReturn(Optional.of(expectedAlias));

        // When
        Optional<Alias> result = service.getByParticipantId(PARTICIPANT_ID, OWNER_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(expectedAlias, result.get());
    }

    @Test
    void testGetByParticipantId_WhenAliasNotFound_ShouldReturnEmpty() {
        // Given
        when(serviceCache.getValue(any(ParticipantAliasCacheKey.class)))
            .thenReturn(Optional.empty());

        // When
        Optional<Alias> result = service.getByParticipantId(PARTICIPANT_ID, OWNER_ID);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void testGetByParticipantId_ShouldBuildCorrectCacheKey() {
        // Given
        ArgumentCaptor<ParticipantAliasCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAliasCacheKey.class);
        when(serviceCache.getValue(keyCaptor.capture()))
            .thenReturn(Optional.empty());

        // When
        service.getByParticipantId(PARTICIPANT_ID, OWNER_ID);

        // Then
        ParticipantAliasCacheKey capturedKey = keyCaptor.getValue();
        assertEquals(PARTICIPANT_ID, capturedKey.getParticipantId());
        assertEquals(OWNER_ID, capturedKey.getOwnerId());
    }

    @Test
    void testGetByParticipantId_ShouldCallServiceCacheGetValue() {
        // Given
        when(serviceCache.getValue(any(ParticipantAliasCacheKey.class)))
            .thenReturn(Optional.empty());

        // When
        service.getByParticipantId(PARTICIPANT_ID, OWNER_ID);

        // Then
        verify(serviceCache).getValue(any(ParticipantAliasCacheKey.class));
    }
}
