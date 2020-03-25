package com.inttra.mercury.clients.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.model.Status;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapperReadOnly;
import org.apache.ibatis.exceptions.PersistenceException;

import java.util.List;

/**
 *
 */
public class ClientDao {

    @Inject
    private ClientMapper mapper;

    @Inject
    private ClientMapperReadOnly mapperReadOnly;

    public Client createClient(Client client) {
        int id = mapper.insert(client);
        return mapper.selectById(client.getClientId(), Status.ACTIVE);
    }

    public Client createClientForCompanyId(Client client) throws PersistenceException {
        int id = mapper.insertWithCompanyId(client);

        // Verify passed company id exists within NetworkParticipant
        Client createdClient = mapper.selectById(client.getClientId(), Status.ACTIVE);
        if (createdClient == null || createdClient.getCompanyId() == null) {
            delete(client.getClientId());
            throw new PersistenceException("Missing/Wrong Company Id");
        }

        return createdClient;
    }

    public Client updateClient(Client client) {
        int id = mapper.update(client);
        return mapper.selectById(client.getClientId(), client.getStatus());
    }

    public Client updateSecret(Client client, String hashedSecret) {
        mapper.updateSecret(client, hashedSecret);
        return mapper.selectById(client.getClientId(), Status.ACTIVE);
    }

    public Client getClient(String id) {
        return mapperReadOnly.selectById(id, Status.ACTIVE);
    }

    public Client getClient(String id, String status) {
        return mapperReadOnly.selectById(id, status);
    }

    public List<Client> getClientbyCompanyId(int companyId, String status) {
        return mapperReadOnly.selectByCompanyId(companyId, status);
    }

    public int delete(String id) {
        mapper.deleteClientRoles(id);
        return mapper.delete(id);
    }

    public List<ClientRole> getClientRoles(String clientId) {
        return mapperReadOnly.getClientRoles(clientId);
    }

    public void addClientRole(ClientRole clientRole) {
        mapper.addClientRole(clientRole);
    }

    public void deleteClientRole(String clientId, ClientRole clientRole) {
        mapper.deleteClientRole(clientId, clientRole.getRole());
    }

    public void deleteClientRoles(String clientId) {
        mapper.deleteClientRoles(clientId);
    }

}
