package com.inttra.mercury.alliancepartner.persistance;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class AlliancePartnerDao {

    private final AlliancePartnerMapper alliancePartnerMapper;

    @Inject
    public AlliancePartnerDao(AlliancePartnerMapper alliancePartnerMapper) {
        this.alliancePartnerMapper = alliancePartnerMapper;
    }

    public AlliancePartnerMapper getMapper() {
        return alliancePartnerMapper;
    }
}
