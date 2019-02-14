package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.atlantida.helper.Result;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.exceptions.CannotDeleteSupplyException;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyHeader;
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper;
import com.inttra.mercury.cam.supply.persistence.SupplySearcher;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static java.util.stream.Collectors.joining;

@Slf4j
@Singleton
public final class SupplyByHeaderDeleter {
    private static final String DELIMITER = "|";

    private final SupplySearcher supplySearcher;
    private final SupplyHeaderMapper supplyHeaderMapper;
    private final SupplyService supplyService;

    @Inject
    public SupplyByHeaderDeleter(SupplySearcher supplySearcher,
                                 SupplyHeaderMapper supplyHeaderMapper,
                                 SupplyService supplyService) {
        this.supplyService = supplyService;
        this.supplySearcher = supplySearcher;
        this.supplyHeaderMapper = supplyHeaderMapper;
    }

    public void deleteByHeader(TenantContext tenantContext, Supply supply) {
        SupplyHeader header = supplyHeaderMapper.toHeader(supply);
        List<Supply> existingSupplies = findExistingSupplies(tenantContext, supply, header);

        List<Result<Void>> deletionResults = existingSupplies.stream()
                .map(existingSupply -> deleteSupply(tenantContext, existingSupply))
                .collect(Collectors.toList());

        Result<List<Void>> result = Result.collectToList(deletionResults);
        if (result.isFailure()) {
            throw new CannotDeleteSupplyException(
                    result.getErrors().stream().map(ErrorString::getErrorMessageKey).collect(joining(DELIMITER))
            );
        }
    }

    private Result<Void> deleteSupply(TenantContext tenantContext, Supply supply) {
        try {
            supplyService.delete(tenantContext, supply.getUniqueId());
            log.info("Removed supply via import: {}", supply.getUniqueId());
            return Result.success();
        } catch (Exception ex) {
            return Result.failure(wrap("Cannot delete supply with id " + supply.getUniqueId() + ": " + ex.getMessage()));
        }
    }

    private List<Supply> findExistingSupplies(TenantContext tenantContext, Supply newSupply, SupplyHeader header) {
        return supplySearcher.suppliesByHeaderAndWeekRange(
                tenantContext, header, newSupply.getYearAndWeek(), newSupply.getYearAndWeek());
    }
}
