package com.inttra.mercury.booking.externalwrapper.guice;

import com.google.inject.TypeLiteral;
import com.google.inject.spi.TypeEncounter;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotAuthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalCallAnnotationListenerTest {

    @Mock
    private TypeEncounter<TestClass> mockEncounter;

    private ExternalCallAnnotationListener listener;

    @BeforeEach
    void setUp() {
        listener = new ExternalCallAnnotationListener();
    }

    @Test
    void hear_shouldBindInterceptorForAnnotatedMethod() {
        // Given
        TypeLiteral<TestClass> typeLiteral = TypeLiteral.get(TestClass.class);

        // When
        listener.hear(typeLiteral, mockEncounter);

        // Then
        verify(mockEncounter, atLeastOnce()).bindInterceptor(any(), any());
    }

    @Test
    void hear_shouldNotBindInterceptorForNonAnnotatedMethod() {
        // Given
        TypeLiteral<TestClassWithoutAnnotation> typeLiteral = TypeLiteral.get(TestClassWithoutAnnotation.class);
        TypeEncounter<TestClassWithoutAnnotation> mockEncounter2 = mock(TypeEncounter.class);

        // When
        listener.hear(typeLiteral, mockEncounter2);

        // Then
        verify(mockEncounter2, never()).bindInterceptor(any(), any());
    }

    @Test
    void hear_shouldProcessMethodsInClassHierarchy() {
        // Given
        TypeLiteral<TestSubClass> typeLiteral = TypeLiteral.get(TestSubClass.class);
        TypeEncounter<TestSubClass> mockEncounter3 = mock(TypeEncounter.class);

        // When
        listener.hear(typeLiteral, mockEncounter3);

        // Then
        verify(mockEncounter3, atLeastOnce()).bindInterceptor(any(), any());
    }

    @Test
    void constructor_shouldCreateInstance() {
        // When
        ExternalCallAnnotationListener newListener = new ExternalCallAnnotationListener();

        // Then
        assertThat(newListener).isNotNull();
    }

    // Test classes
    static class TestClass {
        @ExternalCall
        public void annotatedMethod() {
        }
    }

    static class TestClassWithoutAnnotation {
        public void nonAnnotatedMethod() {
        }
    }

    static class TestSubClass extends TestClass {
        @ExternalCall(maxAttempts = 5)
        public void subClassAnnotatedMethod() {
        }
    }
}
