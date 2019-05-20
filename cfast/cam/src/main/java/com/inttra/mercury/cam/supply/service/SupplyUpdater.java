package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.exceptions.CannotEditSupplyException;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import com.inttra.mercury.cam.supply.specifications.ValidQuantityUpdateSpecification;

import java.util.Optional;

@Singleton
public final class SupplyUpdater {
    private static final String NOT_FOUND_ERROR = "Supply not found";

    private final SupplyDao supplyDao;
    private final SupplyOutboundEnricher supplyOutboundEnricher;
    private final AuditFactory auditFactory;

    @Inject
    public SupplyUpdater(SupplyDao supplyDao,
                         SupplyOutboundEnricher supplyOutboundEnricher,
                         AuditFactory auditFactory) {
        this.supplyDao = supplyDao;
        this.supplyOutboundEnricher = supplyOutboundEnricher;
        this.auditFactory = auditFactory;
    }

    public Supply update(TenantContext tenantContext, Supply supply) {
        Optional<Supply> existingSupplyOrEmpty = supplyDao
                .findOne(supply.getUniqueId())
                .filter(tenantContext);
        Supply existingSupply = existingSupplyOrEmpty.orElseThrow(() -> new CannotEditSupplyException(NOT_FOUND_ERROR));

        updateExistingSupply(tenantContext, supply, existingSupply);

        Supply savedSupply = supplyDao.save(existingSupply);

        supplyOutboundEnricher.enrich(savedSupply);
        return savedSupply;
    }

    private void updateExistingSupply(TenantContext tenantContext, Supply supply, Supply existingSupply) {
        validateNewQuantity(supply, existingSupply);
        existingSupply.setTeuQuantity(supply.getTeuQuantity());
        if (supply.getDetails() != null) {
            existingSupply.getDetails().setComments(supply.getDetails().getComments());
        }
        existingSupply.setVersion(supply.getVersion());
        auditFactory.populate(tenantContext, existingSupply);
    }

    private void validateNewQuantity(Supply supply, Supply existingSupply) {
        if (new ValidQuantityUpdateSpecification().isInvalid(supply, existingSupply)) {
            throw new CannotEditSupplyException(ValidQuantityUpdateSpecification.INVALID_QUANTITY_ERROR);
        }
    }
}
