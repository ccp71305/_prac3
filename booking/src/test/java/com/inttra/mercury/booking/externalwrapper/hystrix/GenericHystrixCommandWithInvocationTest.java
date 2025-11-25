package com.inttra.mercury.booking.externalwrapper.hystrix;

import org.aopalliance.intercept.MethodInvocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenericHystrixCommandWithInvocationTest {

    @Mock
    private MethodInvocation mockInvocation;

    @Test
    void constructor_shouldCreateCommand() {
        // Given
        String groupKey = "testGroup";
        String commandKey = "testCommand";

        // When
        GenericHystrixCommandWithInvocation<Object> command = 
                new GenericHystrixCommandWithInvocation<>(groupKey, commandKey, mockInvocation);

        // Then
        assertThat(command).isNotNull();
        assertThat(command.getInvocation()).isEqualTo(mockInvocation);
    }

    @Test
    void execute_shouldReturnInvocationResult() throws Throwable {
        // Given
        String expectedResult = "test result";
        when(mockInvocation.proceed()).thenReturn(expectedResult);
        GenericHystrixCommandWithInvocation<String> command = 
                new GenericHystrixCommandWithInvocation<>("group", "command", mockInvocation);

        // When
        String result = command.execute();

        // Then
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void execute_shouldWrapExceptionFromInvocation() throws Throwable {
        // Given
        RuntimeException expectedException = new RuntimeException("Test error");
        when(mockInvocation.proceed()).thenThrow(expectedException);
        GenericHystrixCommandWithInvocation<Object> command = 
                new GenericHystrixCommandWithInvocation<>("group", "command", mockInvocation);

        // When & Then
        assertThatThrownBy(() -> command.execute())
                .hasRootCause(expectedException);
    }

    @Test
    void execute_shouldHandleNullResult() throws Throwable {
        // Given
        when(mockInvocation.proceed()).thenReturn(null);
        GenericHystrixCommandWithInvocation<Object> command = 
                new GenericHystrixCommandWithInvocation<>("group", "command", mockInvocation);

        // When
        Object result = command.execute();

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getInvocation_shouldReturnInvocation() {
        // Given
        GenericHystrixCommandWithInvocation<Object> command = 
                new GenericHystrixCommandWithInvocation<>("group", "command", mockInvocation);

        // When
        MethodInvocation invocation = command.getInvocation();

        // Then
        assertThat(invocation).isEqualTo(mockInvocation);
    }

    @Test
    void execute_shouldHandleCheckedExceptions() throws Throwable {
        // Given
        when(mockInvocation.proceed()).thenThrow(new Exception("Checked exception"));
        GenericHystrixCommandWithInvocation<Object> command = 
                new GenericHystrixCommandWithInvocation<>("group", "command", mockInvocation);

        // When & Then
        assertThatThrownBy(() -> command.execute())
                .isInstanceOf(Exception.class); // Hystrix wraps exceptions
    }
}
