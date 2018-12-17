package com.inttra.mercury.cam.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;

import java.util.Optional;

@Singleton
public class CustomerByAliasLoader {
    private final CustomerDao customerDao;

    @Inject
    public CustomerByAliasLoader(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    public Optional<Customer> getByAlias(Integer globalParticipantId, String alias) {
        return customerDao.findByAlias(Customer.createAliasKey(globalParticipantId, alias));
    }

    public Optional<Customer> getByAliasKey(String aliasKey) {
        return customerDao.findByAlias(aliasKey);
    }


    public Optional<Customer> getByAlias(TenantContext tenantContext, String alias) {
        return customerDao.findByAlias(Customer.createAliasKey(tenantContext.getGlobalParticipantId(), alias));
    }
}
