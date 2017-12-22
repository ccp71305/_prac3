package com.inttra.mercury.cam.customer.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.UserContext;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;
import com.inttra.mercury.cam.customer.service.CustomerWriteService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CustomerWriteServiceTest {
    public static final int COMPANY_ID = 1000;
    public static final int PARTICIPANT_ID = 100;
    public static final String JAS_NJ = "Jas NJ";
    public static final int GLOBAL_PARENT_ID = 10;

    @Mock
    private NetworkParticipantServiceClient participantServiceClient;
    @Mock
    private CustomerDao customerDao;
    @Mock
    private AuditService auditService;
    @Mock
    private UserContext userContext;

    @InjectMocks
    private CustomerWriteService customerWriteService;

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

        User user = setUpUser();
        setUpCurrentUserParticipant();

        //when
        customerWriteService.addCustomer(customer);

        //then
        verify(customerDao).findByAlias(Customer.createAliasKey(customer));
        verify(auditService).generateAudit(customer, user);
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
                .build();

        setUpUser();
        setUpCurrentUserParticipant();

        given(customerDao.findByAlias(Customer.createAliasKey(GLOBAL_PARENT_ID, "EXISTING ALIAS")))
                .willReturn(Optional.of(new Customer()));

        //when/then
        assertThatThrownBy(() -> customerWriteService.addCustomer(customer))
                .isInstanceOf(CustomerWriteService.CannotAddCustomerException.class)
                .hasMessage("Alias already exists.");
    }

    @Test
    public void shouldFailOnNonExistingControllingBranch() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .managingParticipantId(999)
                .build();

        setUpUser();
        setUpCurrentUserParticipant();

        //when/then
        assertThatThrownBy(() -> customerWriteService.addCustomer(customer))
                .isInstanceOf(CustomerWriteService.CannotAddCustomerException.class)
                .hasMessage("Cannot find specified controlling branch.");
    }

    @Test
    public void shouldFailOnFakeControllingBranch() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .managingParticipantId(999)
                .build();

        setUpUser();
        setUpCurrentUserParticipant();
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setGlobalParentId(100000);
        given(participantServiceClient.getNetworkParticipantById(999))
                .willReturn(Optional.of(networkParticipant));

        //when/then
        assertThatThrownBy(() -> customerWriteService.addCustomer(customer))
                .isInstanceOf(CustomerWriteService.CannotAddCustomerException.class)
                .hasMessage("Current user branch and controlling branch are not in the same organization.");
    }

    @Test
    public void shouldFailOnParentCustomerNotFound() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .parentCustomerKey("parent-key")
                .build();

        setUpUser();
        setUpCurrentUserParticipant();

        //when/then
        assertThatThrownBy(() -> customerWriteService.addCustomer(customer))
                .isInstanceOf(CustomerWriteService.CannotAddCustomerException.class)
                .hasMessage("Cannot find parent customer.");
    }

    @Test
    public void shouldFailOnParentCustomerIsBranch() {
        //given
        Customer customer = Customer.builder()
                .alias("EXISTING ALIAS")
                .parentCustomerKey("parent-key")
                .build();

        setUpUser();
        setUpCurrentUserParticipant();
        given(customerDao.findOne("parent-key"))
                .willReturn(Optional.of(Customer.builder()
                        .parentCustomerKey("parent-parent-key")
                        .build()));

        //when/then
        assertThatThrownBy(() -> customerWriteService.addCustomer(customer))
                .isInstanceOf(CustomerWriteService.CannotAddCustomerException.class)
                .hasMessage("Specified parent customer is a branch.");
    }

    private void setUpCurrentUserParticipant() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(PARTICIPANT_ID);
        networkParticipant.setName(JAS_NJ);
        networkParticipant.setGlobalParentId(GLOBAL_PARENT_ID);
        given(participantServiceClient.getNetworkParticipantByInttraCompanyId(COMPANY_ID))
                .willReturn(Optional.of(networkParticipant));
    }

    private User setUpUser() {
        User user = new User();
        user.setCompanyId(COMPANY_ID);
        given(userContext.getCurrentPrincipal())
                .willReturn(Optional.of(user));
        return user;
    }
}
