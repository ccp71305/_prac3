package com.inttra.mercury.rates.api.application.validation.validators;

import com.inttra.mercury.rates.api.application.validation.Result;
import com.inttra.mercury.rates.api.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.api.infrastructure.external.ContainerType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ContainerTypeValidatorTest {
    private static final String TYPE_CODE = "20G2";
    private static final String DESCRIPTION = "Description: 20G2";

    @Mock
    private ContainerTypeClient containerTypeClient;

    private ContainerTypeValidator validator;
    private ContainerType containerType;

    @Before
    public void setUp() {
        containerType = ContainerType.builder()
                .id(123)
                .typeCode(TYPE_CODE)
                .groupCode(TYPE_CODE)
                .shortDescription(DESCRIPTION)
                .build();
        validator = new ContainerTypeValidator(containerTypeClient);
        given(containerTypeClient.getContainerType(anyString())).willReturn(Optional.of(containerType));
    }

    @Test
    public void shouldValidateContainerType() {
        Result<ContainerType> geographyResult = validator.validate(TYPE_CODE);

        assertThat(geographyResult.isSuccess()).isTrue();
        assertThat(geographyResult.get()).isEqualTo(containerType);
    }
}
