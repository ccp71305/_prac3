package com.inttra.mercury.authentication.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.authentication.model.Client;
import com.inttra.mercury.authentication.persistence.mapper.aurora.AuthenticationMapper;

import java.util.List;

/**
 *
 */
public class AuthenticationDao {

    @Inject
    private AuthenticationMapper mapper;

    public Client createClient(Client client) {
        int id = mapper.insert(client);
        return mapper.selectById(client.getClientId());
    }

    public Client updateClient(Client client) {
        int id = mapper.update(client);
        return mapper.selectById(client.getClientId());
    }

    public List<Client> getAllClients() {
        return mapper.selectAll();
    }

    public Client getClient(String id) {
        return mapper.selectById(id);
    }

    public int delete(String id) {
        return mapper.delete(id);
    }

}
