package com.inttra.mercury.globalcompany.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyRepository;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

@Singleton
public class GlobalCompanyService {

    private final GlobalCompanyRepository globalCompanyRepository;

    @Inject
    public GlobalCompanyService(GlobalCompanyRepository repository) {
        this.globalCompanyRepository = repository;
    }

    public List<GlobalCompany> getGlobalCompanies(String name) {
        return globalCompanyRepository.search(name);
    }

    public Optional<GlobalCompany> getById(int id) {
        return globalCompanyRepository.findById(id);
    }

    public Optional<GlobalCompany> create(GlobalCompany globalCompany) {
        List<GlobalCompany> companies = globalCompanyRepository.search(globalCompany.getGlobalCompanyName());

        if (companies.isEmpty()) {
            return globalCompanyRepository.create(globalCompany);
        } else {
            throw new WebApplicationException("Global Company Name already exists", Response.Status.BAD_REQUEST);
        }

    }

    public Optional<GlobalCompany> update(GlobalCompany changedGlobalCompany) {
        List<GlobalCompany> companies = globalCompanyRepository.search(changedGlobalCompany.getGlobalCompanyName());

        if (companies.isEmpty()) {
             return globalCompanyRepository.update(changedGlobalCompany);
        }  else {
            throw new WebApplicationException("Global Company Name already exists", Response.Status.BAD_REQUEST);
        }
    }

    public void delete(int globalCompanyId) {
        globalCompanyRepository.delete(globalCompanyId);
    }

}
