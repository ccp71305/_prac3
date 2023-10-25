package com.inttra.mercury.partnerships.service;

import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.persistence.PartnershipInttraRepository;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import jakarta.inject.Inject;
import java.util.List;

@Slf4j
public class PartnershipInttraService {

    private final NetworkParticipantDao networkparticipantDao;
    private final PartnershipInttraRepository partnershipInttraRepository;

    @Inject
    public PartnershipInttraService(NetworkParticipantDao networkparticipantDao,
                                    PartnershipInttraRepository partnershipInttraRepository) {
        this.networkparticipantDao = networkparticipantDao;
        this.partnershipInttraRepository = partnershipInttraRepository;
    }

    @Transactional
    public void addParticipantPartnerships(Integer modifiedUserId, List<Partnership> partnerships) {

        partnerships.forEach(partnership -> {
            NetworkParticipant sourceNetworkParticipant = networkparticipantDao.getNetworkParticipantById(partnership.getSourceNetworkParticipantId());
            NetworkParticipant targetNetworkParticipant = networkparticipantDao.getNetworkParticipantById(partnership.getTargetNetworkParticipantId());

            partnershipInttraRepository.addPartnership(modifiedUserId, sourceNetworkParticipant.getInttraCompanyId(),
                                                       targetNetworkParticipant.getInttraCompanyId());
        });
    }


    @Transactional
    public void deleteParticipantPartnerships(Integer modifiedUserId, Partnership partnership) {

        NetworkParticipant sourceNetworkParticipant = networkparticipantDao.getNetworkParticipantById(partnership.getSourceNetworkParticipantId());
        NetworkParticipant targetNetworkParticipant = networkparticipantDao.getNetworkParticipantById(partnership.getTargetNetworkParticipantId());
        partnershipInttraRepository.deletePartnership(modifiedUserId, sourceNetworkParticipant.getInttraCompanyId(),
                                                      targetNetworkParticipant.getInttraCompanyId());
    }
}
