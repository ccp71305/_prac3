package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableSet;
import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.redshift.model.ReferenceType;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POD_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POL_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CARRIER_SCAC_IS_INVALID;
import static java.util.stream.Collectors.toList;

@Slf4j
public class SupplyMatcher {

    private final CarrierServiceServiceClient carrierServiceClient;
    private final SupplyService supplyService;
    private final GeographyClient geographyClient;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final SupplyMatchPrioritizer supplyMatchPrioritizer;

    @Inject
    public SupplyMatcher(CarrierServiceServiceClient carrierServiceClient,
                         SupplyService supplyService,
                         GeographyClient geographyClient,
                         NetworkParticipantServiceClient networkParticipantServiceClient,
                         SupplyMatchPrioritizer supplyMatchPrioritizer) {

        this.carrierServiceClient = carrierServiceClient;
        this.supplyService = supplyService;
        this.geographyClient = geographyClient;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.supplyMatchPrioritizer = supplyMatchPrioritizer;
    }

    public SupplyMatchPredicate getMatchPredicate(BookingNotice bookingNotice) {
        String portOfLoadUNLoc = bookingNotice.getFirstMainCarriage().getPortOfLoadUNLoc();
        String portOfDischargeUNLoc = bookingNotice.getLastMainCarriage().getPortOfDischargeUNLoc();

        Integer carrierParticipantId = getCarrierId(bookingNotice);

        int portOfLoadLocationId = getPortOfLoadLocationId(portOfLoadUNLoc);
        List<Integer> portsOfEquivalenceLoad = getPortsOfEquivalence(portOfLoadLocationId);

        int portOfDischargeLocationId = getPortOfDischargeLocationId(portOfDischargeUNLoc);

        String contractNumber = getContractNumber(bookingNotice);

        List<CarrierService> availableServices = getCarrierServices(carrierParticipantId, portOfLoadLocationId, portOfDischargeLocationId);

        YearAndWeek yearAndWeek = new YearAndWeek(bookingNotice.getFirstMainCarriage().getEstimatedDepartureDateTimeUTC());

        return SupplyMatchPredicate.builder()
                .carrierParticipantId(carrierParticipantId)
                .portOfLoadId(portOfLoadLocationId)
                .portOfLoadEquivalence(portsOfEquivalenceLoad)
                .portOfDischargeId(portOfDischargeLocationId)
                .contractNumber(contractNumber)
                .carrierServices(availableServices)
                .yearAndWeek(yearAndWeek)
                .build();
    }

    public Optional<Supply> findSupply(TenantContext tenantContext, BookingNotice bookingNotice, SupplyMatchPredicate supplyMatchPredicate) {

        final Set<Integer> loadPorts = ImmutableSet.<Integer>builder()
                .add(supplyMatchPredicate.getPortOfLoadId())
                .addAll(supplyMatchPredicate.getPortOfLoadEquivalence())
                .build();

        String contractNumber = supplyMatchPredicate.getContractNumber();

        Set<Integer> availableServices = supplyMatchPredicate.getCarrierServices().stream()
                .map(CarrierService::getId)
                .collect(Collectors.toSet());

        log.info("Supply Matching by Request Params -> FFRef : {} -> {}",
                bookingNotice.getFreightForwarderReference(),
                "predicate: " + supplyMatchPredicate);

        List<Supply> weekSupplies = supplyService.findRange(tenantContext,
                supplyMatchPredicate.getYearAndWeek(),
                supplyMatchPredicate.getYearAndWeek());
        List<Supply> supplies = filterSupplies(weekSupplies, supplyMatchPredicate.getCarrierParticipantId(), bookingNotice.getFreightForwarderReference(),
                contractNumber, availableServices, loadPorts);

        log.info("Count of supplies for match  -> FFRef : {} -> {}", supplies.size(), bookingNotice.getFreightForwarderReference());

        return supplyMatchPrioritizer.getBestMatch(supplies, bookingNotice);
    }

    private List<CarrierService> getCarrierServices(Integer bookingCarrierId, int portOfLoadLocationId, int portOfDischargeLocationId) {
        return carrierServiceClient
                .findServicesBy(bookingCarrierId, portOfLoadLocationId, portOfDischargeLocationId);
    }

    private String getContractNumber(BookingNotice bookingNotice) {
        Reference reference = bookingNotice.getReferences().stream()
                .filter(ref -> ReferenceType.CarrierContractNumber.getCode().equals(ref.getType()))
                .findAny()
                .orElseThrow(() -> new UnableToMatchSupplyException(String.format("Reference '%s' is required",
                        ReferenceType.CarrierContractNumber.getCode())));

        return reference.getValue();
    }

    private List<Supply> filterSupplies(List<Supply> supplies, Integer bookingCarrierId, String fFReferenceNumber,
                                        String contractNumber, Set<Integer> serviceIds, Set<Integer> portOfLoadIds) {
        return supplies.stream().filter(supply -> {
            SupplyDetails details = supply.getDetails();
            Integer supplyServiceId = details.getServiceId();
            Integer supplyCarrierId = details.getCarrierParticipantId();

            if (supply.getDetails().getSupplyBy() == SupplyBy.PORT &&
                    !portOfLoadIds.contains(supply.getPort().getLocationId())) {
                return false;
            }

            return serviceIds.contains(supplyServiceId) &&
                    bookingCarrierId.equals(supplyCarrierId) &&
                    contractNumber.equals(details.getContractNumber()) &&
                    !supplyContainsBooking(supply, fFReferenceNumber);
        }).collect(toList());
    }

    private boolean supplyContainsBooking(Supply supply, String fFReferenceNumber) {
        final List<SupplyBooking> bookings = supply.getBookings();
        return bookings != null && bookings.stream()
                .anyMatch(booking -> Objects.equals(booking.getFFReferenceNumber(), fFReferenceNumber));
    }

    private int getPortOfDischargeLocationId(String portOfDischargeUNLoc) {
        return geographyClient
                .getByUnlocCode(portOfDischargeUNLoc)
                .orElseThrow(() -> new UnableToMatchSupplyException(String.format(CANT_FIND_POD_BY_UNLOCODE, portOfDischargeUNLoc)))
                .getLocationId();
    }

    private int getPortOfLoadLocationId(String portOfLoadUNLoc) {
        return geographyClient
                .getByUnlocCode(portOfLoadUNLoc)
                .orElseThrow(() -> new UnableToMatchSupplyException(String.format(CANT_FIND_POL_BY_UNLOCODE, portOfLoadUNLoc)))
                .getLocationId();
    }

    private List<Integer> getPortsOfEquivalence(int locationId) {
        Optional<Geography> geographyById = geographyClient.getGeographyById(locationId);
        if (geographyById.isPresent()) {
            Geography geography = geographyById.get();
            List<Geography> portsOfEquivalence = geography.getPortsOfEquivalence();
            if (portsOfEquivalence != null && !portsOfEquivalence.isEmpty()) {
                return portsOfEquivalence.stream()
                        .map(Geography::getLocationId)
                        .distinct().sorted()
                        .collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    private Integer getCarrierId(BookingNotice bookingNotice) {
        String carrierScac = bookingNotice.getCarrier().getScac();

        return networkParticipantServiceClient
                .findNetworkParticipantByScac(carrierScac)
                .orElseThrow(() -> new UnableToMatchSupplyException(String.format(CARRIER_SCAC_IS_INVALID, carrierScac)))
                .getId();
    }
}
