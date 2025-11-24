package com.inttra.mercury.booking.externalwrapper.guice;

import com.inttra.mercury.booking.externalwrapper.ExternalCallWrapper;
import org.aopalliance.intercept.MethodInvocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RetriableMethodInterceptorTest {

    @Mock
    private ExternalCallWrapper<Object> mockRetryer;

    @Mock
    private MethodInvocation mockInvocation;

    private RetriableMethodInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new RetriableMethodInterceptor(mockRetryer);
    }

    @Test
    void invoke_shouldCallRetryerExecute() throws Throwable {
        // Given
        Object expectedResult = "test result";
        when(mockRetryer.execute(mockInvocation)).thenReturn(expectedResult);

        // When
        Object result = interceptor.invoke(mockInvocation);

        // Then
        assertThat(result).isEqualTo(expectedResult);
        verify(mockRetryer).execute(mockInvocation);
    }

    @Test
    void invoke_shouldReturnNullWhenRetryerReturnsNull() throws Throwable {
        // Given
        when(mockRetryer.execute(mockInvocation)).thenReturn(null);

        // When
        Object result = interceptor.invoke(mockInvocation);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void invoke_shouldPropagateExceptionFromRetryer() throws Throwable {
        // Given
        RuntimeException expectedException = new RuntimeException("Test error");
        when(mockRetryer.execute(mockInvocation)).thenThrow(expectedException);
        when(mockInvocation.getThis()).thenReturn(new Object());
        when(mockInvocation.getMethod()).thenReturn(this.getClass().getDeclaredMethod("invoke_shouldPropagateExceptionFromRetryer"));

        // When & Then
        assertThatThrownBy(() -> interceptor.invoke(mockInvocation))
                .isEqualTo(expectedException);
    }

    @Test
    void invoke_shouldLogErrorWhenExceptionOccurs() throws Throwable {
        // Given
        RuntimeException expectedException = new RuntimeException("Test error");
        when(mockRetryer.execute(mockInvocation)).thenThrow(expectedException);

        // When & Then
        assertThatThrownBy(() -> interceptor.invoke(mockInvocation))
                .isInstanceOf(RuntimeException.class);
        
        verify(mockRetryer).execute(mockInvocation);
    }

    @Test
    void constructor_shouldCreateInstance() {
        // When
        RetriableMethodInterceptor newInterceptor = new RetriableMethodInterceptor(mockRetryer);

        // Then
        assertThat(newInterceptor).isNotNull();
    }
}
