package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Optional;
import java.util.Comparator;
import java.util.stream.Collectors;

@Singleton
public class SupplyService {
    private final SupplyDao supplyDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final SupplyExternalDataCollector supplyExternalDataCollector;
    private final SupplyExternalDataValidator supplyExternalDataValidator;
    private final SupplyFactory supplyFactory;
    private final AuditService auditService;

    @Inject
    public SupplyService(SupplyDao supplyDao,
                         NetworkParticipantServiceClient networkParticipantServiceClient,
                         SupplyExternalDataCollector supplyExternalDataCollector,
                         SupplyExternalDataValidator supplyExternalDataValidator,
                         SupplyFactory supplyFactory,
                         AuditService auditService) {

        this.supplyDao = supplyDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.supplyExternalDataCollector = supplyExternalDataCollector;
        this.supplyExternalDataValidator = supplyExternalDataValidator;
        this.supplyFactory = supplyFactory;
        this.auditService = auditService;
    }

    public Optional<Supply> findOne(Integer inttraCompanyId, String supplyId) {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        return supplyDao.findOne(supplyId).filter(s -> s.getGlobalParticipantId() == globalParticipantId);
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

    public Supply save(User user, Supply supply) {
        return supplyDao.save(supply);
    }

    public Supply update(String supplyId, Supply changedSupply, User user) throws CannotEditSupplyException {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyId);
        if (supplyOptional.isPresent()) {
            Supply supply = supplyOptional.get();
            supply.setTeuQuantity(changedSupply.getTeuQuantity());
            supply.setAudit(auditService.generateAudit(supply, user));

            return supplyDao.save(supply);
        }
        throw new CannotEditSupplyException("Supply not found");
    }

    public void delete(String supplyId) {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyId);
        Supply supply = supplyOptional.orElseThrow(() -> new CannotDeleteSupplyException("Supply not found"));

        if (supply.getTeuAllocated() > 0) {
            throw new CannotDeleteSupplyException("Cannot delete supply that has been allocated");
        }
        supplyDao.delete(supplyId);
    }

    public MatchedSupply findMatchedSupplies(final int inttraCompanyId,
                                             final Forecast forecast)
            throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);

        final YearAndWeek yearAndWeek = YearAndWeek.valueOf(forecast.getYearAndWeek());


        final List<Supply> matchedSuppliesByWeek = supplyDao.findSupplies(globalParticipantId, yearAndWeek, yearAndWeek);
        // TODO :match by service and trade lane if port of load does not match
        return findMatchedSupplies(matchedSuppliesByWeek, forecast);
    }

    MatchedSupply findMatchedSupplies(final List<Supply> supplies,
                                      final Forecast forecast) {
        final Seaport portOfLoad = forecast.getDetails().getPortOfLoad();
        final List<AllocationPreference> allocationPreferences = forecast.getDetails().getAllocationPreferences();

        final List<Supply> matchedSuppliesByPortOfLoad = supplies.stream()
                .filter(s -> s.getPort() != null && s.getPort().getLocationId() == portOfLoad.getLocationId())
                .collect(Collectors.toList());
        final List<List<Supply>> matchedSuppliesByAllocationPreferences = allocationPreferences.stream()
                .map(allocationPreference -> {
                    final List<Supply> matchedSupplies = filterByAllocationPreference(allocationPreference, matchedSuppliesByPortOfLoad);

                    // Remove supplies already matched so that no duplicate supplies for next allocation preference
                    matchedSuppliesByPortOfLoad.removeAll(matchedSupplies);
                    return matchedSupplies;
                }).collect(Collectors.toList());

        return MatchedSupply.builder()
                .allocationPreferenceMatches(matchedSuppliesByAllocationPreferences)
                .build();
    }

    private List<Supply> filterByAllocationPreference(AllocationPreference allocationPreference, List<Supply> supplies) {
        final RateType rateType = allocationPreference.getRateType();
        final Integer carrierParticipantId = allocationPreference.getCarrierParticipantId();
        final String contractId = allocationPreference.getContractId();
        final Integer serviceId = allocationPreference.getServiceId();

        return supplies.stream()
                .filter(s -> rateType == s.getRateType())
                .filter(s -> carrierParticipantId == null || carrierParticipantId.equals(s.getDetails().getCarrierParticipantId()))
                .filter(s -> contractId == null || contractId.equals(s.getDetails().getContractId()))
                .filter(s -> serviceId == null || serviceId.equals(s.getDetails().getServiceId()))
                .sorted(Comparator.comparingInt(Supply::getTeuQuantity).reversed())
                .collect(Collectors.toList());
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
