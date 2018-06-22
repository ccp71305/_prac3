package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.allocation.model.RichAllocationToAllocationDetailsMapper;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.allocation.search.PortOfDischargePredicate;
import com.inttra.mercury.cam.allocation.search.PortOfLoadPredicate;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.IdFactory;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static java.util.Collections.singletonList;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

@Singleton
@Slf4j
public class AllocationService implements BookingEventHandler {

    private final ForecastService forecastService;
    private final ContractService contractService;
    private final ForecastToRichAllocationsMapper forecastToRichAllocationsMapper;
    private final RichAllocationToAllocationDetailsMapper richAllocationToAllocationDetailsMapper;
    private final AuditService auditService;
    private final AuditFactory auditFactory;
    private final AllocationDao allocationDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final IdFactory idFactory;

    @Inject
    public AllocationService(ForecastService forecastService,
                             ContractService contractService, ForecastToRichAllocationsMapper forecastToRichAllocationsMapper,
                             RichAllocationToAllocationDetailsMapper richAllocationToAllocationDetailsMapper,
                             AuditService auditService,
                             AuditFactory auditFactory,
                             AllocationDao allocationDao,
                             NetworkParticipantServiceClient networkParticipantServiceClient,
                             IdFactory idFactory) {
        this.forecastService = forecastService;
        this.contractService = contractService;
        this.forecastToRichAllocationsMapper = forecastToRichAllocationsMapper;
        this.richAllocationToAllocationDetailsMapper = richAllocationToAllocationDetailsMapper;
        this.auditService = auditService;
        this.auditFactory = auditFactory;
        this.allocationDao = allocationDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.idFactory = idFactory;
    }

    public List<Allocation> deleteAllocation(TenantContext tenantContext, Forecast forecast, Supply supply) {
        final Optional<Allocation> existingAllocationOptional = forecast.getAllocations().stream()
                .filter(allocation -> Objects.equals(allocation.getForecastId(), forecast.getUniqueId())
                        && Objects.equals(allocation.getSupplyId(), supply.getUniqueId()))
                .findFirst();

        final Set<Allocation> relatedAllocations = Stream.of(forecast.getAllocations(), supply.getAllocations())
                .flatMap(Collection::stream)
                .collect(toSet());

        existingAllocationOptional.ifPresent(existingAllocation -> {
            contractService.onAllocationRemoved(tenantContext, supply.getDetails().getContractId(), existingAllocation);
            allocationDao.delete(existingAllocation);
            relatedAllocations.removeIf(allocation -> Objects.equals(allocation, existingAllocation));
        });

        return new ArrayList<>(relatedAllocations);
    }

    public List<Allocation> allocateTeu(TenantContext tenantContext, Forecast forecast, Supply supply, int quantity) {
        final Optional<Allocation> existingAllocation = forecast.getAllocations().stream()
                .filter(allocation -> Objects.equals(allocation.getForecastId(), forecast.getUniqueId())
                        && Objects.equals(allocation.getSupplyId(), supply.getUniqueId()))
                .findFirst();

        Allocation allocation = existingAllocation.orElse(
                Allocation.builder()
                        .allocationId(idFactory.get())
                        .forecastId(forecast.getUniqueId())
                        .supplyId(supply.getUniqueId())
                        .globalParticipantId(forecast.getGlobalParticipantId())
                        .yearAndWeek(forecast.getYearAndWeek())
                        .build()
        );
        allocation.setQuantity(quantity);
        auditFactory.populate(tenantContext, allocation);

        allocationDao.save(allocation);

        return Stream.of(forecast.getAllocations(), supply.getAllocations(), singletonList(allocation))
                .flatMap(Collection::stream)
                .distinct()
                .collect(toList());
    }

    public List<RichAllocation> findRichAllocations(final String ffRef, final AllocationSearchCriteria searchCriteria) {
        List<Forecast> forecasts = forecastService.findAllocated(searchCriteria.getGlobalParticipantId(),
                searchCriteria.getSailDate(), searchCriteria.getSailDate());

        List<Forecast> filteredForecasts = filterByForecastParameters(searchCriteria, forecasts);
        log.info("Forecasts filtered based on forecast params -> FFRef : {} -> {}", filteredForecasts.size(), ffRef);

        List<RichAllocation> richAllocations = filteredForecasts.stream()
                .flatMap(forecastToRichAllocationsMapper).collect(toList());

        List<RichAllocation> filteredRichAllocations = filterBySupplyParameters(searchCriteria, richAllocations);
        log.info("Allocations filtered based on supply params  -> FFRef : {} -> {}", filteredRichAllocations.size(), ffRef);

        List<RichAllocation> allocations = filterByPortOfLoad(searchCriteria, filteredRichAllocations);
        log.info("Allocations filtered based on forecast pol -> FFRef : {} -> {}", allocations.size(), ffRef);

        return allocations;
    }

    public List<Allocation> findAllocations(final String ffRef, final AllocationSearchCriteria searchCriteria) {
        return findRichAllocations(ffRef, searchCriteria).stream()
                .map(RichAllocation::getAllocation)
                .collect(toList());
    }

    private List<RichAllocation> filterBySupplyParameters(final AllocationSearchCriteria searchCriteria,
                                                          final List<RichAllocation> richAllocations) {
        return richAllocations.stream()
                .filter(allocation -> searchCriteria.getCarrierParticipantId().equals(allocation.getSupply().getDetails().getCarrierParticipantId()))
                .filter(allocation -> searchCriteria.getContractNumber().equalsIgnoreCase(allocation.getSupply().getDetails().getContractNumber()))
                .collect(toList());
    }

    private List<RichAllocation> filterByPortOfLoad(AllocationSearchCriteria searchCriteria, List<RichAllocation> richAllocations) {
        return richAllocations.stream()
                .filter(new PortOfLoadPredicate(searchCriteria.getPortOfLoadLocationCodes(), false))
                .collect(toList());
    }

    private List<Forecast> filterByForecastParameters(AllocationSearchCriteria searchCriteria, List<Forecast> forecasts) {
        return forecasts.stream()
                .filter(forecast -> filterByParties(searchCriteria, forecast))
                .filter(new PortOfDischargePredicate(searchCriteria.getPortOfDischargeLocationCodes(), false))
                .collect(toList());
    }

    private boolean filterByParties(AllocationSearchCriteria searchCriteria, Forecast forecast) {
        String consigneeKey = searchCriteria.getConsignee();
        String consignorKey = searchCriteria.getConsignor();
        String forecastCustomerKey = forecast.getDetails().getCustomerKey();

        return (consigneeKey != null && consigneeKey.equals(forecastCustomerKey) ||
                (consignorKey != null && consignorKey.equals(forecastCustomerKey)));
    }

    public List<AllocationDetails> getAllocationDetails(InttraPrincipal user, YearAndWeek yearAndWeekFrom, YearAndWeek yearAndWeekTo) {
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        List<Forecast> forecasts = forecastService.findAllocated(globalParticipantId, yearAndWeekFrom, yearAndWeekTo);

        return forecasts.stream()
                .flatMap(forecastToRichAllocationsMapper)
                .map(richAllocationToAllocationDetailsMapper)
                .collect(toList());
    }

    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        final Optional<Allocation> optionalAllocation = allocationDao.findOne(allocationMatched.getForecastId(),
                Allocation.getSortKey(allocationMatched.getSupplyId()))
                .filter(allocation -> allocationMatched.getGlobalParticipantId() == allocation.getGlobalParticipantId());

        if (optionalAllocation.isPresent()) {
            Allocation allocation = optionalAllocation.get();
            AllocationBooking allocationBooking = AllocationBooking.builder()
                    .matchId(allocationMatched.getUniqueMatchId())
                    .allocationId(allocation.getAllocationId())
                    .bookingRequestId(allocationMatched.getParentBookingRequestId())
                    .fFReferenceNumber(allocationMatched.getFreightForwarderReference())
                    .build();

            if (allocation.getBookings() == null) {
                allocation.setBookings(new ArrayList<>());
            }

            List<AllocationBooking> bookings = allocation.getBookings();
            bookings.removeIf(oldBooking -> allocationBooking.getMatchId().equals(oldBooking.getMatchId()));
            bookings.add(allocationBooking);

            auditService.fillAuditInfo(allocation);
            allocationDao.save(allocation);
        }
    }

    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        final Optional<Allocation> optionalAllocation = allocationDao.findOne(allocationMatchConfirmed.getForecastId(),
                Allocation.getSortKey(allocationMatchConfirmed.getSupplyId()))
                .filter(allocation -> allocationMatchConfirmed.getGlobalParticipantId() == allocation.getGlobalParticipantId());

        if (optionalAllocation.isPresent()) {
            Allocation allocation = optionalAllocation.get();
            AllocationBooking allocationBooking = AllocationBooking.builder()
                    .matchId(allocationMatchConfirmed.getUniqueMatchId())
                    .allocationId(allocation.getAllocationId())
                    .bookingRequestId(allocationMatchConfirmed.getParentBookingRequestId())
                    .bookedTeu(allocationMatchConfirmed.getBookedTeuQuantity())
                    .fFReferenceNumber(allocationMatchConfirmed.getFreightForwarderReference())
                    .build();

            if (allocation.getBookings() == null) {
                allocation.setBookings(new ArrayList<>());
            }

            List<AllocationBooking> bookings = allocation.getBookings();
            bookings.removeIf(oldBooking -> allocationBooking.getMatchId().equals(oldBooking.getMatchId()));
            bookings.add(allocationBooking);

            auditService.fillAuditInfo(allocation);
            allocationDao.save(allocation);
        }
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        final Optional<Allocation> optionalAllocation = allocationDao.findOne(allocationMatchReleased.getForecastId(),
                Allocation.getSortKey(allocationMatchReleased.getSupplyId()))
                .filter(allocation -> allocationMatchReleased.getGlobalParticipantId() == allocation.getGlobalParticipantId());

        if (optionalAllocation.isPresent()) {
            Allocation allocation = optionalAllocation.get();
            if (allocation.getBookings() != null) {
                allocation.getBookings().removeIf(releasedBooking -> allocationMatchReleased.getUniqueMatchId().equals(releasedBooking.getMatchId()));
            }
            allocationDao.save(allocation);
        }
    }
}
