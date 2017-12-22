package com.inttra.mercury.cam.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.UserContext;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

@Singleton
public class CustomerWriteService {
    private final CustomerDao customerDao;
    private final NetworkParticipantServiceClient participantServiceClient;
    private final AuditService auditService;
    private final UserContext userContext;

    @Inject
    public CustomerWriteService(CustomerDao customerDao, NetworkParticipantServiceClient participantServiceClient, AuditService auditService, UserContext userContext) {
        this.customerDao = customerDao;
        this.participantServiceClient = participantServiceClient;
        this.auditService = auditService;
        this.userContext = userContext;
    }

    public Customer addCustomer(Customer customer) {
        InttraPrincipal user = userContext.getCurrentPrincipal()
                .orElseThrow(NoInttraPrincipalInContextException::new);

        NetworkParticipant controllingBranch = getControllingBranch(customer, user);
        final Integer globalParticipantId = getGlobalParticipantId(controllingBranch);

        checkAliasDoesNotExist(globalParticipantId, customer.getAlias());

        if (StringUtils.isNotBlank(customer.getParentCustomerKey())) {
            Customer parentCustomer = getParentCustomer(customer);
            customer.setParentCustomerKey(parentCustomer.getCustomerKey());
            customer.setParentCustomerName(parentCustomer.getName());
        }

        customer.setGlobalManagingParticipantId(globalParticipantId);
        customer.setManagingParticipantId(controllingBranch.getId());
        customer.setManagingParticipantName(controllingBranch.getName());
        customer.setAudit(auditService.generateAudit(customer, user));
        customerDao.save(customer);
        return customer;
    }

    private void checkAliasDoesNotExist(Integer globalParticipantId, String alias) {
        String aliasKey = Customer.createAliasKey(globalParticipantId, alias);
        Optional<Customer> aliasedCustomer = customerDao.findByAlias(aliasKey);
        if (aliasedCustomer.isPresent()) {
            throw new CannotAddCustomerException("Alias already exists.");
        }
    }

    private Customer getParentCustomer(Customer customer) {
        Optional<Customer> parentCustomerOptional = customerDao.findOne(customer.getParentCustomerKey());
        Customer parentCustomer = parentCustomerOptional
                .orElseThrow(() -> new CannotAddCustomerException("Cannot find parent customer."));
        if (parentCustomer.getParentCustomerKey() != null) {
            throw new CannotAddCustomerException("Specified parent customer is a branch.");
        }
        return parentCustomer;
    }

    private NetworkParticipant getControllingBranch(Customer customer, InttraPrincipal user) {
        final NetworkParticipant currentUserBranch = participantServiceClient.getNetworkParticipantByInttraCompanyId(user.getCompanyId())
                .orElseThrow(() -> new NetworkParticipantNotFoundException(user.getCompanyId()));
        if (customer.getManagingParticipantId() != null && customer.getManagingParticipantId() != currentUserBranch.getId()) {
            Optional<NetworkParticipant> controllingBranchOptional = participantServiceClient.getNetworkParticipantById(customer.getManagingParticipantId());

            final NetworkParticipant controllingBranch = controllingBranchOptional
                    .orElseThrow(() -> new CannotAddCustomerException("Cannot find specified controlling branch."));

            if (getGlobalParticipantId(controllingBranch) != getGlobalParticipantId(currentUserBranch)) {
                throw new CannotAddCustomerException("Current user branch and controlling branch are not in the same organization.");
            }
            return controllingBranch;
        }
        return currentUserBranch;
    }

    private int getGlobalParticipantId(NetworkParticipant networkParticipant) {
        return networkParticipant.getGlobalParentId() != null ? networkParticipant.getGlobalParentId() : networkParticipant.getId();
    }

    public static class CannotAddCustomerException extends RuntimeException {
        public CannotAddCustomerException(String message) {
            super(message);
        }
    }
}
