package com.inttra.mercury.cam.customer.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchIndex;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.CustomerNotFoundException;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.model.CustomerAssociations;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;
import com.inttra.mercury.cam.customer.persistence.CustomerReferenceDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient.getGlobalParticipantId;
import static org.apache.commons.lang3.ObjectUtils.notEqual;

@Singleton
@Slf4j
public class CustomerService {
    private final CustomerDao customerDao;
    private final CustomerReferenceDao customerReferenceDao;
    private final NetworkParticipantServiceClient participantServiceClient;
    private final AuditService auditService;
    private final ElasticSearchRepository elasticSearchRepository;
    private final InttraSecurityContext userContext;
    private final CachingCompanyToParticipantResolver companyToParticipantResolver;
    private final GeographyClient geographyClient;
    private final CustomerByAliasLoader customerByAliasLoader;
    private final CustomerByKeysLoader customerByKeysLoader;

    @Inject
    public CustomerService(CustomerDao customerDao,
                           CustomerReferenceDao customerReferenceDao,
                           NetworkParticipantServiceClient participantServiceClient,
                           AuditService auditService,
                           InttraSecurityContext userContext,
                           ElasticSearchRepository elasticSearchRepository,
                           CachingCompanyToParticipantResolver companyToParticipantResolver,
                           GeographyClient geographyClient,
                           CustomerByAliasLoader customerByAliasLoader,
                           CustomerByKeysLoader customerByKeysLoader) {
        this.customerDao = customerDao;
        this.customerReferenceDao = customerReferenceDao;
        this.participantServiceClient = participantServiceClient;
        this.auditService = auditService;
        this.userContext = userContext;
        this.elasticSearchRepository = elasticSearchRepository;
        this.companyToParticipantResolver = companyToParticipantResolver;
        this.geographyClient = geographyClient;
        this.customerByAliasLoader = customerByAliasLoader;
        this.customerByKeysLoader = customerByKeysLoader;
    }

    public Customer addCustomer(Customer customer) {
        NetworkParticipant controllingBranch = getControllingBranch(customer);
        final Integer globalParticipantId = getGlobalParticipantId(controllingBranch);

        checkAliasDoesNotExist(globalParticipantId, customer.getAlias());

        if (StringUtils.isNotBlank(customer.getParentCustomerKey())) {
            Customer parentCustomer = getParentCustomer(customer.getParentCustomerKey());
            customer.setParentCustomerName(parentCustomer.getName());
        }

        checkGeoLocation(customer.getAddress());

        customer.setGlobalManagingParticipantId(globalParticipantId);
        customer.setManagingParticipantId(controllingBranch.getId());
        customer.setManagingParticipantName(controllingBranch.getName());
        auditService.fillAuditInfo(customer);
        customerDao.save(customer);
        elasticSearchRepository.submit(
                ElasticSearchIndex.CUSTOMER.getIndexName(),
                ElasticSearchIndex.CUSTOMER.getIndexType(),
                customer);
        return customer;
    }

    public Customer updateCustomer(Customer customer) {
        Optional<Customer> optionalExistingCustomer = getByKey(customer.getCustomerKey());

        Customer existingCustomer = optionalExistingCustomer.orElseThrow(() -> new CustomerNotFoundException("Customer does not exist"));

        validateCustomerUpdate(customer, existingCustomer);

        Audit audit = auditService.generateAudit(existingCustomer);
        customer.setAudit(audit);

        try {
            Customer savedCustomer = customerDao.save(customer);
            elasticSearchRepository.submit(
                    ElasticSearchIndex.CUSTOMER.getIndexName(),
                    ElasticSearchIndex.CUSTOMER.getIndexType(),
                    customer);
            return savedCustomer;

        } catch (ConditionalCheckFailedException ex) {
            throw new StaleDataException("Customer has been modified in the meantime.");
        }
    }

    private void validateCustomerUpdate(Customer customerUpdate, Customer existingCustomer) {
        CustomerAssociations associations = getAssociations(customerUpdate.getCustomerKey());

        if (associations.isManaging()) {
            throw new CannotEditCustomerException("This Customer cannot be edited because it is a Global Parent with at least one child.");
        }

        if (notEqual(customerUpdate.getAlias(), existingCustomer.getAlias())) {
            if (associations.isReferenced()) {
                throw new CannotEditCustomerException("Alias cannot be changed because it was referenced");
            } else {
                Optional<Customer> customerOptional = customerByAliasLoader.getByAliasKey(customerUpdate.getAliasKey());
                if (customerOptional.isPresent()) {
                    Customer customerWithSameAlias = customerOptional.get();
                    if (notEqual(customerWithSameAlias.getCustomerKey(), customerUpdate.getCustomerKey())) {
                        throw new CannotEditCustomerException("Alias must be unique");
                    }
                }
            }
        }
    }

    private void checkGeoLocation(Address address) {
        final Integer geoLocationId = address.getGeoLocationId();
        if (geoLocationId != null) {
            Optional<Geography> geographyById = geographyClient.getGeographyById(geoLocationId);
            if (!geographyById.isPresent()) {
                throw new CannotAddCustomerException(String.format("Location id=%d is invalid.", geoLocationId));
            }
        }
    }


    /**
     * use tenant context & customerByAliasLoader
     */
    @Deprecated
    public Optional<Customer> getByAlias(String alias) {
        Optional<Integer> companyIdOptional = userContext.tryGetCompanyId();
        if (companyIdOptional.isPresent()) {
            final Integer companyId = companyIdOptional.get();
            final Integer globalParticipantId = companyToParticipantResolver.getGlobalParticipantId(companyId);
            return getByAlias(globalParticipantId, alias);
        }
        return Optional.empty();
    }

    public Optional<Customer> getByAlias(Integer globalParticipantId, String alias) {
        return customerByAliasLoader.getByAlias(globalParticipantId, alias);
    }

    public Optional<Customer> getByKey(String customerKey) {
        Optional<Integer> userGlobalParticipantId = getUserGlobalParticipantId();
        if (userGlobalParticipantId.isPresent()) {
            Integer globalParticipantId = userGlobalParticipantId.get();
            return customerDao.findOne(customerKey)
                    .filter(customer -> Objects.equals(customer.getGlobalManagingParticipantId(), globalParticipantId));
        }
        return Optional.empty();
    }

    public List<Customer> getByKeys(List<String> customerKeys) {
        return customerByKeysLoader.getByKeys(customerKeys);
    }

    public void deleteCustomer(String customerKey) {
        if (isDeletable(customerKey)) {
            customerDao.delete(customerKey);

            log.info("Customer remove: {}", customerKey);

            elasticSearchRepository.delete(ElasticSearchIndex.CUSTOMER.getIndexName(),
                    ElasticSearchIndex.CUSTOMER.getIndexType(), customerKey);
        }
    }

    public CustomerAssociations getAssociations(String customerKey) {
        Optional<Customer> customerOptional = customerDao.findOne(customerKey);

        customerOptional = customerOptional
                .filter(this::managedByCurrentUser);

        if (!customerOptional.isPresent()) {
            throw new CustomerNotFoundException("Customer does not exist");
        }

        boolean hasChildren = customerDao.hasChildren(customerKey);
        boolean hasReferences = customerReferenceDao.hasReferences(customerKey);

        return new CustomerAssociations(hasChildren, hasReferences);
    }

    private void checkAliasDoesNotExist(Integer globalParticipantId, String alias) {
        Optional<Customer> aliasedCustomer = customerByAliasLoader.getByAlias(globalParticipantId, alias);
        if (aliasedCustomer.isPresent()) {
            throw new CannotAddCustomerException("Alias already exists.");
        }
    }

    private Customer getParentCustomer(String parentCustomerKey) {
        Optional<Customer> parentCustomerOptional = customerDao.findOne(parentCustomerKey);
        Customer parentCustomer = parentCustomerOptional
                .orElseThrow(() -> new CannotAddCustomerException("Cannot find parent customer."));
        if (StringUtils.isNotBlank(parentCustomer.getParentCustomerKey())) {
            throw new CannotAddCustomerException("Specified parent customer is a branch.");
        }
        return parentCustomer;
    }

    private NetworkParticipant getControllingBranch(Customer customer) {
        Optional<Integer> companyIdOptional = userContext.tryGetCompanyId();
        NetworkParticipant currentUserBranch = null;
        if (companyIdOptional.isPresent()) {
            final Integer companyId = companyIdOptional.get();
            currentUserBranch = companyToParticipantResolver.getNetworkParticipantByInttraCompanyId(companyId)
                    .orElseThrow(() -> new NetworkParticipantNotFoundException(companyId));
            if (customer.getManagingParticipantId() == null || customer.getManagingParticipantId() == currentUserBranch.getId()) {
                return currentUserBranch;
            }
        }

        if (customer.getManagingParticipantId() == null) {
            throw new CannotAddCustomerException("Cannot get controlling branch from any source.");
        }

        Optional<NetworkParticipant> controllingBranchOptional = participantServiceClient.getNetworkParticipantById(customer.getManagingParticipantId());

        final NetworkParticipant controllingBranch = controllingBranchOptional
                .orElseThrow(() -> new CannotAddCustomerException("Cannot find specified controlling branch."));

        if (currentUserBranch != null && getGlobalParticipantId(controllingBranch) != getGlobalParticipantId(currentUserBranch)) {
            throw new CannotAddCustomerException("Current user branch and controlling branch are not in the same organization.");
        }
        return controllingBranch;
    }

    public boolean isDeletable(String customerKey) {
        CustomerAssociations associations = getAssociations(customerKey);
        return !associations.isManaging() && !associations.isReferenced();
    }

    private boolean managedByCurrentUser(Customer customer) {
        Optional<Integer> userGlobalParticipantId = getUserGlobalParticipantId();

        return userGlobalParticipantId.isPresent()
                && Objects.equals(customer.getGlobalManagingParticipantId(), userGlobalParticipantId.get());
    }

    public static class CannotAddCustomerException extends RuntimeException {
        public CannotAddCustomerException(String message) {
            super(message);
        }
    }

    private Optional<Integer> getUserGlobalParticipantId() {
        Optional<Integer> companyIdOptional = userContext.tryGetCompanyId();
        if (companyIdOptional.isPresent()) {
            final Integer companyId = companyIdOptional.get();
            final Integer globalParticipantId = companyToParticipantResolver.getGlobalParticipantId(companyId);
            return Optional.of(globalParticipantId);
        }

        return Optional.empty();
    }
}
