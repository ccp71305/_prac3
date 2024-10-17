package com.inttra.mercury.domainwhitelist.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.domainwhitelist.model.CompanyDomainWhitelist;
import com.inttra.mercury.domainwhitelist.persistence.DomainWhitelistDao;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import java.util.Date;
import java.util.List;

@Singleton
public class DomainWhiteListService {

    private DomainWhitelistDao domainWhitelistDao;
    private AuditTrailService auditTrailService;

    @Inject
    public DomainWhiteListService(DomainWhitelistDao domainWhitelistDao, AuditTrailService auditTrailService) {
        this.domainWhitelistDao = domainWhitelistDao;
        this.auditTrailService = auditTrailService;
    }


    public CompanyDomainWhitelist addDomainWhitelist(CompanyDomainWhitelist companyDomainWhitelist, InttraPrincipal inttraPrincipal) {
        companyDomainWhitelist.setDomain(companyDomainWhitelist.getDomain().trim().toLowerCase());
        companyDomainWhitelist.setLastModifiedBy(inttraPrincipal.calcFullName());
        companyDomainWhitelist.setLastModifiedDate(new Date());
        int rowCount = domainWhitelistDao.insertDomainWhiteList(companyDomainWhitelist);
        AuditTrail auditTrail = AuditTrail.builder()
                .type(CompanyDomainWhitelist.class)
                .displayName("Company Domain Whitelist")
                .entityId(String.valueOf(companyDomainWhitelist.getInttraCompanyId()))
                .attributeName("Domain Whitelist")
                .newValue(companyDomainWhitelist.getDomain())
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(companyDomainWhitelist)
                .build();
        auditTrailService.addAuditTrail(auditTrail);
        return companyDomainWhitelist;
    }

    public List<CompanyDomainWhitelist> getDomainsByInttraCompanyId(int inttraCompanyId) {
        return domainWhitelistDao.getDomainsByInttraCompanyId(inttraCompanyId);
    }

    public void deleteDomainById(int id, InttraPrincipal inttraPrincipal) {
        CompanyDomainWhitelist companyDomainWhitelist = domainWhitelistDao.getDomainById(id);
        if (companyDomainWhitelist == null) {
            throw new WebApplicationException("Invalid Domain id", Response.Status.BAD_REQUEST);
        }
        domainWhitelistDao.deleteDomainById(id);
        AuditTrail auditTrail = AuditTrail.builder()
                .type(CompanyDomainWhitelist.class)
                .displayName("Company Domain Whitelist")
                .entityId(String.valueOf(companyDomainWhitelist.getInttraCompanyId()))
                .attributeName("Domain Whitelist")
                .previousValue(companyDomainWhitelist.getDomain())
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(companyDomainWhitelist)
                .build();
        auditTrailService.addAuditTrail(auditTrail);
    }

    public CompanyDomainWhitelist getDomainsById(int id) {
        return domainWhitelistDao.getDomainById(id);
    }

    public List<CompanyDomainWhitelist> getDomainsByDomainName(String domain) {
        return domainWhitelistDao.getDomainsByDomainName(domain.toLowerCase());
    }
}
