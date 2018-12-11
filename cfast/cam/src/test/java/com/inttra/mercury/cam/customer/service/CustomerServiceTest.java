package com.inttra.mercury.cam.customer.service;

import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchIndex;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.CustomerNotFoundException;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.model.CustomerAssociations;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;
import com.inttra.mercury.cam.customer.persistence.CustomerReferenceDao;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CustomerServiceTest {
    public static final int COMPANY_ID = 1000;
    public static final int PARTICIPANT_ID = 100;
    public static final String JAS_NJ = "Jas NJ";
    public static final int GLOBAL_PARENT_ID = 10;
    public static final String EXISTING_CUSTOMER_KEY = "existingCustomerKey";

    @Mock
    private NetworkParticipantServiceClient participantServiceClient;
    @Mock
    private CustomerDao customerDao;
    @Mock
    private CustomerReferenceDao customerReferenceDaoMock;
    @Mock
    private AuditService auditService;
    @Mock
    private InttraSecurityContext userContext;
    @Mock
    private ElasticSearchRepository elasticSearchRepository;
    @Mock
    private CachingCompanyToParticipantResolver resolver;
    @Mock
    private CustomerByAliasLoader customerByAliasLoader;
    @Mock
    private CustomerByKeysLoader customerByKeysLoader;

    private Customer existingCustomer = Customer.builder()
            .customerKey(EXISTING_CUSTOMER_KEY)
            .globalManagingParticipantId(GLOBAL_PARENT_ID)
            .build();

    @InjectMocks
    private CustomerService customerService;

    @Before
    public void setUp() {
        given(userContext.tryGetCompanyId()).willReturn(Optional.of(COMPANY_ID));

        given(customerDao.hasChildren(any())).willReturn(false);
        given(customerReferenceDaoMock.hasReferences(any())).willReturn(false);

        given(customerDao.findOne(EXISTING_CUSTOMER_KEY)).willReturn(Optional.of(existingCustomer));

        setUpCurrentUserParticipant();
    }

    @Test
    public void shouldAddCustomer() {
        //given
        Customer customer = Customer.builder()
                .name("New customer")
                .alias("ALIASED")
                .address(Address.builder()
                        .street1("Interstate Pkwy")
                        .city("Parsippany")
                        .subdivision("NJ")
                        .country("USA")
                        .build())
                .build();

        //when
        customerService.addCustomer(customer);

        //then
        verify(customerByAliasLoader).getByAlias(GLOBAL_PARENT_ID, customer.getAlias());
        verify(customerDao).save(customer);

        assertThat(customer.getManagingParticipantId()).isEqualTo(PARTICIPANT_ID);
        assertThat(customer.getGlobalManagingParticipantId()).isEqualTo(GLOBAL_PARENT_ID);
        assertThat(customer.getManagingParticipantName()).isEqualTo(JAS_NJ);
    }

    @Test
    public void shouldFailAddingSameAliasCustomer() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .address(Address.builder().build())
                .build();

        given(customerByAliasLoader.getByAlias(GLOBAL_PARENT_ID, "EXISTING ALIAS"))
                .willReturn(Optional.of(new Customer()));

        //when/then
        assertThatThrownBy(() -> customerService.addCustomer(customer))
                .isInstanceOf(CustomerService.CannotAddCustomerException.class)
                .hasMessage("Alias already exists.");
    }

    @Test
    public void shouldFailOnNonExistingControllingBranch() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .managingParticipantId(999)
                .build();

        //when/then
        assertThatThrownBy(() -> customerService.addCustomer(customer))
                .isInstanceOf(CustomerService.CannotAddCustomerException.class)
                .hasMessage("Cannot find specified controlling branch.");
    }

    @Test
    public void shouldFailOnFakeControllingBranch() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .managingParticipantId(999)
                .build();

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setGlobalParentId(100000);
        given(participantServiceClient.getNetworkParticipantById(999))
                .willReturn(Optional.of(networkParticipant));

        //when/then
        assertThatThrownBy(() -> customerService.addCustomer(customer))
                .isInstanceOf(CustomerService.CannotAddCustomerException.class)
                .hasMessage("Current user branch and controlling branch are not in the same organization.");
    }

    @Test
    public void shouldFailOnParentCustomerNotFound() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .parentCustomerKey("parent-key")
                .build();

        //when/then
        assertThatThrownBy(() -> customerService.addCustomer(customer))
                .isInstanceOf(CustomerService.CannotAddCustomerException.class)
                .hasMessage("Cannot find parent customer.");
    }

    @Test
    public void shouldFailOnParentCustomerIsBranch() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .parentCustomerKey("parent-key")
                .build();

        given(customerDao.findOne("parent-key"))
                .willReturn(Optional.of(Customer.builder()
                        .parentCustomerKey("parent-parent-key")
                        .build()));

        //when/then
        assertThatThrownBy(() -> customerService.addCustomer(customer))
                .isInstanceOf(CustomerService.CannotAddCustomerException.class)
                .hasMessage("Specified parent customer is a branch.");
    }

    @Test
    public void shouldNotDeleteCustomerIfItHasForecastOrContractReferences() {
        //given
        final String customerId = "1";

        Customer customer = Customer.builder().globalManagingParticipantId(GLOBAL_PARENT_ID).build();
        given(customerDao.findOne(customerId)).willReturn(Optional.of(customer));

        given(customerReferenceDaoMock.hasReferences(any())).willReturn(true);

        //when
        customerService.deleteCustomer("1");

        //then
        verify(customerDao, never()).delete(any());
    }

    @Test
    public void shouldNotDeleteCustomerIfItHasChildren() {
        //given
        final String customerId = "1";

        Customer customer = Customer.builder().globalManagingParticipantId(GLOBAL_PARENT_ID).build();
        given(customerDao.findOne(customerId)).willReturn(Optional.of(customer));

        given(customerDao.hasChildren(any())).willReturn(true);

        //when
        customerService.deleteCustomer("1");

        //then
        verify(customerDao, never()).delete(any());
    }

    @Test
    public void shouldNotDeleteCustomerIfNotControlledByCurrentUser() {
        //given
        final String customerId = "1";

        Customer customer = Customer.builder().globalManagingParticipantId(42).build();
        given(customerDao.findOne(customerId)).willReturn(Optional.of(customer));

        //when
        Throwable throwable = Assertions.catchThrowable(() -> customerService.deleteCustomer(customerId));

        //then
        assertThat(throwable)
                .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    public void shouldDeleteCustomerIfDeletable() {
        //given
        final String customerId = "1";

        Customer customer = Customer.builder().globalManagingParticipantId(GLOBAL_PARENT_ID).build();
        given(customerDao.findOne(customerId)).willReturn(Optional.of(customer));

        //when
        customerService.deleteCustomer(customerId);

        //then
        verify(customerDao).delete(customerId);
        verify(elasticSearchRepository).delete(ElasticSearchIndex.CUSTOMER.getIndexName(),
                ElasticSearchIndex.CUSTOMER.getIndexType(), customerId);
    }

    @Test
    public void shouldReturnAssociations() {
        //given
        final String customerId = "1";

        Customer customer = Customer.builder().globalManagingParticipantId(GLOBAL_PARENT_ID).build();
        given(customerDao.findOne(customerId)).willReturn(Optional.of(customer));

        given(customerDao.hasChildren(customerId)).willReturn(true);
        given(customerReferenceDaoMock.hasReferences(customerId)).willReturn(true);

        //when
        CustomerAssociations associations = customerService.getAssociations(customerId);

        //then
        assertThat(associations.isManaging()).isTrue();
        assertThat(associations.isReferenced()).isTrue();
    }

    @Test
    public void shouldUpdateCustomer() {
        //given
        existingCustomer.setAddress(Address.builder().city("New city").build());

        //when
        customerService.updateCustomer(existingCustomer);

        //then
        verify(customerDao).save(existingCustomer);
        verify(elasticSearchRepository).submit(
                ElasticSearchIndex.CUSTOMER.getIndexName(),
                ElasticSearchIndex.CUSTOMER.getIndexType(),
                existingCustomer);
    }

    @Test
    public void shouldNotUpdateCustomerNotManagedByCurrentUser() {
        //given
        existingCustomer.setGlobalManagingParticipantId(42);

        //when
        Throwable actualException = catchThrowable(() -> customerService.updateCustomer(existingCustomer));

        //then
        verify(customerDao, never()).save(any());
        assertThat(actualException)
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("Customer does not exist");
    }

    @Test
    public void shouldNotUpdateCustomerItHasChildren() {
        //given
        given(customerDao.hasChildren(EXISTING_CUSTOMER_KEY)).willReturn(true);

        //when
        Throwable actualException = catchThrowable(() -> customerService.updateCustomer(existingCustomer));

        //then
        verify(customerDao, never()).save(any());
        assertThat(actualException)
                .isInstanceOf(CannotEditCustomerException.class)
                .hasMessage("This Customer cannot be edited because it is a Global Parent with at least one child.");
    }

    @Test
    public void shouldNotUpdateAliasIfCustomerReferencedByForecastOrContract() {
        //given
        String customerKey = "customer1";

        Customer existingCustomer = Customer.builder()
                .customerKey(customerKey)
                .alias("existingAlias")
                .globalManagingParticipantId(GLOBAL_PARENT_ID)
                .build();

        given(customerDao.findOne(customerKey)).willReturn(Optional.of(existingCustomer));
        given(customerReferenceDaoMock.hasReferences(customerKey)).willReturn(true);

        Customer customer = Customer.builder().customerKey(customerKey).build();

        //when
        Throwable actualException = catchThrowable(() -> customerService.updateCustomer(customer));

        //then
        assertThat(actualException)
                .isInstanceOf(CannotEditCustomerException.class)
                .hasMessage("Alias cannot be changed because it was referenced");
        verify(customerDao, never()).save(customer);
    }

    @Test
    public void shouldNotUpdateAliasIfNotUnique() {
        //given
        String someCustomerAlias = "someAlias";

        setUpCustomerWithAlias("someKey", someCustomerAlias);

        Customer customerUpdate = Customer.builder()
                .alias(someCustomerAlias)
                .customerKey(EXISTING_CUSTOMER_KEY)
                .globalManagingParticipantId(GLOBAL_PARENT_ID)
                .build();

        //when
        Throwable actualException = catchThrowable(() -> customerService.updateCustomer(customerUpdate));

        //then
        assertThat(actualException)
                .isInstanceOf(CannotEditCustomerException.class)
                .hasMessage("Alias must be unique");

        verify(customerDao, never()).save(existingCustomer);
    }

    private void setUpCustomerWithAlias(String customerKey, String customerAlias) {
        Customer existingCustomerWithAlias = Customer.builder()
                .customerKey(customerKey)
                .alias(customerAlias)
                .globalManagingParticipantId(GLOBAL_PARENT_ID)
                .build();

        given(customerByAliasLoader.getByAliasKey(existingCustomerWithAlias.getAliasKey()))
                .willReturn(Optional.of(existingCustomerWithAlias));
    }

    private void setUpCurrentUserParticipant() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(PARTICIPANT_ID);
        networkParticipant.setName(JAS_NJ);
        networkParticipant.setGlobalParentId(GLOBAL_PARENT_ID);
        given(resolver.getNetworkParticipantByInttraCompanyId(COMPANY_ID))
                .willReturn(Optional.of(networkParticipant));
        given(resolver.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARENT_ID);
    }
}
