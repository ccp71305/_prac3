package com.inttra.mercury.globalcompany.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.compliance.model.ExceptionType;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

@Singleton
public class GlobalCompanyService {

    public static final String GLOBAL_COMPANY_NAME_ALREADY_EXISTS = "Global Company Name already exists";
    public static final String GLOBAL_COMPANY_NAME_DOESNT_EXISTS = "Global Company Name doesnt exists";
    private final GlobalCompanyRepository globalCompanyRepository;
    private GlobalCompanyInttraService globalCompanyInttraService;
    private NetworkParticipantDao networkparticipantDao;

    @Inject
    public GlobalCompanyService(GlobalCompanyRepository repository, GlobalCompanyInttraService inttraService, NetworkParticipantDao networkparticipantDao) {
        this.globalCompanyRepository = repository;
        this.globalCompanyInttraService = inttraService;
        this.networkparticipantDao = networkparticipantDao;
    }

    public List<GlobalCompany> getGlobalCompanies(String name) {
        return globalCompanyRepository.search(name);
    }

    public Optional<GlobalCompany> getById(int id) {
        return globalCompanyRepository.findById(id);
    }

    public Optional<GlobalCompany> create(GlobalCompany globalCompany) {
        Optional<GlobalCompany> companies = globalCompanyRepository.findByName(globalCompany.getGlobalCompanyName());

        if (companies == null || companies.isEmpty()) {
            Optional<GlobalCompany> createResult = globalCompanyRepository.create(globalCompany);
            try{
                //Pass the ID from mySQL to Oracle
                globalCompany.setId(createResult.get().getId());
                globalCompanyInttraService.insertGlobalCompany(globalCompany);
            }catch (Exception e){
                this.delete(createResult.get().getId());
                throw new WebApplicationException("Found issue during Global Company Sync with Legacy");
            }
            return createResult;
        } else {
            throw new WebApplicationException("Global Company Name already exists", Response.Status.BAD_REQUEST);
        }

    }

    public Optional<GlobalCompany> update(GlobalCompany changedGlobalCompany) {
        Optional<GlobalCompany> companies = globalCompanyRepository.findById(changedGlobalCompany.getId());
        if(!companies.get().getGlobalCompanyName().equals(changedGlobalCompany.getGlobalCompanyName())){
            Optional<GlobalCompany> companiesWithName = globalCompanyRepository.findByName(changedGlobalCompany.getGlobalCompanyName());
            if(companiesWithName.isPresent()){
                throw new WebApplicationException(GLOBAL_COMPANY_NAME_ALREADY_EXISTS, Response.Status.BAD_REQUEST);
            }
        }
        if (!companies.isEmpty()) {
            Optional<GlobalCompany> updateResult = globalCompanyRepository.update(changedGlobalCompany);
            try {
                globalCompanyInttraService.update(changedGlobalCompany);
            }catch (Exception e){
                companies.ifPresent(globalCompanyRepository::update);
            }
            return updateResult;
        }  else {
            throw new WebApplicationException(GLOBAL_COMPANY_NAME_DOESNT_EXISTS, Response.Status.BAD_REQUEST);
        }
    }

    public void mapGlobalCompany(NetworkParticipant networkParticipant) {
        NetworkParticipant networkParticipantRecord = networkparticipantDao.getNetworkParticipantById(networkParticipant.getId());
        if (networkParticipantRecord != null) {
            networkParticipant.setInttraCompanyId(networkParticipantRecord.getInttraCompanyId());
            networkparticipantDao.upsertNetworkParticipant(networkParticipant);
            try {
                globalCompanyInttraService.mapGlobalCompany(networkParticipant);
            }catch (Exception e){
                networkParticipant.setGlobalId(networkParticipantRecord.getGlobalId());
                networkparticipantDao.upsertNetworkParticipant(networkParticipant);
            }
        }  else {
            throw new WebApplicationException("Inttra company doesnt exists", Response.Status.BAD_REQUEST);
        }
    }

    public void delete(int globalCompanyId) {
        Optional<GlobalCompany> companies = globalCompanyRepository.findById(globalCompanyId);
        try {
            globalCompanyInttraService.delete(Long.valueOf(globalCompanyId));
            globalCompanyRepository.delete(globalCompanyId);
        }catch (Exception e){
            companies.ifPresent(globalCompanyRepository::create);
            globalCompanyInttraService.insertGlobalCompany(companies.get());
        }
    }

}
