package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class SupplyService {
    private final SupplyDao supplyDao;
    private final AuditService auditService;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public SupplyService(SupplyDao supplyDao, AuditService auditService, NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.supplyDao = supplyDao;
        this.auditService = auditService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public List<Supply> find(Integer inttraCompanyId, YearAndWeek from, YearAndWeek to) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        return supplyDao.findSupplies(globalParticipantId, from, to);
    }

    public List<Supply> save(User user, List<Supply> supplies) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        supplies.forEach(supply -> {
            supply.setGlobalParticipantId(globalParticipantId);
            supply.setAudit(auditService.generateAudit(supply, user));
        });
        return supplyDao.saveAll(supplies);
    }

    public Supply updateSupply(Supply changedSupply) {
        Supply supply = supplyDao.findOne(changedSupply.getUniqueId());
        supply.setTeuQuantity(changedSupply.getTeuQuantity());
        return supplyDao.save(supply);
    }
}
