package com.inttra.mercury;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("NetworkServices - Unit Tests")
class NetworkServicesUnitTest {

    @Test
    @DisplayName("class - should be instantiable")
    void class_shouldBeInstantiable() {
        NetworkServices networkServices = new NetworkServices();
        assertNotNull(networkServices);
    }

    @Test
    @DisplayName("class - should have main method")
    void class_shouldHaveMainMethod() throws NoSuchMethodException {
        // Verify that the main method exists with correct signature
        var mainMethod = NetworkServices.class.getDeclaredMethod("main", String[].class);
        assertNotNull(mainMethod);
    }

    @Test
    @DisplayName("class - main method should be public static")
    void class_mainMethodShouldBePublicStatic() throws NoSuchMethodException {
        var mainMethod = NetworkServices.class.getDeclaredMethod("main", String[].class);
        assertNotNull(mainMethod);
        
        int modifiers = mainMethod.getModifiers();
        assert java.lang.reflect.Modifier.isPublic(modifiers);
        assert java.lang.reflect.Modifier.isStatic(modifiers);
    }
}
