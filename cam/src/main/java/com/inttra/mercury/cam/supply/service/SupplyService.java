package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class SupplyService {
    private final SupplyDao supplyDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final SupplyExternalDataCollector supplyExternalDataCollector;
    private final SupplyExternalDataValidator supplyExternalDataValidator;
    private final SupplyFactory supplyFactory;

    @Inject
    public SupplyService(SupplyDao supplyDao, NetworkParticipantServiceClient networkParticipantServiceClient, SupplyExternalDataCollector supplyExternalDataCollector, SupplyExternalDataValidator supplyExternalDataValidator, SupplyFactory supplyFactory) {
        this.supplyDao = supplyDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.supplyExternalDataCollector = supplyExternalDataCollector;
        this.supplyExternalDataValidator = supplyExternalDataValidator;
        this.supplyFactory = supplyFactory;
    }

    public List<Supply> find(Integer inttraCompanyId, YearAndWeek from, YearAndWeek to) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        return supplyDao.findSupplies(globalParticipantId, from, to);
    }

    public List<Supply> save(User user, MultiSupply multiSupply) throws ValidationException, NetworkParticipantNotFoundException {
        final MultiSupplyExternalData collectedData = supplyExternalDataCollector.collectData(user.getCompanyId(), multiSupply);
        supplyExternalDataValidator.validate(multiSupply, collectedData);

        final List<Supply> supplies = supplyFactory.createSupplies(user, multiSupply, collectedData);
        return supplyDao.saveAll(supplies);
    }

    public Supply update(Supply changedSupply) {
        Supply supply = supplyDao.findOne(changedSupply.getUniqueId());
        supply.setTeuQuantity(changedSupply.getTeuQuantity());
        return supplyDao.save(supply);
    }
}
