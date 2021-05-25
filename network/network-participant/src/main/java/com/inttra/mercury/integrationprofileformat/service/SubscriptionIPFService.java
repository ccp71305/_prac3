package com.inttra.mercury.integrationprofileformat.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyRepository;
import com.inttra.mercury.globalcompany.service.GlobalCompanyInttraService;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

@Singleton
public class SubscriptionIPFService {

    private IntegrationProfileDao integrationProfileDao;

    @Inject
    public SubscriptionIPFService(IntegrationProfileDao integrationProfileDao) {
        this.integrationProfileDao = integrationProfileDao;
    }

    public List<SubscriptionIPF> getIntegrationProfileFormats(String name) {
        return null;
    }

}
