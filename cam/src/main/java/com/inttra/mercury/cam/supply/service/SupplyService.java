package com.inttra.mercury.cam.supply.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Singleton
public class SupplyService implements BookingEventHandler {
    private final SupplyDao supplyDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final SupplyExternalDataCollector supplyExternalDataCollector;
    private final SupplyExternalDataValidator supplyExternalDataValidator;
    private final SupplyFactory supplyFactory;
    private final ContractTrackerService contractTrackerService;
    private final ContractService contractService;
    private final Enricher<Supply> supplyOutboundEnricher;
    private final AuditService auditService;

    @Inject
    public SupplyService(SupplyDao supplyDao,
                         NetworkParticipantServiceClient networkParticipantServiceClient,
                         SupplyExternalDataCollector supplyExternalDataCollector,
                         SupplyExternalDataValidator supplyExternalDataValidator,
                         SupplyFactory supplyFactory,
                         SupplyOutboundEnricher supplyOutboundEnricher,
                         ContractTrackerService contractTrackerService,
                         ContractService contractService, AuditService auditService) {

        this.supplyDao = supplyDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.supplyExternalDataCollector = supplyExternalDataCollector;
        this.supplyExternalDataValidator = supplyExternalDataValidator;
        this.supplyFactory = supplyFactory;
        this.supplyOutboundEnricher = supplyOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
        this.contractService = contractService;
        this.auditService = auditService;
    }

    public Optional<Supply> findOne(TenantContext context, String supplyId) {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyId)
                .filter(s -> s.getGlobalParticipantId() == context.getGlobalParticipantId());
        supplyOptional.ifPresent(supplyOutboundEnricher::enrich);
        return supplyOptional;
    }

    /**
     * Use {@link TenantContext}
     */
    @Deprecated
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

    public List<Supply> find(Integer inttraCompanyId, YearAndWeek week) throws NetworkParticipantNotFoundException {
        return find(inttraCompanyId, week, week);
    }

    public List<Supply> save(MultiSupply multiSupply) throws ValidationException, NetworkParticipantNotFoundException {
        final MultiSupplyExternalData collectedData = supplyExternalDataCollector.collectData(multiSupply);
        supplyExternalDataValidator.validate(multiSupply, collectedData);

        final List<Supply> supplies = supplyFactory.createSupplies(multiSupply, collectedData);
        supplies.forEach(auditService::fillAuditInfo);
        final List<Supply> savedSupplies = supplyDao.saveAll(supplies);

        // Execute after save to wait for supplyId generated
        contractTrackerService.saveAllSupplyTrackers(savedSupplies);
        return savedSupplies;
    }

    // TODO: make more specific for allocations use only
    public Supply save(Supply supply) {
        auditService.fillAuditInfo(supply);
        return supplyDao.save(supply);
    }

    public Supply update(String supplyId, Supply changedSupply) throws CannotEditSupplyException {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyId);
        if (supplyOptional.isPresent()) {
            Supply supply = supplyOptional.get();
            validateQuantity(changedSupply, supply);
            supply.setTeuQuantity(changedSupply.getTeuQuantity());
            if (changedSupply.getDetails() != null) {
                supply.getDetails().setComments(changedSupply.getDetails().getComments());
            }
            supply.setVersion(changedSupply.getVersion());
            auditService.fillAuditInfo(supply);
            try {
                Supply supplySaved = supplyDao.save(supply);
                supplyOutboundEnricher.enrich(supplySaved);
                return supplySaved;
            } catch (ConditionalCheckFailedException ex) {
                throw new StaleDataException("Supply has been modified in the meantime.");
            }
        }
        throw new CannotEditSupplyException("Supply not found");
    }

    public void delete(String supplyId, User user) {
        Optional<Supply> supplyOptional = findOne(user.getCompanyId(), supplyId);
        Supply supply = supplyOptional.orElseThrow(NotFoundException::new);

        if (supply.getTeuAllocated() > 0) {
            throw new CannotDeleteSupplyException("Cannot delete supply that has been allocated");
        }
        removeBookingsFromContract(supply);
        supplyDao.delete(supplyId);
        contractTrackerService.deleteBySupplyId(supply.getUniqueId());
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyMatched.getSupplyId())
                .filter(supplyMatched.getTenantContext());
        if (supplyOptional.isPresent()) {
            Supply supply = supplyOptional.get();
            if (supply.getBookings() == null) {
                supply.setBookings(new ArrayList<>());
            }
            List<SupplyBooking> bookings = supply.getBookings();
            SupplyBooking supplyBooking = SupplyBooking.builder()
                    .bookingRequestId(supplyMatched.getParentBookingRequestId())
                    .supplyId(supplyMatched.getSupplyId())
                    .fFReferenceNumber(supplyMatched.getFreightForwarderReference())
                    .build();
            bookings.removeIf(bookingToRemove -> Objects.equals(supplyBooking.getBookingRequestId(), bookingToRemove.getBookingRequestId()));
            bookings.add(supplyBooking);
            supplyDao.save(supply);
        }
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyMatchConfirmed.getSupplyId())
                .filter(supplyMatchConfirmed.getTenantContext());
        if (supplyOptional.isPresent()) {
            Supply supply = supplyOptional.get();
            if (supply.getBookings() == null) {
                supply.setBookings(new ArrayList<>());
            }
            List<SupplyBooking> bookings = supply.getBookings();
            SupplyBooking supplyBooking = SupplyBooking.builder()
                    .bookingRequestId(supplyMatchConfirmed.getParentBookingRequestId())
                    .supplyId(supplyMatchConfirmed.getSupplyId())
                    .fFReferenceNumber(supplyMatchConfirmed.getFreightForwarderReference())
                    .bookedTeu(supplyMatchConfirmed.getBookedTeuQuantity())
                    .build();
            bookings.removeIf(bookingToRemove -> Objects.equals(supplyBooking.getBookingRequestId(), bookingToRemove.getBookingRequestId()));
            bookings.add(supplyBooking);
            supplyDao.save(supply);
        }
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyMatchReleased.getSupplyId())
                .filter(supplyMatchReleased.getTenantContext());
        if (supplyOptional.isPresent()) {
            Supply supply = supplyOptional.get();
            List<SupplyBooking> bookings = supply.getBookings();
            if (bookings != null) {
                bookings.removeIf(bookingToRemove ->
                        Objects.equals(supplyMatchReleased.getParentBookingRequestId(), bookingToRemove.getBookingRequestId()));
                supplyDao.save(supply);
            }
        }
    }

    private void removeBookingsFromContract(Supply supply) {
        if (supply.getBookings() != null) {
            supply.getBookings().forEach(booking -> {
                booking.setBookedTeu(AllocationService.TERMINATING_INDICATOR);
                contractService.updateContracts(supply.getDetails().getContractId(), booking);
            });
        }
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
