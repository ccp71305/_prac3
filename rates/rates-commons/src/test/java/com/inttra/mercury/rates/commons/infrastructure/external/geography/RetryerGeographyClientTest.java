package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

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

    private GeographyClient retryerGeographyClient;

    @Before
    public void setUp() {
        retryerGeographyClient = new RetryerGeographyClient(geographyClient);
    }

    @Test
    public void shouldReturnValidGeography() {
        // given
        final Geography geography = createGeography(1, "USNYC");
        given(geographyClient.getByUnlocCode(any(String.class))).willReturn(Optional.of(geography));

        // when
        final Optional<Geography> geographyOpt = retryerGeographyClient.getByUnlocCode("USNYC");

        // then
        Assertions.assertThat(geographyOpt).isPresent().hasValue(geography);
    }

    @Test
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(geographyClient.getByUnlocCode(any(String.class))).willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerGeographyClient.getByUnlocCode("USNYC"))
                .isInstanceOf(RuntimeException.class);
        verify(geographyClient, times(3)).getByUnlocCode(any());
    }

    @Test
    public void shouldReturnEmptyGeography() {
        given(geographyClient.getByUnlocCode(any(String.class))).willReturn(Optional.empty());

        // when
        final Optional<Geography> geographyOpt = geographyClient.getByUnlocCode("USNYC");

        // then
        Assertions.assertThat(geographyOpt).isNotPresent();
    }

    private Geography createGeography(int id, String unlocCode) {
        return Geography.builder()
                .locationId(id)
                .unLocode(unlocCode)
                .build();
    }
}