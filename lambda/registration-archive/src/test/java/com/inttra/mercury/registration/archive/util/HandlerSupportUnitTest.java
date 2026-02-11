package com.inttra.mercury.registration.archive.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.lang.reflect.Constructor;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HandlerSupport - Comprehensive Unit Tests")
class HandlerSupportUnitTest {

    @Test
    @DisplayName("constructor - should be instantiable via reflection")
    void constructor_shouldBeInstantiableViaReflection() throws Exception {
        Constructor<HandlerSupport> constructor = HandlerSupport.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        HandlerSupport instance = assertDoesNotThrow(() -> constructor.newInstance());
        assertNotNull(instance);
    }

    @Test
    @DisplayName("getenv - with valid environment variable and identity function - should return value")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withValidEnvVarAndIdentityFunction_shouldReturnValue() {
        String result = assertDoesNotThrow(() -> 
            HandlerSupport.getenv("PATH", Function.identity())
        );
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("getenv - with valid environment variable and conversion function - should return converted value")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withValidEnvVarAndConversionFunction_shouldReturnConvertedValue() {
        String result = assertDoesNotThrow(() -> 
            HandlerSupport.getenv("PATH", String::toUpperCase)
        );
        
        assertNotNull(result);
        assertEquals(System.getenv("PATH").toUpperCase(), result);
    }

    @Test
    @DisplayName("getenv - with valid environment variable and integer conversion - should return integer")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withValidEnvVarAndIntegerConversion_shouldReturnInteger() {
        Integer result = assertDoesNotThrow(() -> 
            HandlerSupport.getenv("PATH", value -> value.length())
        );
        
        assertNotNull(result);
        assertTrue(result > 0);
    }

    @Test
    @DisplayName("getenv - with valid environment variable and boolean conversion - should return boolean")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withValidEnvVarAndBooleanConversion_shouldReturnBoolean() {
        Boolean result = assertDoesNotThrow(() -> 
            HandlerSupport.getenv("PATH", value -> !value.isEmpty())
        );
        
        assertNotNull(result);
        assertTrue(result);
    }

    @Test
    @DisplayName("getenv - with missing environment variable - should throw IllegalArgumentException")
    void getenv_withMissingEnvVar_shouldThrowIllegalArgumentException() {
        String nonExistentKey = "THIS_ENV_VAR_DOES_NOT_EXIST_XYZ_12345";
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv(nonExistentKey, Function.identity())
        );
        
        assertTrue(exception.getMessage().contains(nonExistentKey));
        assertTrue(exception.getMessage().contains("is missing"));
    }

    @Test
    @DisplayName("getenv - with conversion function that throws exception - should propagate exception")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withConversionFunctionThatThrows_shouldPropagateException() {
        Function<String, Integer> failingConversion = value -> {
            throw new NumberFormatException("Intentional failure");
        };
        
        assertThrows(NumberFormatException.class, () ->
            HandlerSupport.getenv("PATH", failingConversion)
        );
    }

    @Test
    @DisplayName("getenv - with conversion function returning null - should return null")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withConversionFunctionReturningNull_shouldReturnNull() {
        String result = HandlerSupport.getenv("PATH", value -> null);
        
        assertNull(result);
    }

    @Test
    @DisplayName("getenv - with conversion to custom object - should return custom object")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withConversionToCustomObject_shouldReturnCustomObject() {
        CustomWrapper result = assertDoesNotThrow(() -> 
            HandlerSupport.getenv("PATH", CustomWrapper::new)
        );
        
        assertNotNull(result);
        assertNotNull(result.getValue());
    }

    @Test
    @DisplayName("getenv - with complex conversion - should execute all operations")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withComplexConversion_shouldExecuteAllOperations() {
        String result = assertDoesNotThrow(() -> 
            HandlerSupport.getenv("PATH", value -> value.trim().substring(0, Math.min(5, value.length())))
        );
        
        assertNotNull(result);
        assertTrue(result.length() <= 5);
    }

    @Test
    @DisplayName("getenv - with runtime exception in conversion - should propagate exception")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withRuntimeExceptionInConversion_shouldPropagateException() {
        Function<String, String> failingConversion = value -> {
            throw new RuntimeException("Test runtime exception");
        };
        
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            HandlerSupport.getenv("PATH", failingConversion)
        );
        
        assertEquals("Test runtime exception", exception.getMessage());
    }

    @Test
    @DisplayName("getenv - with arithmetic exception in conversion - should propagate exception")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withArithmeticExceptionInConversion_shouldPropagateException() {
        Function<String, Integer> failingConversion = value -> 1 / 0;
        
        assertThrows(ArithmeticException.class, () ->
            HandlerSupport.getenv("PATH", failingConversion)
        );
    }


    @Test
    @DisplayName("getTableName - attempts to get table name from environment")
    void getTableName_attemptsToGetFromEnvironment() {
        // Always execute this test - handles both success and exception cases
        assertDoesNotThrow(() -> {
            try {
                String result = HandlerSupport.getTableName();
                // If we get here, env var was set
                assertNotNull(result);
                assertFalse(result.isEmpty());
            } catch (IllegalArgumentException e) {
                // If we get here, env var was not set
                assertTrue(e.getMessage().contains("tableName"));
                assertTrue(e.getMessage().contains("is missing"));
            }
        });
    }


    @Test
    @DisplayName("getAWSRegion - attempts to get region from environment")
    void getAWSRegion_attemptsToGetFromEnvironment() {
        // Always execute this test - handles both success and exception cases
        assertDoesNotThrow(() -> {
            try {
                String result = HandlerSupport.getAWSRegion();
                // If we get here, env var was set
                assertNotNull(result);
                assertFalse(result.isEmpty());
            } catch (IllegalArgumentException e) {
                // If we get here, env var was not set
                assertTrue(e.getMessage().contains("region"));
                assertTrue(e.getMessage().contains("is missing"));
            }
        });
    }



    @Test
    @DisplayName("getS3BucketName - attempts to get bucket name from environment")
    void getS3BucketName_attemptsToGetFromEnvironment() {
        // Always execute this test - handles both success and exception cases
        assertDoesNotThrow(() -> {
            try {
                String result = HandlerSupport.getS3BucketName();
                // If we get here, env var was set
                assertNotNull(result);
                assertFalse(result.isEmpty());
            } catch (IllegalArgumentException e) {
                // If we get here, env var was not set
                assertTrue(e.getMessage().contains("s3BucketName"));
                assertTrue(e.getMessage().contains("is missing"));
            }
        });
    }

    @Test
    @DisplayName("getenv - with multiple valid environment variables - should return all values")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withMultipleValidEnvVars_shouldReturnAllValues() {
        String path = assertDoesNotThrow(() -> HandlerSupport.getenv("PATH", Function.identity()));
        String pathUpper = assertDoesNotThrow(() -> HandlerSupport.getenv("PATH", String::toUpperCase));
        Integer pathLength = assertDoesNotThrow(() -> HandlerSupport.getenv("PATH", String::length));
        
        assertNotNull(path);
        assertNotNull(pathUpper);
        assertNotNull(pathLength);
        assertEquals(path.toUpperCase(), pathUpper);
        assertEquals(path.length(), pathLength);
    }

    @Test
    @DisplayName("getenv - with different missing environment variables - should throw for each")
    void getenv_withDifferentMissingEnvVars_shouldThrowForEach() {
        assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv("MISSING_VAR_1", Function.identity())
        );
        assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv("MISSING_VAR_2", Function.identity())
        );
        assertThrows(IllegalArgumentException.class, () ->
            HandlerSupport.getenv("MISSING_VAR_3", Function.identity())
        );
    }

    @Test
    @DisplayName("getenv - with conversion to different types - should handle all types")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withConversionToDifferentTypes_shouldHandleAllTypes() {
        String stringResult = HandlerSupport.getenv("PATH", Function.identity());
        Integer intResult = HandlerSupport.getenv("PATH", String::length);
        Boolean boolResult = HandlerSupport.getenv("PATH", val -> val.length() > 0);
        Long longResult = HandlerSupport.getenv("PATH", val -> (long) val.length());
        
        assertNotNull(stringResult);
        assertNotNull(intResult);
        assertNotNull(boolResult);
        assertNotNull(longResult);
        assertTrue(boolResult);
    }

    @Test
    @DisplayName("getenv - with chained conversions - should execute in order")
    @EnabledIfEnvironmentVariable(named = "PATH", matches = ".*")
    void getenv_withChainedConversions_shouldExecuteInOrder() {
        String result = HandlerSupport.getenv("PATH", value -> 
            value.trim().toUpperCase().substring(0, Math.min(3, value.length()))
        );
        
        assertNotNull(result);
        assertTrue(result.length() <= 3);
        assertEquals(result, result.toUpperCase());
    }

    // Helper class for custom object conversion test
    private static class CustomWrapper {
        private final String value;
        
        public CustomWrapper(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
    }
}
