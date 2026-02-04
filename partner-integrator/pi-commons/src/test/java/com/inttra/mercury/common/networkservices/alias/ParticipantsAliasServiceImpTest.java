package com.inttra.mercury.common.networkservices.alias;

import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.alias.model.Alias;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParticipantsAliasServiceImpTest {

    private static final String BASE_URI = "http://localhost:8080/api/aliases";
    private static final String ALIAS_NAME = "test-alias";
    private static final int ALIAS_OWNER_ID = 123;
    private static final int PARTICIPANT_ID = 456;
    private static final int OWNER_ID = 789;

    @Mock
    private ServiceDefinition serviceDefinition;

    @Mock
    private NetworkServiceClient client;

    private ParticipantsAliasServiceImp service;

    @BeforeEach
    void setUp() {
        when(serviceDefinition.getUri()).thenReturn(BASE_URI);
        service = new ParticipantsAliasServiceImp(serviceDefinition, client);
    }

    // ==================== Tests for getByAliasName ====================

    @Test
    void testGetByAliasName_WhenAliasFound_ShouldReturnAlias() {
        // Given
        Alias expectedAlias = new Alias();
        when(client.get(anyString(), any(MultivaluedMap.class), eq(Alias.class)))
            .thenReturn(Optional.of(expectedAlias));

        // When
        Optional<Alias> result = service.getByAliasName(ALIAS_NAME, ALIAS_OWNER_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(expectedAlias, result.get());
    }

    @Test
    void testGetByAliasName_WhenAliasNotFound_ShouldReturnEmpty() {
        // Given
        when(client.get(anyString(), any(MultivaluedMap.class), eq(Alias.class)))
            .thenReturn(Optional.empty());

        // When
        Optional<Alias> result = service.getByAliasName(ALIAS_NAME, ALIAS_OWNER_ID);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void testGetByAliasName_ShouldBuildCorrectUri() {
        // Given
        ArgumentCaptor<String> uriCaptor = ArgumentCaptor.forClass(String.class);
        when(client.get(uriCaptor.capture(), any(MultivaluedMap.class), eq(Alias.class)))
            .thenReturn(Optional.empty());

        // When
        service.getByAliasName(ALIAS_NAME, ALIAS_OWNER_ID);

        // Then
        assertEquals(BASE_URI + "/" + ALIAS_NAME, uriCaptor.getValue());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetByAliasName_ShouldPassCorrectParams() {
        // Given
        ArgumentCaptor<MultivaluedMap<String, Object>> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        when(client.get(anyString(), paramsCaptor.capture(), eq(Alias.class)))
            .thenReturn(Optional.empty());

        // When
        service.getByAliasName(ALIAS_NAME, ALIAS_OWNER_ID);

        // Then
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(ALIAS_OWNER_ID, capturedParams.getFirst("participantId"));
    }

    // ==================== Tests for getByParticipantId ====================

    @Test
    void testGetByParticipantId_WhenAliasFound_ShouldReturnAlias() {
        // Given
        Alias expectedAlias = new Alias();
        when(client.get(anyString(), any(MultivaluedMap.class), eq(Alias.class)))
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
        when(client.get(anyString(), any(MultivaluedMap.class), eq(Alias.class)))
            .thenReturn(Optional.empty());

        // When
        Optional<Alias> result = service.getByParticipantId(PARTICIPANT_ID, OWNER_ID);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void testGetByParticipantId_ShouldBuildCorrectUri() {
        // Given
        ArgumentCaptor<String> uriCaptor = ArgumentCaptor.forClass(String.class);
        when(client.get(uriCaptor.capture(), any(MultivaluedMap.class), eq(Alias.class)))
            .thenReturn(Optional.empty());

        // When
        service.getByParticipantId(PARTICIPANT_ID, OWNER_ID);

        // Then
        // Original URI: http://localhost:8080/api/aliases
        // Modified URI: http://localhost:8080/api/456/aliases (replace "aliases" with "456/aliases")
        String expectedUri = BASE_URI.replace("aliases", PARTICIPANT_ID + "/aliases");
        assertEquals(expectedUri, uriCaptor.getValue());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetByParticipantId_ShouldPassCorrectParams() {
        // Given
        ArgumentCaptor<MultivaluedMap<String, Object>> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        when(client.get(anyString(), paramsCaptor.capture(), eq(Alias.class)))
            .thenReturn(Optional.empty());

        // When
        service.getByParticipantId(PARTICIPANT_ID, OWNER_ID);

        // Then
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(OWNER_ID, capturedParams.getFirst("ownerId"));
    }

    @Test
    void testGetByParticipantId_ShouldCallClientGet() {
        // Given
        when(client.get(anyString(), any(MultivaluedMap.class), eq(Alias.class)))
            .thenReturn(Optional.empty());

        // When
        service.getByParticipantId(PARTICIPANT_ID, OWNER_ID);

        // Then
        verify(client).get(anyString(), any(MultivaluedMap.class), eq(Alias.class));
    }

    @Test
    void testGetByAliasName_ShouldCallClientGet() {
        // Given
        when(client.get(anyString(), any(MultivaluedMap.class), eq(Alias.class)))
            .thenReturn(Optional.empty());

        // When
        service.getByAliasName(ALIAS_NAME, ALIAS_OWNER_ID);

        // Then
        verify(client).get(anyString(), any(MultivaluedMap.class), eq(Alias.class));
    }
}
