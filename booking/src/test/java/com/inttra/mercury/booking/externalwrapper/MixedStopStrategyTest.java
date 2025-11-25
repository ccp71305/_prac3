package com.inttra.mercury.booking.externalwrapper;

import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.StopStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MixedStopStrategyTest {

    @Mock
    private StopStrategy mockStopStrategy1;

    @Mock
    private StopStrategy mockStopStrategy2;

    @Mock
    private StopStrategy mockStopStrategy3;

    @Mock
    private Attempt mockAttempt;

    @Test
    void of_shouldCreateInstanceWithStrategies() {
        // Given
        List<StopStrategy> strategies = Arrays.asList(mockStopStrategy1, mockStopStrategy2);

        // When
        MixedStopStrategy mixedStrategy = MixedStopStrategy.of(strategies);

        // Then
        assertThat(mixedStrategy).isNotNull();
    }

    @Test
    void shouldStop_shouldReturnTrueWhenAnyStrategyReturnsTrue() {
        // Given
        List<StopStrategy> strategies = Arrays.asList(mockStopStrategy1, mockStopStrategy2, mockStopStrategy3);
        MixedStopStrategy mixedStrategy = MixedStopStrategy.of(strategies);

        when(mockStopStrategy1.shouldStop(mockAttempt)).thenReturn(false);
        when(mockStopStrategy2.shouldStop(mockAttempt)).thenReturn(true);

        // When
        boolean result = mixedStrategy.shouldStop(mockAttempt);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void shouldStop_shouldReturnFalseWhenAllStrategiesReturnFalse() {
        // Given
        List<StopStrategy> strategies = Arrays.asList(mockStopStrategy1, mockStopStrategy2, mockStopStrategy3);
        MixedStopStrategy mixedStrategy = MixedStopStrategy.of(strategies);

        when(mockStopStrategy1.shouldStop(mockAttempt)).thenReturn(false);
        when(mockStopStrategy2.shouldStop(mockAttempt)).thenReturn(false);
        when(mockStopStrategy3.shouldStop(mockAttempt)).thenReturn(false);

        // When
        boolean result = mixedStrategy.shouldStop(mockAttempt);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void shouldStop_shouldReturnTrueWhenFirstStrategyReturnsTrue() {
        // Given
        List<StopStrategy> strategies = Arrays.asList(mockStopStrategy1, mockStopStrategy2);
        MixedStopStrategy mixedStrategy = MixedStopStrategy.of(strategies);

        when(mockStopStrategy1.shouldStop(mockAttempt)).thenReturn(true);

        // When
        boolean result = mixedStrategy.shouldStop(mockAttempt);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void shouldStop_shouldReturnFalseWhenNoStrategies() {
        // Given
        List<StopStrategy> strategies = Collections.emptyList();
        MixedStopStrategy mixedStrategy = MixedStopStrategy.of(strategies);

        // When
        boolean result = mixedStrategy.shouldStop(mockAttempt);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void shouldStop_shouldCheckAllStrategiesUntilTrueFound() {
        // Given
        List<StopStrategy> strategies = Arrays.asList(mockStopStrategy1, mockStopStrategy2, mockStopStrategy3);
        MixedStopStrategy mixedStrategy = MixedStopStrategy.of(strategies);

        when(mockStopStrategy1.shouldStop(mockAttempt)).thenReturn(false);
        when(mockStopStrategy2.shouldStop(mockAttempt)).thenReturn(false);
        when(mockStopStrategy3.shouldStop(mockAttempt)).thenReturn(true);

        // When
        boolean result = mixedStrategy.shouldStop(mockAttempt);

        // Then
        assertThat(result).isTrue();
    }
}
