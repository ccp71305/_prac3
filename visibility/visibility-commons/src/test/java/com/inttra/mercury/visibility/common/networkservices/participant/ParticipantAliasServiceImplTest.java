package com.inttra.mercury.visibility.common.networkservices.participant;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;

import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ParticipantAliasServiceImplTest {
    @Mock
    private NetworkServiceClient client;
    private ParticipantAliasServiceImpl participantAliasService;

    @BeforeEach
    public void setup() {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("participants/");
        serviceDefinition.setName("alias");
        participantAliasService = new ParticipantAliasServiceImpl(serviceDefinition, client);
        clearInvocations(client);
    }

    @Test
    public void getByAliasName() {
        String aliasName = "ALIAS";
        int ownerParticipantId = 100;
        String url = "participants/aliases/" + aliasName;
        List<Alias> aliasList = List.of(new Alias());
        Optional<List<Alias>> optAliasList = Optional.of(aliasList);
        when(client.get(eq(url), any(), any(GenericType.class))).thenReturn(optAliasList);
        assertEquals(aliasList, participantAliasService.getByAliasName(aliasName, ownerParticipantId));
    }

    @Test
    public void getByParticipantId() {
        int aliasPartnerId = 1;
        int ownerParticipantId = 100;
        String url = "participants/" + aliasPartnerId + "/aliases";
        Alias alias = new Alias();
        Optional<Alias> optAlias = Optional.of(alias);
        when(client.get(eq(url), any(), eq(Alias.class))).thenReturn(optAlias);
        assertEquals(alias, participantAliasService.getByParticipantId(aliasPartnerId, ownerParticipantId));
    }

    @Test
    public void urlWithAlias() {
        ServiceDefinition def = new ServiceDefinition();
        def.setUri("participants/aliases");
        def.setName("alias");
        ParticipantAliasServiceImpl service = new ParticipantAliasServiceImpl(def, client);
        int aliasPartnerId = 1;
        int ownerParticipantId = 100;
        String url = "participants/" + aliasPartnerId + "/aliases";
        Alias alias = new Alias();
        Optional<Alias> optAlias = Optional.of(alias);
        when(client.get(eq(url), any(), eq(Alias.class))).thenReturn(optAlias);
        assertEquals(alias, service.getByParticipantId(aliasPartnerId, ownerParticipantId));
    }
}