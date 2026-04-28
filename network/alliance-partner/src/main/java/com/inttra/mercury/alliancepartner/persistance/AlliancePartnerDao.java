package com.inttra.mercury.alliancepartner.persistance;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.Partnership;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.sql.Date;
import java.util.List;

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

    public List<AlliancePartner> searchAlliancePartner(Integer partnerCompanyId, String partnerCompanyName, String country, String city, Integer associatedCompanyId, String associatedCompanyName) {
        return alliancePartnerMapper.searchAlliancePartner(partnerCompanyId, partnerCompanyName, country, city, associatedCompanyId, associatedCompanyName);
    }

    public AlliancePartner mapPartners(Integer alliancePartnerId, AlliancePartner alliancePartner, String createdBy) {
        
        Date currentDate = new Date(System.currentTimeMillis());
        alliancePartnerMapper.mapPartners(alliancePartnerId, alliancePartner, createdBy,currentDate);
        return getAlliancePartner(alliancePartnerId);
    }

    public void demapPartners(Integer alliancePartnerId, Integer networkParticipantId) {
        alliancePartnerMapper.demapPartners(alliancePartnerId, networkParticipantId);
    }

    public List<Integer> getMappedAlliancePartnerIdsByNetworkParticipantId(Integer networkParticipantId) {
        return alliancePartnerMapper.getMappedAlliancePartnerIdsByNetworkParticipantId(networkParticipantId);
    }

    public AlliancePartner insertAlliancePartner(AlliancePartner alliancePartner) {
        alliancePartnerMapper.insertAlliancePartner(alliancePartner);
        return alliancePartner;
    }

    public AlliancePartner editAlliancePartner(Integer alliancePartnerId, AlliancePartner alliancePartner, String updatedBy) {
        Date currentDate = new Date(System.currentTimeMillis());
        alliancePartnerMapper.editAlliancePartner(alliancePartnerId, alliancePartner, updatedBy, currentDate);
        return getAlliancePartner(alliancePartnerId);
    }

    public AlliancePartner findAlliancePartnerByNetworkParticipantIdAndType(Integer networkParticipantId, String alliancePartnerType) {
        return alliancePartnerMapper.findAlliancePartnerByNetworkParticipantIdAndType(networkParticipantId, alliancePartnerType);
    }

    public List<AlliancePartner> exportAlliancePartners(List<Integer> alliancePartnerIds) {
        return alliancePartnerMapper.exportAlliancePartners(alliancePartnerIds);
    }

    public List<Partnership> getPartnerships(Integer networkParticipantId) {
        return alliancePartnerMapper.getPartnerships(networkParticipantId);
    }

    public void demapAllPartnersByAlliancePartnerId(Integer alliancePartnerId) {
        alliancePartnerMapper.demapAllPartnersByAlliancePartnerId(alliancePartnerId);
    }
}
