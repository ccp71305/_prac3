package com.inttra.mercury.globalcompany.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import java.util.Optional;


public class GlobalCompanyInttraRepository {

    private final InttraGlobalCompanyMapper inttraMapper;

    @Inject
    public GlobalCompanyInttraRepository(InttraGlobalCompanyMapper globalCompanyMapper) {
        this.inttraMapper = globalCompanyMapper;
    }

    public Optional<GlobalCompany> findByName(String companyName) {
        GlobalCompany globalCompany = inttraMapper.getGlobalCompanyByName(companyName);
        return Optional.ofNullable(globalCompany);
    }

    public Optional<GlobalCompany> findById(Long companyId) {
        GlobalCompany globalCompany = inttraMapper.getGlobalCompanyById(companyId);
        return Optional.ofNullable(globalCompany);
    }

    public int findCompanyById(int companyId) {
        return inttraMapper.getCompanyById(Long.valueOf(companyId));
    }

    public Optional<GlobalCompany> create(GlobalCompany globalCompany) {
        inttraMapper.insertGlobalCompany(globalCompany);
        return Optional.ofNullable(inttraMapper.getGlobalCompanyById(Long.valueOf(globalCompany.getId())));
    }

    public Optional<GlobalCompany> update(GlobalCompany changedGlobalCompany) {
        inttraMapper.updateGlobalCompany(changedGlobalCompany);
        return Optional.ofNullable(inttraMapper.getGlobalCompanyByName(changedGlobalCompany.getGlobalCompanyName()));
    }

    public void delete(Long globalCompanyId) {
        inttraMapper.deleteGlobalCompany(globalCompanyId);
    }

    public void updateMapping(NetworkParticipant company) {
        inttraMapper.updateCompany(company);
    }
}
