package com.inttra.mercury.cam.contract.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.contract.exceptions.AccountIsNotFoundException;
import com.inttra.mercury.cam.contract.exceptions.CannotAddContractException;
import com.inttra.mercury.cam.contract.exceptions.CannotEditContractException;
import com.inttra.mercury.cam.contract.exceptions.CarrierIsNotConnectedException;
import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.contract.exceptions.ContractAssociationExistsException;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.validator.ConnectionType;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.cam.allocation.service.AllocationService.TERMINATING_INDICATOR;
import static java.util.Collections.singletonList;
import static java.util.stream.Collectors.toList;

@Singleton
@Slf4j
public class ContractService implements BookingEventHandler {
    private final ContractDao contractDao;
    private final AuditService auditService;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ContractTrackerService contractTrackerService;
    private final CustomerService customerService;
    private final ContractsSortComparator sortingComparator;

    @Inject
    public ContractService(final ContractDao contractDao,
                           final AuditService auditService,
                           final NetworkParticipantServiceClient networkParticipantServiceClient,
                           final ContractTrackerService contractTrackerService,
                           final CustomerService customerService,
                           final ContractsSortComparator sortingComparator) {
        this.contractDao = contractDao;
        this.auditService = auditService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.contractTrackerService = contractTrackerService;
        this.customerService = customerService;
        this.sortingComparator = sortingComparator;
    }

    public Contract saveContract(final Contract contract,
                                 final User user) throws NetworkParticipantNotFoundException, ContractAlreadyExistsException {

        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        contract.setGlobalParticipantId(globalParticipantId);
        final String uniqueId = contract.constructPrimaryKey();
        contract.setUniqueId(uniqueId);
        auditService.fillAuditInfo(contract);

        setUpCarrier(contract, globalParticipantId, contract.getCarrierParticipantId());
        setUpAccounts(contract.getCommitments());
        setUpMqc(contract);

        if (contractDao.findOne(uniqueId).isPresent()) {
            throw new ContractAlreadyExistsException(uniqueId);
        }
        return contractDao.save(contract);
    }

    public Contract updateContract(final Contract contract,
                                   final User user) throws NetworkParticipantNotFoundException, CannotEditContractException {
        final Optional<Contract> contractOptional = contractDao.findOne(contract.getUniqueId());
        Contract existingContract = contractOptional
                .orElseThrow(() -> new CannotEditContractException("Cannot find contract with id:" + contract.getUniqueId()));

        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        if (existingContract.getGlobalParticipantId() != globalParticipantId) {
            throw new CannotEditContractException("The contract belongs to another tenant.");
        }

        existingContract.setCommitments(contract.getCommitments());
        existingContract.setMqcType(contract.getMqcType());
        existingContract.setContractLevelMqcs(contract.getContractLevelMqcs());
        existingContract.setComments(contract.getComments());
        existingContract.setVersion(contract.getVersion());
        existingContract.setAudit(auditService.generateAudit(existingContract));

        setUpCarrier(existingContract, globalParticipantId, contract.getCarrierParticipantId());
        setUpAccounts(existingContract.getCommitments());
        setUpMqc(existingContract);

        try {
            return contractDao.save(existingContract);
        } catch (ConditionalCheckFailedException ex) {
            throw new StaleDataException("Contract has been modified in the meantime.");
        }
    }

    public void deleteContract(final String contractNumber,
                               final LocalDate effectiveFrom,
                               final LocalDate effectiveUntil,
                               final Integer inttraCompanyId) throws NetworkParticipantNotFoundException, ContractAssociationExistsException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        final String contractId = createContractId(contractNumber, effectiveFrom, effectiveUntil, globalParticipantId);
        if (contractTrackerService.isContractUsed(contractId)) {
            throw new ContractAssociationExistsException(contractId);
        }
        contractDao.delete(contractId);
    }

    public List<Contract> getAllContracts(final Integer inttraCompanyId, final boolean fetchAssociation) {
        final Integer globalParticipantId;
        try {
            globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        } catch (NetworkParticipantNotFoundException networkParticipantNotFound) {
            return Collections.emptyList();
        }
        List<Contract> contracts = contractDao.findByGlobalParticipantId(globalParticipantId);
        if (fetchAssociation) {
            contracts.forEach(contract -> contract.setAssociationExists(contractTrackerService.isContractUsed(contract.getUniqueId())));
        }
        contracts.sort(sortingComparator);
        return contracts;
    }

    public Optional<Contract> getContractById(final String contractNumber,
                                              final LocalDate effectiveFrom,
                                              final LocalDate effectiveUntil,
                                              final Integer inttraCompanyId) {
        final Integer globalParticipantId;
        try {
            globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        } catch (NetworkParticipantNotFoundException networkParticipantNotFound) {
            return Optional.empty();
        }
        final String contractId = createContractId(contractNumber, effectiveFrom, effectiveUntil, globalParticipantId);
        return contractDao.findOne(contractId);
    }

    public List<Contract> getContractsByIds(final List<String> contractIds) {
        return contractDao.findByIds(contractIds);
    }

    public List<Contract> saveAll(final List<Contract> contracts) {
        contracts.forEach(auditService::fillAuditInfo);
        return contractDao.saveAll(contracts);
    }

    private void setUpAccounts(List<Commitment> commitments) {
        commitments.stream()
                .filter(commitment -> commitment.getRateType().equals(RateType.NAC))
                .forEach(commitment -> {
                    List<Account> accounts = commitment.getAccounts();

                    List<String> keys = accounts.stream()
                            .map(Account::getKey)
                            .collect(toList());

                    List<Customer> customers = customerService.getByKeys(keys);

                    accounts.forEach(account -> {
                        Customer customer = customers.stream()
                                .filter(c -> c.getCustomerKey().equals(account.getKey()))
                                .findFirst()
                                .orElseThrow(() -> new AccountIsNotFoundException(account.getKey()));
                        account.setName(customer.getName());
                    });
                });
    }

    private void setUpCarrier(Contract contract, Integer globalParticipantId, Integer carrierParticipantId) {
        Map<Integer, Boolean> connectedCarriers = networkParticipantServiceClient.verifyConnectionBetweenParticipants(globalParticipantId, ConnectionType.CARRIER.getType(), Collections.singletonList(carrierParticipantId));
        Boolean isCarrierConnected = connectedCarriers.getOrDefault(carrierParticipantId, false);

        if (!isCarrierConnected) {
            throw new CarrierIsNotConnectedException(carrierParticipantId);
        }
        NetworkParticipant carrierNetworkParticipant = networkParticipantServiceClient.getNetworkParticipantById(carrierParticipantId)
                .orElseThrow(() -> new CannotAddContractException("Cannot find carrier: " + carrierParticipantId));

        contract.setCarrierName(carrierNetworkParticipant.getName());
    }

    private void setUpMqc(Contract contract) {
        if (contract.getMqcType() == MqcType.CONTRACT) {
            contract.getCommitments().forEach(commitment -> commitment.setMqcsInTEUs(null));
        } else if (contract.getMqcType() == MqcType.TERM) {
            int totalMqc = contract.getCommitments().stream()
                    .mapToInt(Commitment::getMqcsInTEUs)
                    .sum();
            contract.setContractLevelMqcs(totalMqc);
        }
    }

    private String createContractId(final String contractNumber,
                                    final LocalDate effectiveFrom,
                                    final LocalDate effectiveUntil,
                                    final int globalParticipantId) {
        final Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .globalParticipantId(globalParticipantId)
                .build();

        return contract.constructPrimaryKey();
    }

    public void onAllocationRemoved(TenantContext tenantContext, String contractId, AllocationBooking booking) {
        final Optional<Contract> contractOptional = contractDao.findOne(contractId).filter(tenantContext);
        contractOptional.ifPresent(contract -> {
            if (contract.getBookings() != null) {
                contract.getBookings().removeIf(allocationBooking ->
                        Objects.equals(allocationBooking, booking));

                contractDao.save(contract);
            }
        });
    }

    public void onSupplyRemoved(TenantContext tenantContext, String contractId, SupplyBooking booking) {
        final Optional<Contract> contractOptional = contractDao.findOne(contractId).filter(tenantContext);
        contractOptional.ifPresent(contract -> {
            if (contract.getSupplyBookings() != null) {
                contract.getSupplyBookings().removeIf(supplyBooking ->
                        Objects.equals(supplyBooking.getSupplyId(), booking.getSupplyId()));

                contractDao.save(contract);
            }
        });
    }

    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        final Optional<Contract> contractOptional = contractDao.findOne(allocationMatchConfirmed.getContractId())
                .filter(allocationMatchConfirmed.getTenantContext());
        if (contractOptional.isPresent()) {
            final Contract contract = contractOptional.get();

            final AllocationBooking allocationBooking = AllocationBooking.builder()
                    .matchId(allocationMatchConfirmed.getUniqueMatchId())
                    .allocationId(allocationMatchConfirmed.getAllocationId())
                    .bookingRequestId(allocationMatchConfirmed.getParentBookingRequestId())
                    .bookedTeu(allocationMatchConfirmed.getBookedTeuQuantity())
                    .fFReferenceNumber(allocationMatchConfirmed.getFreightForwarderReference())
                    .build();

            if (contract.getBookings() == null) {
                contract.setBookings(new ArrayList<>());
            }

            List<AllocationBooking> bookings = contract.getBookings();
            bookings.removeIf(oldBooking -> allocationBooking.getMatchId().equals(oldBooking.getMatchId()));
            bookings.add(allocationBooking);

            auditService.fillAuditInfo(contract);
            contractDao.save(contract);
        }
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        final Optional<Contract> contractOptional = contractDao.findOne(allocationMatchReleased.getContractId())
                .filter(allocationMatchReleased.getTenantContext());
        if (contractOptional.isPresent()) {
            final Contract contract = contractOptional.get();

            if (contract.getBookings() != null) {
                contract.getBookings().removeIf(oldBooking -> allocationMatchReleased.getUniqueMatchId().equals(oldBooking.getMatchId()));
                auditService.fillAuditInfo(contract);
                contractDao.save(contract);
            }
        }
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        final Optional<Contract> contractOptional = contractDao.findOne(supplyMatchConfirmed.getContractId())
                .filter(supplyMatchConfirmed.getTenantContext());
        if (contractOptional.isPresent()) {
            final Contract contract = contractOptional.get();

            final SupplyBooking supplyBooking = SupplyBooking.builder()
                    .supplyId(supplyMatchConfirmed.getSupplyId())
                    .bookingRequestId(supplyMatchConfirmed.getParentBookingRequestId())
                    .bookedTeu(supplyMatchConfirmed.getBookedTeuQuantity())
                    .fFReferenceNumber(supplyMatchConfirmed.getFreightForwarderReference())
                    .build();

            if (contract.getSupplyBookings() == null) {
                contract.setSupplyBookings(new ArrayList<>());
            }

            List<SupplyBooking> supplyBookings = contract.getSupplyBookings();
            supplyBookings.removeIf(oldBooking -> supplyBooking.getBookingRequestId().equals(oldBooking.getBookingRequestId()));
            supplyBookings.add(supplyBooking);

            auditService.fillAuditInfo(contract);
            contractDao.save(contract);
        }
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        final Optional<Contract> contractOptional = contractDao.findOne(supplyMatchReleased.getContractId())
                .filter(supplyMatchReleased.getTenantContext());
        if (contractOptional.isPresent()) {
            final Contract contract = contractOptional.get();

            if (contract.getBookings() != null) {
                contract.getBookings().removeIf(oldBooking -> supplyMatchReleased.getParentBookingRequestId().equals(oldBooking.getBookingRequestId()));
                auditService.fillAuditInfo(contract);
                contractDao.save(contract);
            }
        }
    }
}
