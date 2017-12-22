package com.inttra.mercury.cam.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;

import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

@Singleton
public class CustomerSearchService {
    private final CustomerDao customerDao;
    private final NetworkParticipantServiceClient participantServiceClient;
    private final InttraSecurityContext userContext;

    @Inject
    public CustomerSearchService(CustomerDao customerDao, NetworkParticipantServiceClient participantServiceClient, InttraSecurityContext userContext) {
        this.customerDao = customerDao;
        this.participantServiceClient = participantServiceClient;
        this.userContext = userContext;
    }

    public List<Customer> findCustomers(String name, boolean onlyGlobalCustomers) {
        InttraPrincipal user = userContext.tryGetCurrentPrincipal()
                .orElseThrow(NoInttraPrincipalInContextException::new);
        Integer globalParticipantId = participantServiceClient.getGlobalParticipantId(user.getCompanyId());
        return customerDao.findAll().stream()
                .filter(customer -> Objects.equals(customer.getGlobalManagingParticipantId(), globalParticipantId))
                .filter(customer -> name == null || customer.getName().contains(name))
                .filter(customer -> !onlyGlobalCustomers || customer.isGlobalParent())
                .collect(toList()); //TODO: use AWS ES
    }
}
