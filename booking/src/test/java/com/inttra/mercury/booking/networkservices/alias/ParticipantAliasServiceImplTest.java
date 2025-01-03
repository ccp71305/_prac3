package com.inttra.mercury.booking.networkservices.alias;

import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ParticipantAliasServiceImplTest {

    NetworkServiceClient client;
    ServiceDefinition serviceDefinition;
    ParticipantsAliasServiceImp aliasService;
    ParticipantsAliasServiceCacheImpl aliasServiceCache;
    ServiceCache<ParticipantAliasCacheKey, Alias> serviceCache;
    ServiceCache<ParticipantAliasCacheKey, List<Alias>> multipleServiceCache;

    @BeforeEach
    public void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("testUrl");
        aliasService = new ParticipantsAliasServiceImp(serviceDefinition,client);
        serviceCache = mock(ServiceCache.class);
        multipleServiceCache = mock(ServiceCache.class);
        aliasServiceCache = new ParticipantsAliasServiceCacheImpl(serviceCache,multipleServiceCache);

    }

    @Test
    public void testGetByAliasName() {
        List<Alias> aliasList = Collections.singletonList(Alias.builder().alias("test").refId(123).active(true).build());
        doReturn(Optional.ofNullable(aliasList)).when(client).get(any(),any(),any(GenericType.class));
        Optional<List<Alias>> result = aliasService.getByAliasName("test",100);
        Assertions.assertThat(result.isPresent()).isTrue();
        Assertions.assertThat(result.get()).isEqualTo(aliasList);

    }

    @Test
    public void testGetByParticipantId() {
        Alias alias = Alias.builder().alias("test").refId(123).active(true).build();
        doReturn(Optional.of(alias)).when(client).get(any(),any(),eq(Alias.class));
        Optional<Alias> result = aliasService.getByParticipantId(123,100);
        Assertions.assertThat(result.isPresent()).isTrue();
        Assertions.assertThat(result.get()).isEqualTo(alias);

    }

    @Test
    public void testGetByAliasName_cached() {
        List<Alias> aliasList = Collections.singletonList(Alias.builder().alias("test").refId(123).active(true).build());
        when(multipleServiceCache.getValue(any())).thenReturn(Optional.of(aliasList));
        Optional<List<Alias>> result = aliasServiceCache.getByAliasName("test",100);
        Assertions.assertThat(result.isPresent()).isTrue();
        Assertions.assertThat(result.get()).isEqualTo(aliasList);

    }

    @Test
    public void testGetByParticipantId_cached() {
        Alias alias = Alias.builder().alias("test").refId(123).active(true).build();
        when(serviceCache.getValue(any())).thenReturn(Optional.of(alias));
        Optional<Alias> result = aliasServiceCache.getByParticipantId(123,100);
        Assertions.assertThat(result.isPresent()).isTrue();
        Assertions.assertThat(result.get()).isEqualTo(alias);

    }

}
