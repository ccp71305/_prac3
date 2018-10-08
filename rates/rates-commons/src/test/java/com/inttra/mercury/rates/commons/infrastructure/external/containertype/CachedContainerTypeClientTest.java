package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CachedContainerTypeClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private ContainerTypeClient containerClient;

    private ContainerTypeClient cachedContainerClient;

    @Before
    public void setUp() {
        CachingConfig config = new CachingConfig("CachingConfig", 5, 60);
        CacheMetrics metrics = new CacheMetrics(() -> Collections.singletonList(config), new MetricRegistry());
        cachedContainerClient = new CachedContainerTypeClient(metrics, containerClient, config);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidContainerType() {
        // given
        final ContainerType containerType = createContainerType(1, "20G1");
        given(containerClient.getContainerType(any(String.class))).willReturn(containerType);

        // when
        final ContainerType result = cachedContainerClient.getContainerType("20G1");

        // then
        Assertions.assertThat(result).isEqualTo(containerType);
    }

    @Test
    @SneakyThrows
    public void shouldUseCachedValuesForNextCalls() {
        // given
        final ContainerType ct1 = createContainerType(1, "20G1");
        given(containerClient.getContainerType(any(String.class))).willReturn(ct1);

        //when//then
        cachedContainerClient.getContainerType("20G1");
        cachedContainerClient.getContainerType("20G1");
        cachedContainerClient.getContainerType("20G1");
        verify(containerClient, times(1)).getContainerType(any());
    }

    @Test
    @SneakyThrows
    public void shouldThrowOnEmptyContainerType() {
        given(containerClient.getContainerType(any(String.class)))
                .willThrow(ContainerTypeNotFoundException.class);

        // when/them
        assertThatThrownBy(() -> cachedContainerClient.getContainerType("20G1"))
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