package com.inttra.mercury.globalcompany.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyInttraRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.Date;
import java.util.Optional;

@Singleton
public class GlobalCompanyInttraService {

    private final GlobalCompanyInttraRepository globalCompanyRepository;

    @Inject
    public GlobalCompanyInttraService(GlobalCompanyInttraRepository repository) {
        this.globalCompanyRepository = repository;
    }

    public Optional<GlobalCompany> insertGlobalCompany(GlobalCompany globalCompany) {
        Optional<GlobalCompany> companies = globalCompanyRepository.findByName(globalCompany.getGlobalCompanyName());

        if (companies.isEmpty()) {
            globalCompany.setCreatedDate(new Date());
            return globalCompanyRepository.create(globalCompany);
        }
        return companies;
    }

    public Optional<GlobalCompany> update(GlobalCompany changedGlobalCompany) {
        Optional<GlobalCompany> companies = globalCompanyRepository.findById(Long.valueOf(changedGlobalCompany.getId()));

        if (!companies.isEmpty()) {
            changedGlobalCompany.setLastModifiedDate(new Date());
             return globalCompanyRepository.update(changedGlobalCompany);
        }  else {
            throw new WebApplicationException("Global company doest not exists", Response.Status.BAD_REQUEST);
        }
    }

    public void delete(Long globalCompanyId) {
        Optional<GlobalCompany> companies = globalCompanyRepository.findById(globalCompanyId);
        if(!companies.isEmpty()) {
            globalCompanyRepository.delete(globalCompanyId);
        }
    }

    public void mapGlobalCompany(NetworkParticipant networkParticipant) {
        //Optional<NetworkParticipant> companyRecord = globalCompanyRepository.findCompanyById(networkParticipant.getInttraCompanyId());
        int returnValue = globalCompanyRepository.findCompanyById(networkParticipant.getInttraCompanyId());
        if ( returnValue != 0) {
           globalCompanyRepository.updateMapping(networkParticipant);
        }  else {
            throw new WebApplicationException("Inttra company doesnt exists", Response.Status.BAD_REQUEST);
        }
    }

}
