package com.inttra.mercury.alliancepartner.services;

import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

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
}
