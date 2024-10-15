package com.inttra.mercury.domainwhitelist.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.domainwhitelist.model.CompanyDomainWhitelist;

import java.util.List;

@Singleton
public class DomainWhitelistDao {
    @Inject
    private DomainWhitelistMapper mapper;


    public int insertDomainWhiteList(CompanyDomainWhitelist companyDomainWhitelist) {
        return mapper.insertDomainWhitelist(companyDomainWhitelist);
    }

    public List<CompanyDomainWhitelist> getDomainsByInttraCompanyId(int inttraCompanyId) {

        return mapper.getDomainsByInttraCompanyId(inttraCompanyId);
    }

    public CompanyDomainWhitelist getDomainById(int id) {
        return mapper.getDomainById(id);
    }

    public void deleteDomainById(int id) {
        mapper.deleteDomainById(id);
    }

    public List<CompanyDomainWhitelist> getDomainsByDomainName(String domain) {
        return mapper.getDomainsByDomainName(domain);
    }
}
