package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Customer;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import lombok.SneakyThrows;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class CommodityCategoryValidatorTest {
    private static final String NAC = "NAC";
    private static final String FAK = "FAK";

    private CommodityCategoryValidator validator;

    @Before
    @SneakyThrows
    public void setUp() {
        validator = new CommodityCategoryValidator();
    }

    @Test
    public void shouldValidateFAK() {
        //given
        CanonicalRate rate = createRate(FAK);

        //when
        Result<Void> result = validator.validate(rate);

        //then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldValidateNAC() {
        //given
        CanonicalRate rate = createRate(NAC);
        Customer customer = Customer.builder()
                .name("name")
                .build();
        rate.setNacCustomer(customer);

        //when
        Result<Void> result = validator.validate(rate);

        //then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldFailOnNacAndEmptyCustomer() {
        //given
        CanonicalRate rate = createRate(NAC);

        //when
        Result<Void> result = validator.validate(rate);

        //then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).contains("NAC customer is missing.");
    }

    @Test
    public void shouldFailOnEmptyCommodity() {
        //given
        CanonicalRate rate = createRate("");

        //when
        Result<Void> result = validator.validate(rate);

        //then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).contains("Commodity category cannot be blank");
    }

    @Test
    public void shouldFailOnNullRate() {
        //given
        //when
        Result<Void> result = validator.validate(null);

        //then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).contains("Rate cannot be null");
    }

    @Test
    public void shouldFailOnEmptyName() {
        //given
        CanonicalRate rate = createRate(NAC);
        Customer customer = Customer.builder().build();
        rate.setNacCustomer(customer);

        //when
        Result<Void> result = validator.validate(rate);

        //then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).contains("NAC customer is missing.");
    }

    private CanonicalRate createRate(String commodityCategory) {
        return CanonicalRate.builder()
                .commodityCategory(commodityCategory)
                .build();
    }
}
