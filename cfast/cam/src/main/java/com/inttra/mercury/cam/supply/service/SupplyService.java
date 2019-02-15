package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatchConfirmed;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatchReleased;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatched;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.service.WithEventualConsistencyRetry;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.api.SupplyFinder;
import com.inttra.mercury.cam.supply.exceptions.CannotDeleteSupplyException;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.NotFoundException;
import java.util.List;
import java.util.Optional;

@Singleton
public class SupplyService implements OnSupplyMatched, OnSupplyMatchConfirmed, OnSupplyMatchReleased, SupplyFinder {
    private final SupplyDao supplyDao;
    private final ContractTrackerService contractTrackerService;
    private final ContractService contractService;
    private final Enricher<Supply> supplyOutboundEnricher;
    private final AuditFactory auditFactory;
    private final WithEventualConsistencyRetry<Optional<Supply>> versionCheckFailedRetry = new WithEventualConsistencyRetry<>();

    @Inject
    public SupplyService(SupplyDao supplyDao,
                         SupplyOutboundEnricher supplyOutboundEnricher,
                         ContractTrackerService contractTrackerService,
                         ContractService contractService,
                         AuditFactory auditFactory) {
        this.supplyDao = supplyDao;
        this.supplyOutboundEnricher = supplyOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
        this.contractService = contractService;
        this.auditFactory = auditFactory;
    }

    @Override
    public Optional<Supply> findOne(TenantContext context, String supplyId) {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyId)
                .filter(context);
        supplyOptional.ifPresent(supplyOutboundEnricher::enrich);
        return supplyOptional;
    }

    @Override
    public List<Supply> findRange(TenantContext context, YearAndWeek from, YearAndWeek to) {
        List<Supply> supplies = supplyDao.findSupplies(context.getGlobalParticipantId(), from, to);
        supplyOutboundEnricher.enrich(supplies);
        return supplies;
    }

    public void delete(TenantContext tenantContext, String supplyId) {
        Optional<Supply> supplyOptional = findOne(tenantContext, supplyId);
        Supply supply = supplyOptional.orElseThrow(NotFoundException::new);

        if (supply.getTeuAllocated() > 0) {
            throw new CannotDeleteSupplyException("Cannot delete supply " + supplyId + " that has been allocated.");
        }
        contractService.onSupplyRemoved(tenantContext, supply.getDetails().getContractId(), supply);
        supplyDao.delete(supplyId);
        contractTrackerService.deleteBySupplyId(supply.getUniqueId());
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
        versionCheckFailedRetry.doWithRetry(() -> {
            Optional<Supply> supplyOptional = supplyDao.findOne(supplyMatched.getSupplyId())
                    .filter(supplyMatched.getTenantContext());
            if (supplyOptional.isPresent()) {
                Supply supply = supplyOptional.get();
                supply.onSupplyMatched(supplyMatched);
                auditFactory.populate(supplyMatched.getTenantContext(), supply);
                supplyDao.save(supply);
            }
            return supplyOptional;
        });
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        versionCheckFailedRetry.doWithRetry(() -> {
            Optional<Supply> supplyOptional = supplyDao.findOne(supplyMatchConfirmed.getSupplyId())
                    .filter(supplyMatchConfirmed.getTenantContext());
            if (supplyOptional.isPresent()) {
                Supply supply = supplyOptional.get();
                supply.onSupplyMatchConfirmed(supplyMatchConfirmed);
                auditFactory.populate(supplyMatchConfirmed.getTenantContext(), supply);
                supplyDao.save(supply);
            }
            return supplyOptional;
        });

    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        versionCheckFailedRetry.doWithRetry(() -> {
            Optional<Supply> supplyOptional = supplyDao.findOne(supplyMatchReleased.getSupplyId())
                    .filter(supplyMatchReleased.getTenantContext());
            if (supplyOptional.isPresent()) {
                Supply supply = supplyOptional.get();
                supply.onSupplyMatchReleased(supplyMatchReleased);
                auditFactory.populate(supplyMatchReleased.getTenantContext(), supply);
                supplyDao.save(supply);
            }
            return supplyOptional;
        });
    }
}
