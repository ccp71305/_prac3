package com.inttra.mercury.alliancepartner.persistance;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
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

    public AlliancePartner getAlliancePartner(Integer id) {
        return alliancePartnerMapper.getAlliancePartner(id);
    }

    public AlliancePartner insertAlliancePartner(AlliancePartner alliancePartner) {
        alliancePartnerMapper.insertAlliancePartner(alliancePartner);
        return alliancePartner;
    }
}
