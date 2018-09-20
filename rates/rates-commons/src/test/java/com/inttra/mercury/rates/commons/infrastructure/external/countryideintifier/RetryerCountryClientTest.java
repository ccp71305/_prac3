package com.inttra.mercury.rates.commons.infrastructure.external.countryideintifier;

import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.external.country.Country;
import com.inttra.mercury.rates.commons.infrastructure.external.country.RetryerCountryClient;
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
public class RetryerCountryClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private CountryClient countryClient;

    private CountryClient retryerCountryClient;

    @Before
    public void setUp() {
        retryerCountryClient = new RetryerCountryClient(countryClient);
    }

    @Test
    public void shouldReturnValidCountryType() {
        // given
        final Country country = createCountry(1, "USA");
        given(countryClient.getByCountryId(any(Integer.class))).willReturn(Optional.of(country));

        // when
        final Optional<Country> countryOpt = retryerCountryClient.getByCountryId(1);

        // then
        Assertions.assertThat(countryOpt).isPresent().hasValue(country);
    }

    @Test
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(countryClient.getByCountryId(any(Integer.class))).willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerCountryClient.getByCountryId(1))
                .isInstanceOf(RuntimeException.class);
        verify(countryClient, times(3)).getByCountryId(any());
    }

    @Test
    public void shouldReturnEmptyCountry() {
        given(countryClient.getByCountryId(any(Integer.class))).willReturn(Optional.empty());

        // when
        final Optional<Country> countryOpt = countryClient.getByCountryId(1);

        // then
        Assertions.assertThat(countryOpt).isNotPresent();
    }

    private Country createCountry(int id, String countryName) {
        return Country.builder()
                .id(id)
                .standardName(countryName)
                .build();
    }
}