package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ClientRole;
import com.inttra.mercury.auth.persistence.mapper.aurora.ClientMapper;

import java.util.List;

/**
 *
 */
public class ClientDao {

    @Inject
    private ClientMapper mapper;

    public Client createClient(Client client) {
        int id = mapper.insert(client);
        return mapper.selectById(client.getClientId());
    }

    public Client createClientForCompanyId(Client client) {
        int id = mapper.insertWithCompanyId(client);
        return mapper.selectById(client.getClientId());
    }

    public Client updateClient(Client client) {
        int id = mapper.update(client);
        return mapper.selectById(client.getClientId());
    }

    public Client getClient(String id) {
        return mapper.selectById(id);
    }

    public List<Client> getClientbyCompanyId(int companyId) {
        return mapper.selectByCompanyId(companyId);
    }

    public int delete(String id) {
        mapper.deleteClientRoles(id);
        return mapper.delete(id);
    }

    public List<ClientRole> getClientRoles(String clientId) {
        return mapper.getClientRoles(clientId);
    }

    public void addClientRole(ClientRole clientRole) {
        mapper.addClientRole(clientRole);
    }

    public void deleteClientRoles(String clientId) {
        mapper.deleteClientRoles(clientId);
    }

}
