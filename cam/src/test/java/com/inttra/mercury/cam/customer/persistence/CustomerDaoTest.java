package com.inttra.mercury.cam.customer.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class CustomerDaoTest {
    @ClassRule
    public static final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    private DynamoDBMapper mapper = new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());
    private DynamoDBTableMapper<Customer, String, ?> tableMapper = mapper.newTableMapper(Customer.class);
    private CustomerDao customerDao = new CustomerDao(mapper);

    @Before
    public void setUp() throws Exception {
        createTable();
    }

    @Test
    public void shouldSaveCustomer() {
        //given
        Customer customer = createCustomer();

        //when
        customerDao.save(customer);

        //then
        assertThat(customer.getCustomerKey()).isNotNull();
        Customer customerFromDb = tableMapper.load(customer.getCustomerKey());
        assertThat(customerFromDb).isEqualTo(customer);
    }

    @Test
    public void shouldFindByAlias() {
        //given
        Customer customer = createCustomer();
        tableMapper.save(customer);

        //when
        Optional<Customer> customerOptional = customerDao.findByAlias(Customer.createAliasKey(customer));

        //then
        assertThat(customerOptional).isPresent();
    }

    @Test
    public void shouldCheckIfCustomerHasChildren() {
        //given
        Customer parent = createCustomer();
        Customer child = createCustomer();

        tableMapper.save(parent);

        child.setParentCustomerKey(parent.getCustomerKey());
        tableMapper.save(child);

        //when
        boolean parentHasChildren = customerDao.hasChildren(parent.getCustomerKey());
        boolean childHasChildren = customerDao.hasChildren(child.getCustomerKey());

        //then
        assertThat(parentHasChildren).isTrue();
        assertThat(childHasChildren).isFalse();
    }

    private Customer createCustomer() {
        return Customer.builder()
                .globalManagingParticipantId(10)
                .name("Nike NJ")
                .alias("NIKENJ")
                .globalManagingParticipantId(10)
                .managingParticipantId(100)
                .managingParticipantName("Controlling branch")
                .address(Address.builder()
                        .city("New Jersey")
                        .country("USA")
                        .postalCode("90-210")
                        .street1("51 Lake Parkway")
                        .street2("N/A")
                        .subdivision("NJ")
                        .geoLocationId(873264)
                        .build())
                .build();
    }

    private void createTable() {
        tableMapper.createTableIfNotExists(new ProvisionedThroughput(3L, 3L));
    }
}
