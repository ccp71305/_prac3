package com.inttra.mercury.cam.excel.customer;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ProcessedRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;

@Singleton
public class CustomerRecordMapper {
    private final CachingCompanyToParticipantResolver companyToParticipantResolver;
    private final NetworkParticipantServiceClient participantServiceClient;
    private final CustomerService customerService;
    private final InttraSecurityContext inttraSecurityContext;

    @Inject
    public CustomerRecordMapper(CachingCompanyToParticipantResolver companyToParticipantResolver, NetworkParticipantServiceClient participantServiceClient, CustomerService customerService, InttraSecurityContext inttraSecurityContext) {
        this.companyToParticipantResolver = companyToParticipantResolver;
        this.participantServiceClient = participantServiceClient;
        this.customerService = customerService;
        this.inttraSecurityContext = inttraSecurityContext;
    }

    public ProcessedRecord<Customer> mapRecord(ProcessedRecord<CustomerExcelRow> customerRecord, Set<String> parentCustomerAliases) {
        List<ErrorString> errors = new ArrayList<>();
        CustomerExcelRow customerExcelRow = customerRecord.getBean();
        Address address = Address.builder()
                .city(customerExcelRow.getCity())
                .subdivision(customerExcelRow.getState())
                .country(customerExcelRow.getCountry())
                .street1(customerExcelRow.getStreet1())
                .street2(customerExcelRow.getStreet2())
                .postalCode(customerExcelRow.getPostalCode())
                .build();
        Customer customer = Customer.builder()
                .address(address)
                .name(customerExcelRow.getName())
                .alias(customerExcelRow.getAlias())
                .globalParent(customerExcelRow.getHeadquarters())
                .build();

        String controllingBranchAlias = customerExcelRow.getControllingBranchAlias();
        if (controllingBranchAlias != null) {
            resolveControllingBranchAlias(controllingBranchAlias, errors)
                    .ifPresent(customer::setManagingParticipantId);
        }

        String parentAlias = customerExcelRow.getParentAlias();
        if (parentAlias != null) {
            Optional<Customer> parentCustomerOptional = customerService.getByAlias(parentAlias);
            if (parentCustomerOptional.isPresent()) {
                Customer parentCustomer = parentCustomerOptional.get();
                if (parentCustomer.isGlobalParent()) {
                    String parentCustomerKey = parentCustomer.getCustomerKey();
                    customer.setParentCustomerKey(parentCustomerKey);
                } else {
                    errors.add(wrap(ErrorMessages.PARENT_CUSTOMER_ALIAS_INVALID));
                }
            } else if (!parentCustomerAliases.contains(parentAlias)) {
                errors.add(wrap(ErrorMessages.PARENT_CUSTOMER_ALIAS_INVALID));
            }
        }

        return new ProcessedRecord<>(customerRecord.getRowIndex(), customer, errors);
    }

    private Optional<Integer> resolveControllingBranchAlias(String controllingBranchAlias, List<ErrorString> errors) {
        final int globalParticipantId = companyToParticipantResolver.getGlobalParticipantId(inttraSecurityContext.getCompanyId());
        Optional<Alias> aliasOptional = participantServiceClient.findAlias(controllingBranchAlias, globalParticipantId);
        if (aliasOptional.isPresent()) {
            Alias alias = aliasOptional.get();
            return Optional.of(alias.getRefId());
        } else {
            errors.add(wrap(ErrorMessages.CONTROLLING_BRANCH_ALIAS_INVALID));
            return Optional.empty();
        }
    }
}
