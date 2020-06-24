package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.LocationAliasRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class LocationAliasServiceTest {
    @Mock
    private LocationAliasRepository aliasRepositoryMock;
    @Captor
    private ArgumentCaptor<Alias> aliasArgumentCaptor;
    @InjectMocks
    private LocationAliasService aliasesService;

    @Test
    public void shouldGuaranteeSinglePrimeAlias() {
        // given
        Alias primeAlias1 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true,false,null);
        primeAlias1.setId(100);
        given(aliasRepositoryMock.find(OwnerEntityType.PARTICIPANT, 1, 2))
                .willReturn(Optional.of(primeAlias1));

        // when
        Alias primeAlias2 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias B", true, true,false,null);
        aliasesService.create(primeAlias2);

        verify(aliasRepositoryMock).find(OwnerEntityType.PARTICIPANT, 1, 2);
        verify(aliasRepositoryMock).update(aliasArgumentCaptor.capture());
        verify(aliasRepositoryMock).create(aliasArgumentCaptor.capture());

        List<Alias> allValues = aliasArgumentCaptor.getAllValues();
        assertThat(allValues).hasSize(2);
        assertThat(allValues.get(0).isPrime()).isFalse();
        assertThat(allValues.get(1).isPrime()).isTrue();
    }

    @Test
    public void shouldGuaranteeSingleDefaultAliasCreate() {
        // given
        Alias defaultAlias1 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true,true,"Location 1");
        defaultAlias1.setId(100);
        given(aliasRepositoryMock.find(OwnerEntityType.PARTICIPANT, 1, "Alias A"))
                .willReturn(Optional.of(defaultAlias1));

        // when
        Alias defaultAlias2 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true,true,"Location 1");
        aliasesService.create(defaultAlias2);

        verify(aliasRepositoryMock).find(OwnerEntityType.PARTICIPANT, 1, "Alias A");
        verify(aliasRepositoryMock).update(aliasArgumentCaptor.capture());
        verify(aliasRepositoryMock).create(aliasArgumentCaptor.capture());

        List<Alias> allValues = aliasArgumentCaptor.getAllValues();
        assertThat(allValues).hasSize(2);
        assertThat(allValues.get(0).isDefaultLocation()).isFalse();
        assertThat(allValues.get(1).isDefaultLocation()).isTrue();
    }

    @Test
    public void locationNameBlankOrNull() {
        // given
        Alias defaultAlias1 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true,false,"");
        aliasesService.create(defaultAlias1);

        // when
        Alias defaultAlias2 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true,true,null);
        aliasesService.create(defaultAlias2);

        verify(aliasRepositoryMock).find(OwnerEntityType.PARTICIPANT, 1, "Alias A");
        verify(aliasRepositoryMock,times(2)).create(aliasArgumentCaptor.capture());

        List<Alias> allValues = aliasArgumentCaptor.getAllValues();
        assertThat(allValues).hasSize(2);
        assertThat(allValues.get(0).isDefaultLocation()).isFalse();
        assertThat(allValues.get(1).isDefaultLocation()).isTrue();
        assertThat(allValues.get(0).getLocationName()).isEmpty();
        assertThat(allValues.get(1).getLocationName()).isNull();
    }

    @Test
    public void newDefaultlocation () {
        // given
        Alias primeAlias1 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true,true,"Location 1");
        primeAlias1.setId(1001);
        given(aliasRepositoryMock.find(OwnerEntityType.PARTICIPANT, 1, "Alias A"))
                .willReturn(Optional.of(primeAlias1));


        // when
        Alias defaultAlias2 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true,true,"Location 2");
        defaultAlias2.setId(1002);
        aliasesService.create(defaultAlias2);
        given(aliasRepositoryMock.find(OwnerEntityType.PARTICIPANT, 1, "Alias A"))
                .willReturn(Optional.of(defaultAlias2));

        // when
        Alias defaultAlias3 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true,true,"Location 2");
        defaultAlias2.setId(1003);
        aliasesService.create(defaultAlias3);

        verify(aliasRepositoryMock,times(2)).find(OwnerEntityType.PARTICIPANT, 1, "Alias A");
        verify(aliasRepositoryMock,times(2)).update(aliasArgumentCaptor.capture());
        verify(aliasRepositoryMock,times(2)).create(aliasArgumentCaptor.capture());


        List<Alias> allValues = aliasArgumentCaptor.getAllValues();
        assertThat(allValues).hasSize(4);
        assertThat(allValues.get(0).isDefaultLocation()).isFalse();
        assertThat(allValues.get(1).isDefaultLocation()).isFalse();
        assertThat(allValues.get(2).isDefaultLocation()).isFalse();
        assertThat(allValues.get(3).isDefaultLocation()).isTrue();
    }
}