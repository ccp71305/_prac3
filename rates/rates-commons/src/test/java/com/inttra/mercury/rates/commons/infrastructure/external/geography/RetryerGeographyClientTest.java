package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import com.inttra.mercury.rates.commons.infrastructure.retryer.TokenInvalidatingRetryListener;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class RetryerGeographyClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private GeographyClient geographyClient;

    @Mock
    private TokenInvalidatingRetryListener tokenInvalidaingListener;

    private RetryerFactory retryerFactory;

    private GeographyClient retryerGeographyClient;

    @Before
    public void setUp() {
        retryerFactory = new RetryerFactory(tokenInvalidaingListener);
        retryerGeographyClient = new RetryerGeographyClient(geographyClient, retryerFactory);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidGeography() {
        // given
        final Geography geography = createGeography(1, "USNYC");
        given(geographyClient.getByUnlocCode(any(String.class))).willReturn(geography);

        // when
        final Geography geographyOpt = retryerGeographyClient.getByUnlocCode("USNYC");

        // then
        Assertions.assertThat(geographyOpt).isEqualTo(geography);
    }

    @Test
    @SneakyThrows
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(geographyClient.getByUnlocCode(any(String.class))).willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerGeographyClient.getByUnlocCode("USNYC"))
                .isInstanceOf(GeographyNotFoundException.class);
        verify(geographyClient, times(3)).getByUnlocCode(any());
    }

    @Test
    @SneakyThrows
    public void shouldThrowOnEmptyGeography() {
        given(geographyClient.getByUnlocCode(any(String.class)))
                .willThrow(GeographyNotFoundException.class);

        // when
        assertThatThrownBy(() -> retryerGeographyClient.getByUnlocCode("USNYC"))
                .isInstanceOf(GeographyNotFoundException.class);
    }

    private Geography createGeography(int id, String unlocCode) {
        return Geography.builder()
                .locationId(id)
                .unLocode(unlocCode)
                .build();
    }
}