package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("SSMParameterLookUp - Unit Tests")
class SSMParameterLookUpUnitTest {

    private AWSSimpleSystemsManagement mockSsmClient;

    @BeforeEach
    void setUp() throws Exception {
        // Create mock SSM client
        mockSsmClient = mock(AWSSimpleSystemsManagement.class);
        
        // Replace the static ssmClient field with our mock using reflection
        // This works with the --add-opens flags in the pom.xml surefire configuration
        Field ssmClientField = SSMParameterLookUp.class.getDeclaredField("ssmClient");
        ssmClientField.setAccessible(true);
        
        // Use reflection to bypass the final modifier check
        // First, get the FieldAccessor
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field unsafeField = unsafeClass.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            Object unsafe = unsafeField.get(null);
            
            // Get the static field base and offset
            java.lang.reflect.Method staticFieldBaseMethod = unsafeClass.getMethod("staticFieldBase", Field.class);
            java.lang.reflect.Method staticFieldOffsetMethod = unsafeClass.getMethod("staticFieldOffset", Field.class);
            java.lang.reflect.Method putObjectMethod = unsafeClass.getMethod("putObject", Object.class, long.class, Object.class);
            
            Object base = staticFieldBaseMethod.invoke(unsafe, ssmClientField);
            long offset = (long) staticFieldOffsetMethod.invoke(unsafe, ssmClientField);
            putObjectMethod.invoke(unsafe, base, offset, mockSsmClient);
        } catch (Exception e) {
            // Fallback: try direct set (works if modifiers are accessible)
            ssmClientField.set(null, mockSsmClient);
        }
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/test/path/secret")
    @DisplayName("getClientSecretFromSSM - with valid parameter path - should return secret value")
    void getClientSecretFromSSM_withValidParameterPath_shouldReturnSecretValue() {
        // Given
        String expectedSecret = "test-secret-value";
        Parameter parameter = new Parameter()
                .withName("/test/path/secret")
                .withValue(expectedSecret);
        
        GetParametersResult result = new GetParametersResult()
                .withParameters(parameter)
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        // When
        String actualSecret = SSMParameterLookUp.getClientSecretFromSSM();
        
        // Then
        assertNotNull(actualSecret);
        assertEquals(expectedSecret, actualSecret);
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "")
    @DisplayName("getClientSecretFromSSM - with empty parameter path - should throw RuntimeException")
    void getClientSecretFromSSM_withEmptyParameterPath_shouldThrowRuntimeException() {
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            SSMParameterLookUp.getClientSecretFromSSM()
        );
        
        assertEquals("AWS Parameter Store managed variable cannot be blank", exception.getMessage());
    }

    @Test
    @DisplayName("getClientSecretFromSSM - with null parameter path - should throw RuntimeException")
    void getClientSecretFromSSM_withNullParameterPath_shouldThrowRuntimeException() {
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            SSMParameterLookUp.getClientSecretFromSSM()
        );
        
        assertEquals("AWS Parameter Store managed variable cannot be blank", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/test/parameter")
    @DisplayName("getClientSecretFromSSM - with no results from SSM - should throw RuntimeException")
    void getClientSecretFromSSM_withNoResultsFromSSM_shouldThrowRuntimeException() {
        // Given
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            SSMParameterLookUp.getClientSecretFromSSM()
        );
        
        assertEquals("AWS Parameter Store didn't return any value", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/invalid/key")
    @DisplayName("getClientSecretFromSSM - with invalid parameter key - should throw RuntimeException")
    void getClientSecretFromSSM_withInvalidParameterKey_shouldThrowRuntimeException() {
        // Given
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(Arrays.asList("/invalid/key"));
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            SSMParameterLookUp.getClientSecretFromSSM()
        );
        
        assertNotNull(exception.getMessage());
        assert(exception.getMessage().contains("Invalid parameters requested from AWS Parameter Store"));
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/prod/secret")
    @DisplayName("getClientSecretFromSSM - with multiple parameters returned - should return first parameter value")
    void getClientSecretFromSSM_withMultipleParametersReturned_shouldReturnFirstParameterValue() {
        // Given
        Parameter parameter1 = new Parameter()
                .withName("/prod/secret")
                .withValue("first-secret");
        
        Parameter parameter2 = new Parameter()
                .withName("/prod/secret2")
                .withValue("second-secret");
        
        GetParametersResult result = new GetParametersResult()
                .withParameters(parameter1, parameter2)
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        // When
        String actualSecret = SSMParameterLookUp.getClientSecretFromSSM();
        
        // Then
        assertEquals("first-secret", actualSecret);
    }

    @Test
    @DisplayName("lookup - with null parameter name - should throw RuntimeException")
    void lookup_withNullParameterName_shouldThrowRuntimeException() throws Exception {
        // Given
        Method lookupMethod = SSMParameterLookUp.class.getDeclaredMethod("lookup", String.class);
        lookupMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            lookupMethod.invoke(null, (String) null)
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        assertEquals("AWS Parameter Store managed variable cannot be blank", exception.getCause().getMessage());
    }

    @Test
    @DisplayName("lookup - with empty parameter name - should throw RuntimeException")
    void lookup_withEmptyParameterName_shouldThrowRuntimeException() throws Exception {
        // Given
        Method lookupMethod = SSMParameterLookUp.class.getDeclaredMethod("lookup", String.class);
        lookupMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            lookupMethod.invoke(null, "")
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        assertEquals("AWS Parameter Store managed variable cannot be blank", exception.getCause().getMessage());
    }

    @Test
    @DisplayName("lookup - with valid parameter name but no results - should throw RuntimeException")
    void lookup_withValidParameterNameButNoResults_shouldThrowRuntimeException() throws Exception {
        // Given
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method lookupMethod = SSMParameterLookUp.class.getDeclaredMethod("lookup", String.class);
        lookupMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            lookupMethod.invoke(null, "/test/parameter")
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        assertEquals("AWS Parameter Store didn't return any value", exception.getCause().getMessage());
    }

    @Test
    @DisplayName("lookup - with valid parameter name and results - should return parameter value")
    void lookup_withValidParameterNameAndResults_shouldReturnParameterValue() throws Exception {
        // Given
        String expectedValue = "parameter-value";
        Parameter parameter = new Parameter()
                .withName("/test/parameter")
                .withValue(expectedValue);
        
        GetParametersResult result = new GetParametersResult()
                .withParameters(parameter)
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method lookupMethod = SSMParameterLookUp.class.getDeclaredMethod("lookup", String.class);
        lookupMethod.setAccessible(true);
        
        // When
        String actualValue = (String) lookupMethod.invoke(null, "/test/parameter");
        
        // Then
        assertNotNull(actualValue);
        assertEquals(expectedValue, actualValue);
    }

    @Test
    @DisplayName("fetchParameters - with valid parameter key - should return parameters list")
    void fetchParameters_withValidParameterKey_shouldReturnParametersList() throws Exception {
        // Given
        Parameter parameter = new Parameter()
                .withName("/test/key")
                .withValue("test-value");
        
        GetParametersResult result = new GetParametersResult()
                .withParameters(parameter)
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method fetchParametersMethod = SSMParameterLookUp.class.getDeclaredMethod("fetchParameters", String.class);
        fetchParametersMethod.setAccessible(true);
        
        // When
        @SuppressWarnings("unchecked")
        List<Parameter> parameters = (List<Parameter>) fetchParametersMethod.invoke(null, "/test/key");
        
        // Then
        assertNotNull(parameters);
        assertEquals(1, parameters.size());
        assertEquals("test-value", parameters.get(0).getValue());
    }

    @Test
    @DisplayName("fetchParameters - with invalid parameter key - should throw RuntimeException")
    void fetchParameters_withInvalidParameterKey_shouldThrowRuntimeException() throws Exception {
        // Given
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(Arrays.asList("/invalid/key"));
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method fetchParametersMethod = SSMParameterLookUp.class.getDeclaredMethod("fetchParameters", String.class);
        fetchParametersMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            fetchParametersMethod.invoke(null, "/invalid/key")
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        assert(exception.getCause().getMessage().contains("Invalid parameters requested from AWS Parameter Store"));
    }

    @Test
    @DisplayName("validateResult - with valid result - should not throw")
    void validateResult_withValidResult_shouldNotThrow() throws Exception {
        // Given
        GetParametersResult result = new GetParametersResult()
                .withParameters(new Parameter().withName("test").withValue("value"))
                .withInvalidParameters(Collections.emptyList());
        
        Method validateResultMethod = SSMParameterLookUp.class.getDeclaredMethod("validateResult", GetParametersResult.class);
        validateResultMethod.setAccessible(true);
        
        // When & Then - should not throw
        validateResultMethod.invoke(null, result);
    }

    @Test
    @DisplayName("validateResult - with null invalid parameters - should not throw")
    void validateResult_withNullInvalidParameters_shouldNotThrow() throws Exception {
        // Given
        GetParametersResult result = new GetParametersResult()
                .withParameters(new Parameter().withName("test").withValue("value"))
                .withInvalidParameters((List<String>) null);
        
        Method validateResultMethod = SSMParameterLookUp.class.getDeclaredMethod("validateResult", GetParametersResult.class);
        validateResultMethod.setAccessible(true);
        
        // When & Then - should not throw
        validateResultMethod.invoke(null, result);
    }

    @Test
    @DisplayName("validateResult - with invalid parameters - should throw RuntimeException")
    void validateResult_withInvalidParameters_shouldThrowRuntimeException() throws Exception {
        // Given
        List<String> invalidParams = Arrays.asList("/invalid/param1", "/invalid/param2");
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(invalidParams);
        
        Method validateResultMethod = SSMParameterLookUp.class.getDeclaredMethod("validateResult", GetParametersResult.class);
        validateResultMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            validateResultMethod.invoke(null, result)
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        assert(exception.getCause().getMessage().contains("Invalid parameters requested from AWS Parameter Store"));
        assert(exception.getCause().getMessage().contains("/invalid/param1"));
    }

    @Test
    @DisplayName("validateResult - with empty invalid parameters list - should not throw")
    void validateResult_withEmptyInvalidParametersList_shouldNotThrow() throws Exception {
        // Given
        GetParametersResult result = new GetParametersResult()
                .withParameters(new Parameter().withName("test").withValue("value"))
                .withInvalidParameters(new ArrayList<>());
        
        Method validateResultMethod = SSMParameterLookUp.class.getDeclaredMethod("validateResult", GetParametersResult.class);
        validateResultMethod.setAccessible(true);
        
        // When & Then - should not throw
        validateResultMethod.invoke(null, result);
    }

    @Test
    @DisplayName("lookup - with whitespace parameter name - should call SSM and handle result")
    void lookup_withWhitespaceParameterName_shouldCallSSMAndHandleResult() throws Exception {
        // Given
        // AWS StringUtils.isNullOrEmpty treats whitespace as non-empty, so it will proceed to SSM call
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method lookupMethod = SSMParameterLookUp.class.getDeclaredMethod("lookup", String.class);
        lookupMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            lookupMethod.invoke(null, "   ")
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        assertEquals("AWS Parameter Store didn't return any value", exception.getCause().getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/test/decrypt/parameter")
    @DisplayName("fetchParameters - should call SSM with decryption enabled")
    void fetchParameters_shouldCallSSMWithDecryptionEnabled() throws Exception {
        // Given
        Parameter parameter = new Parameter()
                .withName("/test/decrypt/parameter")
                .withValue("encrypted-value");
        
        GetParametersResult result = new GetParametersResult()
                .withParameters(parameter)
                .withInvalidParameters(Collections.emptyList());
        
        ArgumentCaptor<GetParametersRequest> requestCaptor = ArgumentCaptor.forClass(GetParametersRequest.class);
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method fetchParametersMethod = SSMParameterLookUp.class.getDeclaredMethod("fetchParameters", String.class);
        fetchParametersMethod.setAccessible(true);
        
        // When
        fetchParametersMethod.invoke(null, "/test/decrypt/parameter");
        
        // Then
        verify(mockSsmClient).getParameters(requestCaptor.capture());
        GetParametersRequest capturedRequest = requestCaptor.getValue();
        assertNotNull(capturedRequest);
        assertTrue(capturedRequest.getWithDecryption());
        assertEquals("/test/decrypt/parameter", capturedRequest.getNames().get(0));
    }

    @Test
    @DisplayName("fetchParameters - with multiple invalid parameters - should include all in exception message")
    void fetchParameters_withMultipleInvalidParameters_shouldIncludeAllInExceptionMessage() throws Exception {
        // Given
        List<String> invalidParams = Arrays.asList("/invalid/param1", "/invalid/param2", "/invalid/param3");
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(invalidParams);
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method fetchParametersMethod = SSMParameterLookUp.class.getDeclaredMethod("fetchParameters", String.class);
        fetchParametersMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            fetchParametersMethod.invoke(null, "/invalid/param1")
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        String errorMessage = exception.getCause().getMessage();
        assertTrue(errorMessage.contains("Invalid parameters requested from AWS Parameter Store"));
        assertTrue(errorMessage.contains("/invalid/param1"));
        assertTrue(errorMessage.contains("/invalid/param2"));
        assertTrue(errorMessage.contains("/invalid/param3"));
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/edge/case/parameter")
    @DisplayName("lookup - stream findFirst with empty list - should throw RuntimeException")
    void lookup_streamFindFirstWithEmptyList_shouldThrowRuntimeException() throws Exception {
        // Given
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method lookupMethod = SSMParameterLookUp.class.getDeclaredMethod("lookup", String.class);
        lookupMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            lookupMethod.invoke(null, "/edge/case/parameter")
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        assertEquals("AWS Parameter Store didn't return any value", exception.getCause().getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/test/parameter/value")
    @DisplayName("getClientSecretFromSSM - verifies complete flow with decryption")
    void getClientSecretFromSSM_verifiesCompleteFlowWithDecryption() {
        // Given
        String expectedSecret = "complete-flow-secret";
        Parameter parameter = new Parameter()
                .withName("/test/parameter/value")
                .withValue(expectedSecret);
        
        GetParametersResult result = new GetParametersResult()
                .withParameters(parameter)
                .withInvalidParameters(Collections.emptyList());
        
        ArgumentCaptor<GetParametersRequest> requestCaptor = ArgumentCaptor.forClass(GetParametersRequest.class);
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        // When
        String actualSecret = SSMParameterLookUp.getClientSecretFromSSM();
        
        // Then
        verify(mockSsmClient).getParameters(requestCaptor.capture());
        GetParametersRequest capturedRequest = requestCaptor.getValue();
        assertNotNull(capturedRequest);
        assertTrue(capturedRequest.getWithDecryption());
        assertEquals(expectedSecret, actualSecret);
    }

    @Test
    @DisplayName("validateResult - with single invalid parameter - should throw RuntimeException with parameter name")
    void validateResult_withSingleInvalidParameter_shouldThrowRuntimeExceptionWithParameterName() throws Exception {
        // Given
        List<String> invalidParams = Collections.singletonList("/single/invalid/param");
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(invalidParams);
        
        Method validateResultMethod = SSMParameterLookUp.class.getDeclaredMethod("validateResult", GetParametersResult.class);
        validateResultMethod.setAccessible(true);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> 
            validateResultMethod.invoke(null, result)
        );
        
        assertNotNull(exception.getCause());
        assertEquals(RuntimeException.class, exception.getCause().getClass());
        String errorMessage = exception.getCause().getMessage();
        assertTrue(errorMessage.contains("Invalid parameters requested from AWS Parameter Store"));
        assertTrue(errorMessage.contains("/single/invalid/param"));
    }

    @Test
    @DisplayName("fetchParameters - with valid result and no invalid parameters - should return non-empty list")
    void fetchParameters_withValidResultAndNoInvalidParameters_shouldReturnNonEmptyList() throws Exception {
        // Given
        Parameter param1 = new Parameter().withName("/param1").withValue("value1");
        Parameter param2 = new Parameter().withName("/param2").withValue("value2");
        
        GetParametersResult result = new GetParametersResult()
                .withParameters(param1, param2)
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        Method fetchParametersMethod = SSMParameterLookUp.class.getDeclaredMethod("fetchParameters", String.class);
        fetchParametersMethod.setAccessible(true);
        
        // When
        @SuppressWarnings("unchecked")
        List<Parameter> parameters = (List<Parameter>) fetchParametersMethod.invoke(null, "/param1");
        
        // Then
        assertNotNull(parameters);
        assertEquals(2, parameters.size());
        assertEquals("value1", parameters.get(0).getValue());
        assertEquals("value2", parameters.get(1).getValue());
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "    ")
    @DisplayName("getClientSecretFromSSM - with whitespace environment variable - should call SSM and handle result")
    void getClientSecretFromSSM_withWhitespaceEnvironmentVariable_shouldCallSSMAndHandleResult() {
        // Given
        // AWS StringUtils.isNullOrEmpty treats whitespace as non-empty, so it will proceed to SSM call
        GetParametersResult result = new GetParametersResult()
                .withParameters(Collections.emptyList())
                .withInvalidParameters(Collections.emptyList());
        
        when(mockSsmClient.getParameters(any(GetParametersRequest.class))).thenReturn(result);
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            SSMParameterLookUp.getClientSecretFromSSM()
        );
        
        assertEquals("AWS Parameter Store didn't return any value", exception.getMessage());
    }

    @Test
    @DisplayName("constructor - should create instance successfully")
    void constructor_shouldCreateInstanceSuccessfully() {
        // When & Then - verifies that the class can be instantiated
        // This covers the implicit default constructor
        SSMParameterLookUp instance = new SSMParameterLookUp();
        
        assertNotNull(instance);
    }

    @Test
    @DisplayName("validateResult - with default GetParametersResult - should not throw")
    void validateResult_withDefaultGetParametersResult_shouldNotThrow() throws Exception {
        // Given - creating GetParametersResult without explicitly setting invalidParameters
        GetParametersResult result = new GetParametersResult()
                .withParameters(new Parameter().withName("test").withValue("value"));
        // Not explicitly setting invalidParameters - it may be null or empty by default
        
        Method validateResultMethod = SSMParameterLookUp.class.getDeclaredMethod("validateResult", GetParametersResult.class);
        validateResultMethod.setAccessible(true);
        
        // When & Then - should not throw
        validateResultMethod.invoke(null, result);
    }
}
