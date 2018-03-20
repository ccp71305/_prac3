package com.inttra.mercury.cam.excel.customer;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.Optional;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CustomerRecordMapperTest {
    @Mock
    private CachingCompanyToParticipantResolver companyToParticipantResolver;
    @Mock
    private NetworkParticipantServiceClient participantServiceClient;
    @Mock
    private CustomerService customerService;
    @Mock
    private InttraSecurityContext inttraSecurityContext;

    @InjectMocks
    private CustomerRecordMapper customerRecordMapper;

    @Test
    public void shouldMapRecordSuccessfully() {
        // given
        given(customerService.getByAlias("PARENTALIAS"))
                .willReturn(Optional.of(Customer.builder()
                        .customerKey("parentCustomerKey")
                        .globalParent(true)
                        .build()));

        Alias alias = new Alias();
        alias.setRefId(190);
        given(participantServiceClient.findAlias("JASZ", 100))
                .willReturn(Optional.of(alias));

        given(inttraSecurityContext.getCompanyId())
                .willReturn(80000);
        given(companyToParticipantResolver.getGlobalParticipantId(80000))
                .willReturn(100);

        CustomerExcelRow customerExcelRow = createCustomerExcelRow();
        ProcessedRecord<CustomerExcelRow> record = new ProcessedRecord<>(1, customerExcelRow, Collections.emptyList());

        // when
        ProcessedRecord<Customer> customerProcessedRecord = customerRecordMapper.mapRecord(record, Collections.emptySet());

        //then
        assertThat(customerProcessedRecord.getRowIndex()).isOne();
        assertThat(customerProcessedRecord.getErrors()).isEmpty();
        Customer customer = customerProcessedRecord.getBean();
        assertThat(customer.getParentCustomerKey()).isEqualTo("parentCustomerKey");
        assertThat(customer.getManagingParticipantId()).isEqualTo(190);
    }

    @Test
    public void shouldPostponeParentAliasResolution() {
        // given
        Alias alias = new Alias();
        alias.setRefId(190);
        given(participantServiceClient.findAlias("JASZ", 100))
                .willReturn(Optional.of(alias));

        given(inttraSecurityContext.getCompanyId())
                .willReturn(80000);
        given(companyToParticipantResolver.getGlobalParticipantId(80000))
                .willReturn(100);

        CustomerExcelRow customerExcelRow = createCustomerExcelRow();
        ProcessedRecord<CustomerExcelRow> record = new ProcessedRecord<>(1, customerExcelRow, Collections.emptyList());

        // when
        ProcessedRecord<Customer> customerProcessedRecord = customerRecordMapper.mapRecord(record, ImmutableSet.of("PARENTALIAS"));

        //then
        assertThat(customerProcessedRecord.getRowIndex()).isOne();
        assertThat(customerProcessedRecord.getErrors()).isEmpty();
    }

    @Test
    public void shouldFailIfValuesCannotBeResolved() {
        // given
        given(inttraSecurityContext.getCompanyId())
                .willReturn(80000);
        given(companyToParticipantResolver.getGlobalParticipantId(80000))
                .willReturn(100);

        CustomerExcelRow customerExcelRow = createCustomerExcelRow();
        ProcessedRecord<CustomerExcelRow> record = new ProcessedRecord<>(1, customerExcelRow, Collections.emptyList());

        // when
        ProcessedRecord<Customer> customerProcessedRecord = customerRecordMapper.mapRecord(record, Collections.emptySet());

        //then
        assertThat(customerProcessedRecord.getRowIndex()).isOne();
        assertThat(customerProcessedRecord.getErrors()).containsOnly(
                wrap("Controlling Branch Alias is invalid."),
                wrap("Global Parent Alias is invalid.")
        );
    }

    private CustomerExcelRow createCustomerExcelRow() {
        CustomerExcelRow customerExcelRow = new CustomerExcelRow();
        customerExcelRow.setName("Name");
        customerExcelRow.setAlias("Alias");

        customerExcelRow.setStreet1("Broadway 14");
        customerExcelRow.setStreet2("Southbound");
        customerExcelRow.setPostalCode("2984-574");
        customerExcelRow.setCity("New York City");
        customerExcelRow.setState("New York");
        customerExcelRow.setCountry("USA");
        customerExcelRow.setHeadquarters(true);
        customerExcelRow.setControllingBranchAlias("JASZ");
        customerExcelRow.setParentAlias("PARENTALIAS");
        return customerExcelRow;
    }
}
