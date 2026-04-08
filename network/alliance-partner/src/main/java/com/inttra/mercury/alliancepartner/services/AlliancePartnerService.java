package com.inttra.mercury.alliancepartner.services;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import com.inttra.mercury.auth.model.InttraPrincipal;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.WebApplicationException;

import java.util.Date;
import java.util.List;

@Singleton
public class AlliancePartnerService {

    private final AlliancePartnerDao alliancePartnerDao;

    @Inject
    public AlliancePartnerService(AlliancePartnerDao alliancePartnerDao) {
        this.alliancePartnerDao = alliancePartnerDao;
    }

    public AlliancePartnerDao getAlliancePartnerDao() {
        return alliancePartnerDao;
    }

    public AlliancePartner getAlliancePartner(Integer id) {
        return alliancePartnerDao.getAlliancePartner(id);
    }

    public List<AlliancePartner> searchAlliancePartner(Integer inttraCompanyId, String name, String country, String city) {
        if(inttraCompanyId == null && name == null && country == null && city == null) {
            throw new WebApplicationException("At least one search criteria must be provided", 400);
        }
        return alliancePartnerDao.searchAlliancePartner(inttraCompanyId, name, country, city);
    }

    public AlliancePartner createAlliancePartner(AlliancePartner alliancePartner, InttraPrincipal inttraPrincipal) {
        Date now = new Date();
        alliancePartner.setCreatedBy(inttraPrincipal.calcFullName());
        alliancePartner.setUpdatedBy(inttraPrincipal.calcFullName());
        alliancePartner.setCreatedOn(now);
        alliancePartner.setUpdatedOn(now);
        return alliancePartnerDao.insertAlliancePartner(alliancePartner);
    }
}
