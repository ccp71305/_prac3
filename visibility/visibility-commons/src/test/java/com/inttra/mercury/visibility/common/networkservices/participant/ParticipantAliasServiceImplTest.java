package com.inttra.mercury.visibility.common.networkservices.participant;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;

public class ParticipantAliasServiceImplTest {
    @Mocked
    private NetworkServiceClient client;

    private ServiceDefinition serviceDefinition;
    private ParticipantAliasServiceImpl participantAliasService;

    @Before
    public void setup() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("participants/");
        serviceDefinition.setName("alias");
        participantAliasService = new ParticipantAliasServiceImpl(serviceDefinition, client);
    }

    @Test
    public void getByAliasName() {
        String aliasName = "ALIAS";
        int ownerParticipantId = 100;
        String url = "participants/aliases/" + aliasName;
        List<Alias> aliasList = List.of(new Alias());
        Optional<List<Alias>> optAliasList = Optional.of(aliasList);
        new Expectations() {{
            client.get(url, (MultivaluedHashMap<String, Object>)any, (GenericType<List<Alias>>)any);
            result = optAliasList;
        }};
        assertEquals(aliasList, participantAliasService.getByAliasName(aliasName, ownerParticipantId));
    }

    @Test
    public void getByParticipantId() {
        int aliasPartnerId = 1;
        int ownerParticipantId = 100;
        String url = "participants/" + aliasPartnerId + "/aliases";
        Alias alias = new Alias();
        Optional<Alias> optAlias = Optional.of(alias);
        new Expectations() {{
            client.get(url, (MultivaluedHashMap<String, Object>)any, Alias.class);
            result = optAlias;
        }};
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
        new Expectations() {{
            client.get(url, (MultivaluedHashMap<String, Object>)any, Alias.class);
            result = optAlias;
        }};
        assertEquals(alias, service.getByParticipantId(aliasPartnerId, ownerParticipantId));

    }
}