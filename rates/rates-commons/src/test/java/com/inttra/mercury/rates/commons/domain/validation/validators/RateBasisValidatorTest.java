package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.mercury.rates.commons.domain.validation.Result;
import lombok.SneakyThrows;
import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertTrue;

public class RateBasisValidatorTest {
    private static final String PER_CONTAINER = "PER_CONTAINER";
    private static final String PER_DOCUMENT = "PER_DOCUMENT";
    private static final String PER_TON = "PER_TON";
    private static final String PER_OCEAN_FREIGHT = "PER_OCEAN_FREIGHT";
    private static final String BAD_RATE_BASIS = "Bibbidi Bobbidi Boo";
    private static final String BLANK_RATE_BASIS = "";

    private RateBasisValidator validator;

    @Before
    @SneakyThrows
    public void setUp() {
        validator = new RateBasisValidator();
    }

    @Test
    public void shouldValidatePerContainer() {
        //given //when
        Result<Void> perContainerResult = validator.validate(PER_CONTAINER);
        //then
        assertTrue(perContainerResult.isSuccess());
    }

    @Test
    public void shouldValidatePerTon() {
        //given //when
        Result<Void> perTonResult = validator.validate(PER_TON);
        //then
        assertTrue(perTonResult.isSuccess());
    }

    @Test
    public void shouldValidatePerOceanFreight() {
        //given //when
        Result<Void> perOceanFreightResult = validator.validate(PER_OCEAN_FREIGHT);
        //then
        assertTrue(perOceanFreightResult.isSuccess());
    }

    @Test
    public void shouldValidateAllPerDocument() {
        //given //when
        Result<Void> perDocumentResult = validator.validate(PER_DOCUMENT);
        //then
        assertTrue(perDocumentResult.isSuccess());
    }

    @Test
    public void shouldFailNonExistantRateBasis() {
        //given //when
        Result<Void> badRateBasisResult = validator.validate(BAD_RATE_BASIS);
        //then
        assertTrue(badRateBasisResult.isFailure());
        assertThat(badRateBasisResult.getErrors()).containsExactly("Unsupported charge rate basis: Bibbidi Bobbidi Boo. Supported: " +
                "[PER_CONTAINER, PER_DOCUMENT, PER_TON, PER_OCEAN_FREIGHT]");
    }

    @Test
    public void shouldFailBlankRateBasis() {
        //given //when
        Result<Void> blankRateBasisResult = validator.validate(BLANK_RATE_BASIS);
        //then
        assertTrue(blankRateBasisResult.isFailure());
        assertThat(blankRateBasisResult.getErrors()).containsExactly("Charge rate basis cannot be blank.");
    }
}
