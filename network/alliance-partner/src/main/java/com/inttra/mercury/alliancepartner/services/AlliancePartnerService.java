package com.inttra.mercury.alliancepartner.services;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import com.inttra.mercury.auth.model.InttraPrincipal;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.Date;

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

    public AlliancePartner createAlliancePartner(AlliancePartner alliancePartner, InttraPrincipal inttraPrincipal) {
        Date now = new Date();
        alliancePartner.setCreatedBy(inttraPrincipal.calcFullName());
        alliancePartner.setUpdatedBy(inttraPrincipal.calcFullName());
        alliancePartner.setCreatedOn(now);
        alliancePartner.setUpdatedOn(now);
        return alliancePartnerDao.insertAlliancePartner(alliancePartner);
    }
}
