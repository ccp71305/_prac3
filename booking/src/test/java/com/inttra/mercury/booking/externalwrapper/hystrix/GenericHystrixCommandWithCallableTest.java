package com.inttra.mercury.booking.externalwrapper.hystrix;

import org.junit.jupiter.api.Test;

import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GenericHystrixCommandWithCallableTest {

    @Test
    void constructor_shouldCreateCommand() {
        // Given
        String groupKey = "testGroup";
        String commandKey = "testCommand";
        Callable<String> callable = () -> "test result";

        // When
        GenericHystrixCommandWithCallable<String> command = 
                new GenericHystrixCommandWithCallable<>(groupKey, commandKey, callable);

        // Then
        assertThat(command).isNotNull();
    }

    @Test
    void execute_shouldReturnCallableResult() {
        // Given
        String expectedResult = "test result";
        Callable<String> callable = () -> expectedResult;
        GenericHystrixCommandWithCallable<String> command = 
                new GenericHystrixCommandWithCallable<>("group", "command", callable);

        // When
        String result = command.execute();

        // Then
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void execute_shouldWrapExceptionFromCallable() {
        // Given
        RuntimeException expectedException = new RuntimeException("Test error");
        Callable<String> callable = () -> {
            throw expectedException;
        };
        GenericHystrixCommandWithCallable<String> command = 
                new GenericHystrixCommandWithCallable<>("group", "command", callable);

        // When & Then
        assertThatThrownBy(() -> command.execute())
                .hasRootCause(expectedException);
    }

    @Test
    void execute_shouldHandleNullResult() {
        // Given
        Callable<String> callable = () -> null;
        GenericHystrixCommandWithCallable<String> command = 
                new GenericHystrixCommandWithCallable<>("group", "command", callable);

        // When
        String result = command.execute();

        // Then
        assertThat(result).isNull();
    }

    @Test
    void execute_shouldHandleCheckedExceptions() {
        // Given
        Callable<String> callable = () -> {
            throw new Exception("Checked exception");
        };
        GenericHystrixCommandWithCallable<String> command = 
                new GenericHystrixCommandWithCallable<>("group", "command", callable);

        // When & Then
        assertThatThrownBy(() -> command.execute())
                .isInstanceOf(Exception.class); // Hystrix wraps exceptions
    }

    @Test
    void execute_shouldExecuteCallableOnce() {
        // Given
        final int[] callCount = {0};
        Callable<Integer> callable = () -> ++callCount[0];
        GenericHystrixCommandWithCallable<Integer> command = 
                new GenericHystrixCommandWithCallable<>("group", "command", callable);

        // When
        Integer result = command.execute();

        // Then
        assertThat(result).isEqualTo(1);
        assertThat(callCount[0]).isEqualTo(1);
    }
}
