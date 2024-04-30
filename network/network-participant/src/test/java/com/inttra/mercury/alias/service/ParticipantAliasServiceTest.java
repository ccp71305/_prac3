package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.ParticipantAliasRepository;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.any;

@RunWith(MockitoJUnitRunner.class)
public class ParticipantAliasServiceTest {
    @Mock
    private ParticipantAliasRepository aliasRepositoryMock;
    @Captor
    private ArgumentCaptor<Alias> aliasArgumentCaptor;
    @InjectMocks
    private ParticipantAliasMercuryService aliasesService;

    @Test
    public void shouldGuaranteeSinglePrimeAlias() {
        // given
        Alias primeAlias1 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias A", true, true, false);
        primeAlias1.setId(100);
        given(aliasRepositoryMock.findInPrimary(OwnerEntityType.PARTICIPANT, 1, 2))
                .willReturn(Optional.of(primeAlias1));

        // when
        Alias primeAlias2 = new Alias(OwnerEntityType.PARTICIPANT, 1, 2, "Alias B", true, true, false);
        aliasesService.create(primeAlias2);

        verify(aliasRepositoryMock).findInPrimary(OwnerEntityType.PARTICIPANT, 1, 2);
        verify(aliasRepositoryMock).update(aliasArgumentCaptor.capture());
        verify(aliasRepositoryMock).create(aliasArgumentCaptor.capture());

        List<Alias> allValues = aliasArgumentCaptor.getAllValues();
        assertThat(allValues).hasSize(2);
        assertThat(allValues.get(0).isPrime()).isFalse();
        assertThat(allValues.get(1).isPrime()).isTrue();
    }


    @Test
    public void shouldGuaranteeSingleDefaultCompany() {
        // given
        Alias aliasWithDefaulCompany = Alias.builder()
                .id(100).ownerType(OwnerEntityType.PARTICIPANT).ownerId(1).refId(2).alias("Alias A").defaultCompany(true).active(true)
                .build();
        Alias aliasWithOutDefaulCompany = Alias.builder()
                .id(101).ownerType(OwnerEntityType.PARTICIPANT).ownerId(1).refId(3).alias("Alias A").defaultCompany(false).active(true)
                .build();
        given(aliasRepositoryMock.find(OwnerEntityType.PARTICIPANT, 1, "Alias A", true))
            .willReturn(Arrays.asList(aliasWithDefaulCompany, aliasWithOutDefaulCompany));

        // when
        Alias newAliasWithDefaultCompany = Alias.builder()
                .id(102).ownerType(OwnerEntityType.PARTICIPANT).ownerId(1).refId(4).alias("Alias A").defaultCompany(true).active(true)
                .build();
        aliasesService.create(newAliasWithDefaultCompany);

        verify(aliasRepositoryMock, times(1)).find(OwnerEntityType.PARTICIPANT, 1, "Alias A", true);
        verify(aliasRepositoryMock, times(1)).update(aliasArgumentCaptor.capture());
        verify(aliasRepositoryMock).create(aliasArgumentCaptor.capture());

        List<Alias> allValues = aliasArgumentCaptor.getAllValues();
        assertThat(allValues).hasSize(2);
        assertThat(allValues.get(0).isDefaultCompany()).isFalse();
        assertThat(allValues.get(1).isDefaultCompany()).isTrue();
    }
    @Test
    public void testDelete(){
        BigDecimal userId = BigDecimal.valueOf(1000);
        Alias alias = Alias.builder()
                .id(101)
                .ownerType(OwnerEntityType.PARTICIPANT)
                .ownerId(1)
                .refId(3)
                .alias("Alias Test")
                .defaultCompany(false)
                .active(true)
                .build();
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setLegacyId(1000);
        inttraPrincipal.setId("1011");
        inttraPrincipal.setNetworkParticipantId(1);
        inttraPrincipal.setCompanyId(100);

        ParticipantAliasMercuryService aliasMercuryService = mock(ParticipantAliasMercuryService.class);
        ParticipantAliasInttraService aliasInttraService = mock(ParticipantAliasInttraService.class);
        AuditTrailService auditTrailService = mock(AuditTrailService.class);

        // Mock the behavior of getAliasById
        when(aliasMercuryService.getAliasById(alias.getId())).thenReturn(alias);

        // Create an instance of the class containing the delete method
        ParticipantAliasService participantAliasService = new ParticipantAliasService(aliasMercuryService,  aliasInttraService, auditTrailService);

        // Test the delete method
        participantAliasService.delete(alias, inttraPrincipal);

        // Assertions
        verify(aliasMercuryService, times(1)).delete(alias.getId());
        verify(aliasInttraService, times(1)).delete(alias, userId);
        verify(auditTrailService, times(1)).addAuditTrails(any());

    }

}
