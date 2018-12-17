package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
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
public class RetryerContainerTypeClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private ContainerTypeClient containerClient;

    private ContainerTypeClient retryerContainerClient;

    @Mock
    private TokenInvalidatingRetryListener tokenInvalidaingListener;

    private RetryerFactory retryerFactory;

    @Before
    public void setUp() {
        retryerFactory = new RetryerFactory(tokenInvalidaingListener);
        retryerContainerClient = new RetryerContainerTypeClient(containerClient, retryerFactory);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidContainerType() {
        // given
        final ContainerType ct1 = createContainerType(1, "20G1");
        given(containerClient.getContainerType(any(String.class))).willReturn(ct1);

        // when
        final ContainerType containerType = retryerContainerClient.getContainerType("20G1");

        // then
        Assertions.assertThat(containerType).isEqualTo(ct1);
    }

    @Test
    @SneakyThrows
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(containerClient.getContainerType(any(String.class)))
                .willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerContainerClient.getContainerType("20G1"))
                .isInstanceOf(ContainerTypeNotFoundException.class);
        verify(containerClient, times(3)).getContainerType(any());
    }

    @Test
    @SneakyThrows
    public void shouldThrowOnEmptyContainerType() {
        given(containerClient.getContainerType(any(String.class)))
                .willThrow(ContainerTypeNotFoundException.class);

        // when/then
        assertThatThrownBy(() -> retryerContainerClient.getContainerType("20G1"))
                .isInstanceOf(ContainerTypeNotFoundException.class);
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