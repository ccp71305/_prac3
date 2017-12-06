package com.inttra.mercury.cam.contract.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.exceptions.AccountIsNotConnectedException;
import com.inttra.mercury.cam.contract.exceptions.CannotEditContractException;
import com.inttra.mercury.cam.contract.exceptions.CarrierIsNotConnectedException;
import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.contract.exceptions.ContractAssociationExistsException;
import com.inttra.mercury.cam.contract.model.Booking;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.FetchType;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Objects;
import java.util.Map;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.ArrayList;

import static java.util.stream.Collectors.toList;

@Singleton
@Slf4j
public class ContractService {

    private final ContractDao contractDao;
    private final AuditService auditService;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ContractTrackerService contractTrackerService;
    private final ContractsSortComparator sortingComparator = new ContractsSortComparator();

    @Inject
    public ContractService(final ContractDao contractDao,
                           final AuditService auditService,
                           final NetworkParticipantServiceClient networkParticipantServiceClient,
                           final ContractTrackerService contractTrackerService) {
        this.contractDao = contractDao;
        this.auditService = auditService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.contractTrackerService = contractTrackerService;
    }

    public Contract saveContract(final Contract contract,
                                 final User user) throws NetworkParticipantNotFoundException, ContractAlreadyExistsException {

        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        contract.setGlobalParticipantId(globalParticipantId);
        final String uniqueId = contract.constructPrimaryKey();
        contract.setUniqueId(uniqueId);
        contract.setAudit(auditService.generateAudit(contract, user));

        validateCarrier(globalParticipantId, contract.getCarrierParticipantId());
        validateAccounts(globalParticipantId, contract.getCommitments());

        if (contractDao.findOne(uniqueId).isPresent()) {
            throw new ContractAlreadyExistsException(uniqueId);
        }
        return contractDao.save(contract);
    }

    public Contract updateContract(final Contract contract,
                                   final User user) throws NetworkParticipantNotFoundException, CannotEditContractException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        contract.setGlobalParticipantId(globalParticipantId);
        contract.setUniqueId(contract.constructPrimaryKey());
        final Optional<Contract> contractOptional = contractDao.findOne(contract.getUniqueId());
        Contract existingContract = contractOptional
                .orElseThrow(() -> new CannotEditContractException("Cannot find contract with id:" + contract.getUniqueId()));

        contract.setAudit(auditService.generateAudit(existingContract, user));

        validateCarrier(globalParticipantId, contract.getCarrierParticipantId());
        validateAccounts(globalParticipantId, contract.getCommitments());

        try {
            return contractDao.save(contract);
        } catch (ConditionalCheckFailedException ex) {
            throw new CannotEditContractException("Required contract with version: " + existingContract.getVersion() + ". Found version: " + contract.getVersion());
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

    public List<Contract> getAllContracts(final Integer inttraCompanyId, final FetchType fetchType) {
        final Integer globalParticipantId;
        try {
            globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        } catch (NetworkParticipantNotFoundException networkParticipantNotFound) {
            return Collections.emptyList();
        }
        List<Contract> contracts = contractDao.findByGlobalParticipantId(globalParticipantId);
        if (fetchType != FetchType.WithoutAssociationExistsEnrichment) {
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

    public List<Contract> saveAll(InttraPrincipal inttraPrincipal, final List<Contract> contracts) {
        contracts.forEach(contract ->
                contract.setAudit(auditService.generateAudit(contract, inttraPrincipal)));
        return contractDao.saveAll(contracts);
    }

    private void validateAccounts(Integer globalParticipantId, List<Commitment> commitments) {
        List<Integer> accountIds = commitments.stream()
                .map(Commitment::getAccountId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!accountIds.isEmpty()) {
            Map<Integer, Boolean> connectedAccounts = networkParticipantServiceClient.verifyConnectionBetweenParticipants(globalParticipantId, "customer", accountIds);
            Optional<Integer> anyNonConnectedAccount = accountIds.stream()
                    .filter(accountId ->
                            !connectedAccounts.getOrDefault(accountId, false))
                    .findAny();

            if (anyNonConnectedAccount.isPresent()) {
                throw new AccountIsNotConnectedException(anyNonConnectedAccount.get());
            }
        }
    }

    private void validateCarrier(Integer globalParticipantId, Integer carrierParticipantId) {
        Map<Integer, Boolean> connectedCarriers = networkParticipantServiceClient.verifyConnectionBetweenParticipants(globalParticipantId, "carrier", Arrays.asList(carrierParticipantId));
        Boolean isCarrierConnected = connectedCarriers.getOrDefault(carrierParticipantId, false);

        if (!isCarrierConnected) {
            throw new CarrierIsNotConnectedException(carrierParticipantId);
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

    public void updateContracts(InttraPrincipal inttraPrincipal, String contractId, Booking booking) {
        List<Contract> contracts = getContractsByIds(Arrays.asList(contractId));
        Contract contract = contracts.get(0);

        if (booking.getBookedTeu() >= 0) {
            contract.setBookings(this.updateBookings(contract.getBookings(), booking));
        } else {
            contract.setBookings(this.deleteBookings(contract.getBookings(), booking));
        }
        saveAll(inttraPrincipal, Arrays.asList(contract));
    }

    public List<Booking> updateBookings(final List<Booking> bookings,
                                        final Booking booking) {
        final List<Booking> results = bookings == null ? new ArrayList<>() : bookings;
        final Optional<Booking> optionalBooking = results.stream()
                .filter(a -> a.equals(booking))
                .findFirst();
        optionalBooking.ifPresent(b -> {
            b.setBookedTeu(booking.getBookedTeu());
            b.setFFReferenceNumber(booking.getFFReferenceNumber());
            b.setInttraReferenceNumber(booking.getInttraReferenceNumber());
            b.setAllocationId(booking.getAllocationId());
        });

        if (!optionalBooking.isPresent()) {
            results.add(booking);
        }
        return results;
    }

    public List<Booking> deleteBookings(final List<Booking> bookings,
                                        final Booking booking) {
        final List<Booking> results = bookings == null ? new ArrayList<>() : bookings;
        return results.stream()
                .filter(a -> !a.equals(booking))
                .collect(toList());
    }
}
