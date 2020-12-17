package com.inttra.mercury.globalcompany.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.globalcompany.model.GlobalCompany;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


public class GlobalCompanyRepository {

    private final GlobalCompanyMapper mapper;

    @Inject
    public GlobalCompanyRepository(GlobalCompanyMapper globalCompanyMapper) {
        this.mapper = globalCompanyMapper;
    }

    public List<GlobalCompany> search(String name) {
        List<GlobalCompany> globalCompanies = mapper.search(name);
        return globalCompanies == null ? Collections.emptyList() : globalCompanies;
    }

    public Optional<GlobalCompany> findById(int id) {
        GlobalCompany globalCompany = mapper.findById(id);
        return Optional.ofNullable(globalCompany);
    }

    public Optional<GlobalCompany> create(GlobalCompany globalCompany) {
        mapper.create(globalCompany);
        return Optional.ofNullable(mapper.findById(globalCompany.getId()));
    }

    public Optional<GlobalCompany> update(GlobalCompany changedGlobalCompany) {
        mapper.update(changedGlobalCompany);
        return Optional.ofNullable(mapper.findById(changedGlobalCompany.getId()));
    }

    public void delete(int globalCompanyId) {
        mapper.delete(globalCompanyId);
    }

}
