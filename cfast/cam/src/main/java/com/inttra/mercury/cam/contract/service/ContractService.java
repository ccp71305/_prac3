package com.inttra.mercury.cam.contract.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.OnAllocationMatchConfirmed;
import com.inttra.mercury.cam.bookingnotice.events.OnAllocationMatchReleased;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatchConfirmed;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatchReleased;
import com.inttra.mercury.cam.contract.exceptions.AccountIsNotFoundException;
import com.inttra.mercury.cam.contract.exceptions.CannotAddContractException;
import com.inttra.mercury.cam.contract.exceptions.CannotEditContractException;
import com.inttra.mercury.cam.contract.exceptions.CarrierIsNotConnectedException;
import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.contract.exceptions.ContractAssociationExistsException;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.service.WithEventualConsistencyRetry;
import com.inttra.mercury.cam.core.service.external.ConnectionType;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerByKeysLoader;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.stream.Collectors.toList;

@Singleton
@Slf4j
public class ContractService implements OnSupplyMatchConfirmed, OnSupplyMatchReleased,
        OnAllocationMatchConfirmed, OnAllocationMatchReleased {
    private final ContractDao contractDao;
    private final AuditFactory auditFactory;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ContractTrackerService contractTrackerService;
    private final CustomerByKeysLoader customerByKeysLoader;
    private final ContractsSortComparator sortingComparator;
    private final WithEventualConsistencyRetry<Optional<Contract>> versionCheckFailedRetry = new WithEventualConsistencyRetry<>();

    @Inject
    public ContractService(final ContractDao contractDao,
                           AuditFactory auditFactory,
                           final NetworkParticipantServiceClient networkParticipantServiceClient,
                           final ContractTrackerService contractTrackerService,
                           final CustomerByKeysLoader customerByKeysLoader,
                           final ContractsSortComparator sortingComparator) {
        this.contractDao = contractDao;
        this.auditFactory = auditFactory;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.contractTrackerService = contractTrackerService;
        this.customerByKeysLoader = customerByKeysLoader;
        this.sortingComparator = sortingComparator;
    }

    public Contract saveContract(final TenantContext tenantContext,
                                 final Contract contract) throws NetworkParticipantNotFoundException, ContractAlreadyExistsException {
        checkNotNull(contract);
        contract.setGlobalParticipantId(tenantContext.getGlobalParticipantId());
        final String uniqueId = contract.constructPrimaryKey();
        contract.setUniqueId(uniqueId);

        contract.setAudit(null); // this is a new Contract, so it should have a new audit trail.
        auditFactory.populate(tenantContext, contract);

        setUpCarrier(contract, tenantContext.getGlobalParticipantId(), contract.getCarrierParticipantId());
        setUpAccounts(contract.getCommitments());
        setUpMqc(contract);

        if (contractDao.findOne(uniqueId).isPresent()) {
            throw new ContractAlreadyExistsException(uniqueId);
        }
        return contractDao.save(contract);
    }

    public Contract updateContract(TenantContext tenantContext, Contract contract) throws NetworkParticipantNotFoundException, CannotEditContractException {
        final Optional<Contract> contractOptional = contractDao.findOne(contract.getUniqueId())
                .filter(tenantContext);
        Contract existingContract = contractOptional
                .orElseThrow(() -> new CannotEditContractException("Cannot find contract with id:" + contract.getUniqueId()));

        existingContract.setCommitments(contract.getCommitments());
        existingContract.setMqcType(contract.getMqcType());
        existingContract.setContractLevelMqcs(contract.getContractLevelMqcs());
        existingContract.setComments(contract.getComments());
        existingContract.setVersion(contract.getVersion());
        existingContract.setAudit(auditFactory.create(tenantContext, existingContract));
        existingContract.setTradeLane(contract.getTradeLane());
        existingContract.setAssociationExists(contract.isAssociationExists());

        setUpCarrier(existingContract, tenantContext.getGlobalParticipantId(), contract.getCarrierParticipantId());
        setUpAccounts(existingContract.getCommitments());
        setUpMqc(existingContract);
        existingContract.setContractVersionNumber(contract.getContractVersionNumber());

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

    public List<Contract> getAllContracts(TenantContext tenantContext, boolean fetchAssociation) {
        List<Contract> contracts = contractDao.findByGlobalParticipantId(tenantContext.getGlobalParticipantId());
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

    public List<Contract> saveAll(TenantContext context, final List<Contract> contracts) {
        contracts.forEach(contract -> auditFactory.populate(context, contract));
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

                    List<Customer> customers = customerByKeysLoader.getByKeys(keys);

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

    static String createContractId(final String contractNumber,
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

    public void onAllocationRemoved(TenantContext tenantContext, String contractId, Allocation allocation) {
        final Optional<Contract> contractOptional = contractDao.findOne(contractId).filter(tenantContext);
        contractOptional.ifPresent(contract -> {
            contract.onAllocationDeleted(allocation);
            contractDao.save(contract);
        });
    }

    public void onSupplyRemoved(TenantContext tenantContext, String contractId, Supply supply) {
        final Optional<Contract> contractOptional = contractDao.findOne(contractId).filter(tenantContext);
        contractOptional.ifPresent(contract -> {
            contract.onSupplyDeleted(supply);
            contractDao.save(contract);
        });
    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        versionCheckFailedRetry.doWithRetry(() -> {
            final Optional<Contract> contractOptional = contractDao.findOne(allocationMatchConfirmed.getContractId())
                    .filter(allocationMatchConfirmed.getTenantContext());
            if (contractOptional.isPresent()) {
                final Contract contract = contractOptional.get();
                contract.onAllocationMatchConfirmed(allocationMatchConfirmed);
                auditFactory.populate(allocationMatchConfirmed.getTenantContext(), contract);
                contractDao.save(contract);
            }
            return contractOptional;
        });
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        versionCheckFailedRetry.doWithRetry(() -> {
            final Optional<Contract> contractOptional = contractDao.findOne(allocationMatchReleased.getContractId())
                    .filter(allocationMatchReleased.getTenantContext());
            if (contractOptional.isPresent()) {
                final Contract contract = contractOptional.get();
                contract.onAllocationMatchReleased(allocationMatchReleased);
                auditFactory.populate(allocationMatchReleased.getTenantContext(), contract);
                contractDao.save(contract);
            }
            return contractOptional;
        });
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        versionCheckFailedRetry.doWithRetry(() -> {
            final Optional<Contract> contractOptional = contractDao.findOne(supplyMatchConfirmed.getContractId())
                    .filter(supplyMatchConfirmed.getTenantContext());
            if (contractOptional.isPresent()) {
                final Contract contract = contractOptional.get();
                contract.onSupplyMatchConfirmed(supplyMatchConfirmed);
                auditFactory.populate(supplyMatchConfirmed.getTenantContext(), contract);
                contractDao.save(contract);
            }
            return contractOptional;
        });
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        versionCheckFailedRetry.doWithRetry(() -> {
            final Optional<Contract> contractOptional = contractDao.findOne(supplyMatchReleased.getContractId())
                    .filter(supplyMatchReleased.getTenantContext());
            if (contractOptional.isPresent()) {
                final Contract contract = contractOptional.get();
                contract.onSupplyMatchReleased(supplyMatchReleased);
                auditFactory.populate(supplyMatchReleased.getTenantContext(), contract);
                contractDao.save(contract);
            }
            return contractOptional;
        });
    }
}
