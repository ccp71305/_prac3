package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.exceptions.CannotEditSupplyException;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyHeader;
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import com.inttra.mercury.cam.supply.persistence.SupplySearcher;
import com.inttra.mercury.cam.supply.specifications.ValidQuantityUpdateSpecification;

import java.util.List;
import java.util.Optional;

@Singleton
public final class SupplySaver {
    private static final String MULTIPLE_SUPPLIES_FOUND
            = "Cannot save supply as multiple supplies with the same header and yearAndWeek have been found.";

    private final SupplyDao supplyDao;
    private final AuditFactory auditFactory;
    private final SupplySearcher supplySearcher;
    private final SupplyHeaderMapper supplyHeaderMapper;

    @Inject
    public SupplySaver(
            SupplyDao supplyDao,
            AuditFactory auditFactory,
            SupplySearcher supplySearcher,
            SupplyHeaderMapper supplyHeaderMapper) {
        this.supplyDao = supplyDao;
        this.auditFactory = auditFactory;
        this.supplySearcher = supplySearcher;
        this.supplyHeaderMapper = supplyHeaderMapper;
    }

    public Supply saveOrUpdateQuantity(TenantContext tenantContext, Supply supply) {
        SupplyHeader header = supplyHeaderMapper.toHeader(supply);
        Optional<Supply> existingForecastOrEmpty = findExistingSupply(tenantContext, supply, header);

        Supply forecastToSave = existingForecastOrEmpty
                .map(existingForecast -> updateQuantityOfExistingSupply(supply, existingForecast))
                .orElse(supply);

        auditFactory.populate(tenantContext, forecastToSave);
        return supplyDao.save(forecastToSave);
    }

    private Supply updateQuantityOfExistingSupply(Supply newSupply, Supply existingSupply) {
        validateNewQuantity(newSupply, existingSupply);
        existingSupply.setTeuQuantity(newSupply.getTeuQuantity());
        return existingSupply;
    }

    private Optional<Supply> findExistingSupply(TenantContext tenantContext, Supply newSupply, SupplyHeader header) {
        List<Supply> existingForecasts = supplySearcher.suppliesByHeaderAndWeekRange(
                tenantContext, header, newSupply.getYearAndWeek(), newSupply.getYearAndWeek());
        if (existingForecasts.size() > 1) {
            throw new RuntimeException(String.join("\n",
                    MULTIPLE_SUPPLIES_FOUND, header.toString(), Integer.toString(newSupply.getYearAndWeek())));
        }
        return existingForecasts.stream().findFirst();
    }

    private void validateNewQuantity(Supply newSupply, Supply existingSupply) {
        if (new ValidQuantityUpdateSpecification().isInvalid(newSupply, existingSupply)) {
            throw new CannotEditSupplyException(ValidQuantityUpdateSpecification.INVALID_QUANTITY_ERROR);
        }
    }
}
