package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.model.ReferencedEntityType;
import com.inttra.mercury.alias.persistence.ParticipantAliasRepository;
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
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ParticipantAliasServiceTest {
    @Mock
    private ParticipantAliasRepository aliasRepositoryMock;
    @Captor
    private ArgumentCaptor<Alias> aliasArgumentCaptor;
    @InjectMocks
    private ParticipantAliasService aliasesService;

    @Test
    public void shouldGuaranteeSinglePrimeAlias() {
        // given
        Alias primeAlias1 = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Alias A", true, true);
        primeAlias1.setId(100);
        given(aliasRepositoryMock.find(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2))
                .willReturn(Optional.of(primeAlias1));

        // when
        Alias primeAlias2 = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Alias B", true, true);
        aliasesService.create(primeAlias2);

        verify(aliasRepositoryMock).find(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2);
        verify(aliasRepositoryMock).update(aliasArgumentCaptor.capture());
        verify(aliasRepositoryMock).create(aliasArgumentCaptor.capture());

        List<Alias> allValues = aliasArgumentCaptor.getAllValues();
        assertThat(allValues).hasSize(2);
        assertThat(allValues.get(0).isPrime()).isFalse();
        assertThat(allValues.get(1).isPrime()).isTrue();
    }
}