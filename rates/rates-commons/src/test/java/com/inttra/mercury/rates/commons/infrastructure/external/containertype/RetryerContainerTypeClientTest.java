package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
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
public class RetryerContainerTypeClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private ContainerTypeClient containerClient;

    private ContainerTypeClient retryerContainerClient;

    @Before
    public void setUp() {
        retryerContainerClient = new RetryerContainerTypeClient(containerClient);
    }

    @Test
    public void shouldReturnValidContainerType() {
        // given
        final ContainerType ct1 = createContainerType(1, "20G1");
        given(containerClient.getContainerType(any(String.class))).willReturn(Optional.of(ct1));

        // when
        final Optional<ContainerType> ctOpt = retryerContainerClient.getContainerType("20G1");

        // then
        Assertions.assertThat(ctOpt).isPresent().hasValue(ct1);
    }

    @Test
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(containerClient.getContainerType(any(String.class))).willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerContainerClient.getContainerType("20G1"))
                .isInstanceOf(RuntimeException.class);
        verify(containerClient, times(3)).getContainerType(any());
    }

    @Test
    public void shouldReturnEmptyContainerType() {
        given(containerClient.getContainerType(any(String.class))).willReturn(Optional.empty());

        // when
        final Optional<ContainerType> ctOpt = containerClient.getContainerType("20G1");

        // then
        Assertions.assertThat(ctOpt).isNotPresent();
    }

    private ContainerType createContainerType(int id, String typeCode) {
        return ContainerType.builder()
                .id(id)
                .typeCode(typeCode)
                .groupCode(typeCode)
                .shortDescription("Description: " + typeCode)
                .build();
    }
}