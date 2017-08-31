package com.inttra.mercury.aliases.service;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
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
public class AliasesServiceTest {
    @Mock
    private AliasesDao aliasesDao;

    @InjectMocks
    private AliasesService aliasesService;

    @Captor
    private ArgumentCaptor<Alias> aliasArgumentCaptor;

    @Test
    public void shouldGuaranteeSinglePrimeAlias() {
        // given
        Alias primeAlias1 = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Alias A", true);
        primeAlias1.setId(100);
        given(aliasesDao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2))
                .willReturn(Optional.of(primeAlias1));

        // when
        Alias primeAlias2 = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Alias B", true);
        aliasesService.create(primeAlias2);

        verify(aliasesDao).getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2);
        verify(aliasesDao).update(aliasArgumentCaptor.capture());
        verify(aliasesDao).insert(aliasArgumentCaptor.capture());

        List<Alias> allValues = aliasArgumentCaptor.getAllValues();
        assertThat(allValues).hasSize(2);
        assertThat(allValues.get(0).isPrime()).isFalse();
        assertThat(allValues.get(1).isPrime()).isTrue();
    }
}
