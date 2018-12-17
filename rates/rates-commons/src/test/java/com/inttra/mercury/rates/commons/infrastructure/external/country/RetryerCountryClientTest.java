package com.inttra.mercury.rates.commons.infrastructure.external.country;

import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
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
public class RetryerCountryClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private CountryClient countryClient;

    @Mock
    private TokenInvalidatingRetryListener tokenInvalidaingListener;

    private RetryerFactory retryerFactory;

    private CountryClient retryerCountryClient;

    @Before
    public void setUp() {
        retryerFactory = new RetryerFactory(tokenInvalidaingListener);
        retryerCountryClient = new RetryerCountryClient(countryClient, retryerFactory);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidCountryType() {
        // given
        final Country country = createCountry(1, "USA");
        given(countryClient.getByCountryId(any(Integer.class))).willReturn(country);

        // when
        final Country countryOpt = retryerCountryClient.getByCountryId(1);

        // then
        Assertions.assertThat(countryOpt).isEqualTo(country);
    }

    @Test
    @SneakyThrows
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(countryClient.getByCountryId(any(Integer.class)))
                .willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerCountryClient.getByCountryId(1))
                .isInstanceOf(CountryNotFoundException.class);
        verify(countryClient, times(3)).getByCountryId(any());
    }

    @Test
    @SneakyThrows
    public void shouldThrowOnEmptyCountry() {
        given(countryClient.getByCountryId(any(Integer.class)))
                .willThrow(CountryNotFoundException.class);

        // when
        assertThatThrownBy(() -> countryClient.getByCountryId(1))
                .isInstanceOf(CountryNotFoundException.class);
    }

    private Country createCountry(int id, String countryName) {
        return Country.builder()
                .id(id)
                .standardName(countryName)
                .build();
    }
}