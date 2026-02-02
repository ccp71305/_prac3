package com.inttra.mercury.messageregister.resources;

import com.inttra.mercury.messageRegister.model.MessageRegister;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponse;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponseEnum;
import com.inttra.mercury.messageRegister.model.RegisterRequest;
import com.inttra.mercury.messageRegister.model.RegisterUpdateResponse;
import com.inttra.mercury.messageRegister.model.RegisterUpdateResponseEnum;
import com.inttra.mercury.messageRegister.resources.MessageRegisterResource;
import com.inttra.mercury.messageRegister.service.MessageRegisterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("MessageRegisterResource - Unit Tests")
class MessageRegisterResourceUnitTests {

    @Mock
    private MessageRegisterService messageRegisterService;

    private MessageRegisterResource resource;

    @BeforeEach
    void setUp() {
        resource = new MessageRegisterResource(messageRegisterService);
    }

    // Constructor Tests

    @Test
    @DisplayName("constructor - with valid service - should initialize successfully")
    void constructor_withValidService_shouldInitializeSuccessfully() {
        // When
        MessageRegisterResource newResource = new MessageRegisterResource(messageRegisterService);

        // Then
        assertNotNull(newResource);
    }

    // registerCreate Tests

    @Test
    @DisplayName("registerCreate - with valid request - should return create response")
    void registerCreate_withValidRequest_shouldReturnCreateResponse() {
        // Given
        RegisterRequest request = new RegisterRequest("test-key-123", 300);
        RegisterCreateResponse expectedResponse = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);

        when(messageRegisterService.createMessageRegister(request)).thenReturn(expectedResponse);

        // When
        RegisterCreateResponse result = resource.registerCreate(request);

        // Then
        assertNotNull(result);
        assertEquals(RegisterCreateResponseEnum.CREATED, result.getResponse());

        verify(messageRegisterService, times(1)).createMessageRegister(request);
    }

    @Test
    @DisplayName("registerCreate - with different key - should process successfully")
    void registerCreate_withDifferentKey_shouldProcessSuccessfully() {
        // Given
        RegisterRequest request = new RegisterRequest("another-key-456", 600);
        RegisterCreateResponse expectedResponse = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);

        when(messageRegisterService.createMessageRegister(request)).thenReturn(expectedResponse);

        // When
        RegisterCreateResponse result = resource.registerCreate(request);

        // Then
        assertNotNull(result);
        assertEquals(expectedResponse, result);

        verify(messageRegisterService, times(1)).createMessageRegister(request);
    }

    @Test
    @DisplayName("registerCreate - with zero TTL - should process")
    void registerCreate_withZeroTTL_shouldProcess() {
        // Given
        RegisterRequest request = new RegisterRequest("key-with-zero-ttl", 0);
        RegisterCreateResponse expectedResponse = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);

        when(messageRegisterService.createMessageRegister(request)).thenReturn(expectedResponse);

        // When
        RegisterCreateResponse result = resource.registerCreate(request);

        // Then
        assertNotNull(result);

        verify(messageRegisterService, times(1)).createMessageRegister(request);
    }

    @Test
    @DisplayName("registerCreate - with large TTL - should process")
    void registerCreate_withLargeTTL_shouldProcess() {
        // Given
        RegisterRequest request = new RegisterRequest("key-large-ttl", Integer.MAX_VALUE);
        RegisterCreateResponse expectedResponse = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);

        when(messageRegisterService.createMessageRegister(request)).thenReturn(expectedResponse);

        // When
        RegisterCreateResponse result = resource.registerCreate(request);

        // Then
        assertNotNull(result);

        verify(messageRegisterService, times(1)).createMessageRegister(request);
    }

    @Test
    @DisplayName("registerCreate - when service throws exception - should log and rethrow")
    void registerCreate_whenServiceThrowsException_shouldLogAndRethrow() {
        // Given
        RegisterRequest request = new RegisterRequest("error-key", 300);
        RuntimeException expectedException = new RuntimeException("Database connection failed");

        when(messageRegisterService.createMessageRegister(request)).thenThrow(expectedException);

        // When & Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> 
            resource.registerCreate(request)
        );

        assertEquals("Database connection failed", thrown.getMessage());

        verify(messageRegisterService, times(1)).createMessageRegister(request);
    }

    @Test
    @DisplayName("registerCreate - when service throws IllegalArgumentException - should rethrow")
    void registerCreate_whenServiceThrowsIllegalArgumentException_shouldRethrow() {
        // Given
        RegisterRequest request = new RegisterRequest("invalid-key", -1);
        IllegalArgumentException expectedException = new IllegalArgumentException("Invalid TTL");

        when(messageRegisterService.createMessageRegister(request)).thenThrow(expectedException);

        // When & Then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> 
            resource.registerCreate(request)
        );

        assertEquals("Invalid TTL", thrown.getMessage());

        verify(messageRegisterService, times(1)).createMessageRegister(request);
    }

    @Test
    @DisplayName("registerCreate - with null pointer exception - should rethrow")
    void registerCreate_withNullPointerException_shouldRethrow() {
        // Given
        RegisterRequest request = new RegisterRequest("null-error-key", 300);
        NullPointerException expectedException = new NullPointerException("Null value encountered");

        when(messageRegisterService.createMessageRegister(request)).thenThrow(expectedException);

        // When & Then
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> 
            resource.registerCreate(request)
        );

        assertEquals("Null value encountered", thrown.getMessage());

        verify(messageRegisterService, times(1)).createMessageRegister(request);
    }

    @Test
    @DisplayName("registerCreate - verifies request is passed correctly to service")
    void registerCreate_verifiesRequestIsPassedCorrectlyToService() {
        // Given
        RegisterRequest request = new RegisterRequest("verify-key", 500);
        RegisterCreateResponse expectedResponse = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);

        when(messageRegisterService.createMessageRegister(any(RegisterRequest.class))).thenReturn(expectedResponse);

        // When
        resource.registerCreate(request);

        // Then
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        verify(messageRegisterService).createMessageRegister(requestCaptor.capture());

        RegisterRequest capturedRequest = requestCaptor.getValue();
        assertEquals("verify-key", capturedRequest.getKey());
        assertEquals(500, capturedRequest.getTtl());
    }

    // registerUpdate Tests

    @Test
    @DisplayName("registerUpdate - with valid request - should return update response")
    void registerUpdate_withValidRequest_shouldReturnUpdateResponse() {
        // Given
        RegisterRequest request = new RegisterRequest("update-key-123", 400);
        RegisterUpdateResponse expectedResponse = new RegisterUpdateResponse(RegisterUpdateResponseEnum.UPDATED);

        when(messageRegisterService.updateMessageRegister(request)).thenReturn(expectedResponse);

        // When
        RegisterUpdateResponse result = resource.registerUpdate(request);

        // Then
        assertNotNull(result);
        assertEquals(RegisterUpdateResponseEnum.UPDATED, result.getResponse());

        verify(messageRegisterService, times(1)).updateMessageRegister(request);
    }

    @Test
    @DisplayName("registerUpdate - with different key - should process successfully")
    void registerUpdate_withDifferentKey_shouldProcessSuccessfully() {
        // Given
        RegisterRequest request = new RegisterRequest("another-update-key", 700);
        RegisterUpdateResponse expectedResponse = new RegisterUpdateResponse(RegisterUpdateResponseEnum.UPDATED);

        when(messageRegisterService.updateMessageRegister(request)).thenReturn(expectedResponse);

        // When
        RegisterUpdateResponse result = resource.registerUpdate(request);

        // Then
        assertNotNull(result);
        assertEquals(expectedResponse, result);

        verify(messageRegisterService, times(1)).updateMessageRegister(request);
    }

    @Test
    @DisplayName("registerUpdate - with zero TTL - should process")
    void registerUpdate_withZeroTTL_shouldProcess() {
        // Given
        RegisterRequest request = new RegisterRequest("update-zero-ttl", 0);
        RegisterUpdateResponse expectedResponse = new RegisterUpdateResponse(RegisterUpdateResponseEnum.UPDATED);

        when(messageRegisterService.updateMessageRegister(request)).thenReturn(expectedResponse);

        // When
        RegisterUpdateResponse result = resource.registerUpdate(request);

        // Then
        assertNotNull(result);

        verify(messageRegisterService, times(1)).updateMessageRegister(request);
    }

    @Test
    @DisplayName("registerUpdate - with large TTL - should process")
    void registerUpdate_withLargeTTL_shouldProcess() {
        // Given
        RegisterRequest request = new RegisterRequest("update-large-ttl", 999999);
        RegisterUpdateResponse expectedResponse = new RegisterUpdateResponse(RegisterUpdateResponseEnum.UPDATED);

        when(messageRegisterService.updateMessageRegister(request)).thenReturn(expectedResponse);

        // When
        RegisterUpdateResponse result = resource.registerUpdate(request);

        // Then
        assertNotNull(result);

        verify(messageRegisterService, times(1)).updateMessageRegister(request);
    }

    @Test
    @DisplayName("registerUpdate - verifies request is passed correctly to service")
    void registerUpdate_verifiesRequestIsPassedCorrectlyToService() {
        // Given
        RegisterRequest request = new RegisterRequest("verify-update-key", 800);
        RegisterUpdateResponse expectedResponse = new RegisterUpdateResponse(RegisterUpdateResponseEnum.UPDATED);

        when(messageRegisterService.updateMessageRegister(any(RegisterRequest.class))).thenReturn(expectedResponse);

        // When
        resource.registerUpdate(request);

        // Then
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        verify(messageRegisterService).updateMessageRegister(requestCaptor.capture());

        RegisterRequest capturedRequest = requestCaptor.getValue();
        assertEquals("verify-update-key", capturedRequest.getKey());
        assertEquals(800, capturedRequest.getTtl());
    }

    // deleteRegister Tests

    @Test
    @DisplayName("deleteRegister - with valid key - should delete successfully")
    void deleteRegister_withValidKey_shouldDeleteSuccessfully() {
        // Given
        String key = "delete-key-123";

        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));

        // When
        resource.deleteRegister(key);

        // Then
        verify(messageRegisterService, times(1)).deleteMessageRegister(any(MessageRegister.class));
    }

    @Test
    @DisplayName("deleteRegister - with different key - should delete successfully")
    void deleteRegister_withDifferentKey_shouldDeleteSuccessfully() {
        // Given
        String key = "another-delete-key";

        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));

        // When
        resource.deleteRegister(key);

        // Then
        verify(messageRegisterService, times(1)).deleteMessageRegister(any(MessageRegister.class));
    }

    @Test
    @DisplayName("deleteRegister - with empty key - should process")
    void deleteRegister_withEmptyKey_shouldProcess() {
        // Given
        String key = "";

        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));

        // When
        resource.deleteRegister(key);

        // Then
        verify(messageRegisterService, times(1)).deleteMessageRegister(any(MessageRegister.class));
    }

    @Test
    @DisplayName("deleteRegister - with null key - should process")
    void deleteRegister_withNullKey_shouldProcess() {
        // Given
        String key = null;

        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));

        // When
        resource.deleteRegister(key);

        // Then
        verify(messageRegisterService, times(1)).deleteMessageRegister(any(MessageRegister.class));
    }

    @Test
    @DisplayName("deleteRegister - verifies MessageRegister is created with correct key")
    void deleteRegister_verifiesMessageRegisterIsCreatedWithCorrectKey() {
        // Given
        String key = "verify-delete-key";

        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));

        // When
        resource.deleteRegister(key);

        // Then
        ArgumentCaptor<MessageRegister> registerCaptor = ArgumentCaptor.forClass(MessageRegister.class);
        verify(messageRegisterService).deleteMessageRegister(registerCaptor.capture());

        MessageRegister capturedRegister = registerCaptor.getValue();
        assertEquals(key, capturedRegister.getId());
    }

    @Test
    @DisplayName("deleteRegister - with special characters in key - should process")
    void deleteRegister_withSpecialCharactersInKey_shouldProcess() {
        // Given
        String key = "key-with-special!@#$%^&*()";

        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));

        // When
        resource.deleteRegister(key);

        // Then
        verify(messageRegisterService, times(1)).deleteMessageRegister(any(MessageRegister.class));
    }

    // deleteAllRegister Tests

    @Test
    @DisplayName("deleteAllRegister - should delete all successfully")
    void deleteAllRegister_shouldDeleteAllSuccessfully() {
        // Given
        doNothing().when(messageRegisterService).deleteAllMessageRegisters();

        // When
        resource.deleteAllRegister();

        // Then
        verify(messageRegisterService, times(1)).deleteAllMessageRegisters();
    }

    @Test
    @DisplayName("deleteAllRegister - called multiple times - should invoke service each time")
    void deleteAllRegister_calledMultipleTimes_shouldInvokeServiceEachTime() {
        // Given
        doNothing().when(messageRegisterService).deleteAllMessageRegisters();

        // When
        resource.deleteAllRegister();
        resource.deleteAllRegister();

        // Then
        verify(messageRegisterService, times(2)).deleteAllMessageRegisters();
    }

    @Test
    @DisplayName("deleteAllRegister - when service throws exception - should propagate")
    void deleteAllRegister_whenServiceThrowsException_shouldPropagate() {
        // Given
        RuntimeException expectedException = new RuntimeException("Delete all failed");

        doThrow(expectedException).when(messageRegisterService).deleteAllMessageRegisters();

        // When & Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> 
            resource.deleteAllRegister()
        );

        assertEquals("Delete all failed", thrown.getMessage());

        verify(messageRegisterService, times(1)).deleteAllMessageRegisters();
    }

    // Integration Tests - Method Interaction

    @Test
    @DisplayName("create then update - should call both services")
    void createThenUpdate_shouldCallBothServices() {
        // Given
        RegisterRequest createRequest = new RegisterRequest("integration-key", 300);
        RegisterRequest updateRequest = new RegisterRequest("integration-key", 600);

        RegisterCreateResponse createResponse = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);
        RegisterUpdateResponse updateResponse = new RegisterUpdateResponse(RegisterUpdateResponseEnum.UPDATED);

        when(messageRegisterService.createMessageRegister(createRequest)).thenReturn(createResponse);
        when(messageRegisterService.updateMessageRegister(updateRequest)).thenReturn(updateResponse);

        // When
        resource.registerCreate(createRequest);
        resource.registerUpdate(updateRequest);

        // Then
        verify(messageRegisterService, times(1)).createMessageRegister(createRequest);
        verify(messageRegisterService, times(1)).updateMessageRegister(updateRequest);
    }

    @Test
    @DisplayName("create then delete - should call both services")
    void createThenDelete_shouldCallBothServices() {
        // Given
        RegisterRequest createRequest = new RegisterRequest("integration-key-2", 300);
        String deleteKey = "integration-key-2";

        RegisterCreateResponse createResponse = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);

        when(messageRegisterService.createMessageRegister(createRequest)).thenReturn(createResponse);
        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));

        // When
        resource.registerCreate(createRequest);
        resource.deleteRegister(deleteKey);

        // Then
        verify(messageRegisterService, times(1)).createMessageRegister(createRequest);
        verify(messageRegisterService, times(1)).deleteMessageRegister(any(MessageRegister.class));
    }

    @Test
    @DisplayName("constructor and methods - verify service is properly injected and used")
    void constructorAndMethods_verifyServiceIsProperlyInjectedAndUsed() {
        // Given
        MessageRegisterService service = org.mockito.Mockito.mock(MessageRegisterService.class);
        MessageRegisterResource newResource = new MessageRegisterResource(service);

        RegisterRequest request = new RegisterRequest("test-key", 300);
        RegisterCreateResponse response = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);

        when(service.createMessageRegister(request)).thenReturn(response);

        // When
        RegisterCreateResponse result = newResource.registerCreate(request);

        // Then
        assertNotNull(result);
        verify(service, times(1)).createMessageRegister(request);
    }
}
