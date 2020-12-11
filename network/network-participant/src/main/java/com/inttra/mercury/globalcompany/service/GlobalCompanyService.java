package com.inttra.mercury.globalcompany.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyRepository;

import java.util.List;
import java.util.Optional;

@Singleton
public class GlobalCompanyService {

    private final GlobalCompanyRepository globalCompanyRepository;

    @Inject
    public GlobalCompanyService(GlobalCompanyRepository repository) {
        this.globalCompanyRepository = repository;
    }

    public List<GlobalCompany> getGlobalCompanies(int id, String name) {
        return globalCompanyRepository.find(id, name);
    }

    public Optional<GlobalCompany> getById(int id) {
        return globalCompanyRepository.findById(id);
    }

    public Optional<GlobalCompany> create(GlobalCompany globalCompany) {
        return globalCompanyRepository.create(globalCompany);
    }

    public Optional<GlobalCompany> update(GlobalCompany changedGlobalCompany) {
        return globalCompanyRepository.update(changedGlobalCompany);
    }

    public void delete(int globalCompanyId) {
        globalCompanyRepository.delete(globalCompanyId);
    }

}
