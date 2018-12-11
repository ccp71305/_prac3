package com.inttra.mercury.cam.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Singleton
public class CustomerByKeysLoader {
    private final CustomerDao customerDao;

    @Inject
    public CustomerByKeysLoader(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    public List<Customer> getByKeys(List<String> customerKeys) {
        return customerDao.findByKeys(customerKeys);
    }

    public Optional<Customer> getByKey(TenantContext context, String customerKey) {
        return customerDao.findOne(customerKey)
                .filter(customer -> Objects.equals(customer.getGlobalManagingParticipantId(), context.getGlobalParticipantId()));
    }
}
