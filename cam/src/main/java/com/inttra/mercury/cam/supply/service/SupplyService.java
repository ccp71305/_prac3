package com.inttra.mercury.cam.supply.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.NotFoundException;
import java.util.List;
import java.util.Optional;

@Singleton
public class SupplyService {
    private final SupplyDao supplyDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final SupplyExternalDataCollector supplyExternalDataCollector;
    private final SupplyExternalDataValidator supplyExternalDataValidator;
    private final SupplyFactory supplyFactory;
    private final AuditService auditService;
    private final ContractTrackerService contractTrackerService;
    private final Enricher<Supply> supplyOutboundEnricher;

    @Inject
    public SupplyService(SupplyDao supplyDao,
                         NetworkParticipantServiceClient networkParticipantServiceClient,
                         SupplyExternalDataCollector supplyExternalDataCollector,
                         SupplyExternalDataValidator supplyExternalDataValidator,
                         SupplyFactory supplyFactory,
                         AuditService auditService,
                         SupplyOutboundEnricher supplyOutboundEnricher,
                         ContractTrackerService contractTrackerService) {

        this.supplyDao = supplyDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.supplyExternalDataCollector = supplyExternalDataCollector;
        this.supplyExternalDataValidator = supplyExternalDataValidator;
        this.supplyFactory = supplyFactory;
        this.auditService = auditService;
        this.supplyOutboundEnricher = supplyOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
    }

    public Optional<Supply> findOne(Integer inttraCompanyId, String supplyId) {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyId)
                .filter(s -> s.getGlobalParticipantId() == globalParticipantId);
        supplyOptional.ifPresent(supplyOutboundEnricher::enrich);
        return supplyOptional;
    }

    public List<Supply> find(Integer inttraCompanyId, YearAndWeek from, YearAndWeek to) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        List<Supply> supplies = supplyDao.findSupplies(globalParticipantId, from, to);
        supplyOutboundEnricher.enrich(supplies);
        return supplies;
    }

    public List<Supply> save(User user, MultiSupply multiSupply) throws ValidationException, NetworkParticipantNotFoundException {
        final MultiSupplyExternalData collectedData = supplyExternalDataCollector.collectData(user.getCompanyId(), multiSupply);
        supplyExternalDataValidator.validate(multiSupply, collectedData);

        final List<Supply> supplies = supplyFactory.createSupplies(user, multiSupply, collectedData);
        final List<Supply> savedSupplies = supplyDao.saveAll(supplies);

        // Execute after save to wait for supplyId generated
        contractTrackerService.saveAllSupplyTrackers(savedSupplies);
        return savedSupplies;
    }

    // TODO: make more specific for allocations use only
    public Supply save(User user, Supply supply) {
        return supplyDao.save(supply);
    }

    public Supply update(String supplyId, Supply changedSupply, User user) throws CannotEditSupplyException {
        Optional<Supply> supplyOptional = findOne(user.getCompanyId(), supplyId);
        if (supplyOptional.isPresent()) {
            Supply supply = supplyOptional.get();
            validateQuantity(changedSupply, supply);
            supply.setTeuQuantity(changedSupply.getTeuQuantity());
            if (changedSupply.getDetails() != null) {
                supply.getDetails().setComments(changedSupply.getDetails().getComments());
            }
            supply.setAudit(auditService.generateAudit(supply, user));
            supply.setVersion(changedSupply.getVersion());
            Supply supplySaved = supplyDao.save(supply);
            supplyOutboundEnricher.enrich(supplySaved);
            return supplySaved;
        }
        throw new CannotEditSupplyException("Supply not found");
    }

    public void delete(String supplyId, User user) {
        Optional<Supply> supplyOptional = findOne(user.getCompanyId(), supplyId);
        Supply supply = supplyOptional.orElseThrow(NotFoundException::new);

        if (supply.getTeuAllocated() > 0) {
            throw new CannotDeleteSupplyException("Cannot delete supply that has been allocated");
        }
        supplyDao.delete(supplyId);
        contractTrackerService.deleteBySupplyId(supply.getUniqueId());
    }

    private void validateQuantity(Supply changedSupply, Supply supply) {
        if (supply.getAllocations() != null) {
            final int allocatedQuantity = supply.getAllocations().stream()
                    .mapToInt(Allocation::getQuantity).sum();
            if (changedSupply.getTeuQuantity() < allocatedQuantity) {
                throw new CannotEditSupplyException("Cannot reduce containerQuantity below total allocated containerQuantity.");
            }
        }
    }

    public static class CannotEditSupplyException extends RuntimeException {
        public CannotEditSupplyException(String message) {
            super(message);
        }
    }

    public static class CannotDeleteSupplyException extends RuntimeException {
        public CannotDeleteSupplyException(String message) {
            super(message);
        }
    }
}
