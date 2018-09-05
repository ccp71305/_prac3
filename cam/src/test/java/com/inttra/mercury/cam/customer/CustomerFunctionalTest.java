package com.inttra.mercury.cam.customer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.model.CustomerReference;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.resources.HttpStatus;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;

public class CustomerFunctionalTest extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(CustomerResource.class))
            .build();

    private CustomerService customerService = injector.getInstance(CustomerService.class);
    private ObjectMapper objectMapper = injector.getInstance(ObjectMapper.class);

    @Test
    public void shouldUpdateCustomer() throws Exception {
        //given
        Customer customer = customerService.addCustomer(createCustomer("new customer", "some_alias"));

        String updateCustomerRequest = readFile("put_customer_request.json", getClass());
        String expectedResponse = readFile("put_customer_response.json", getClass());

        //when
        HttpResponse submitResponse = executeRequest(() -> resources.target("/customers/")
                .path(customer.getCustomerKey()).request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json(updateCustomerRequest)));

        //then
        assertThat(submitResponse.getStatus()).isEqualTo(200);

        Optional<Customer> updatedCustomer = customerService.getByKey(customer.getCustomerKey());
        assertThat(toJson(ignoreUniqueIds(updatedCustomer.get()))).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldReturnCustomerByKey() throws Exception {
        //given
        String customersJson = readFile("get_customer_by_key_source.json", getClass());
        Customer customer = objectMapper.readValue(customersJson, Customer.class);
        customerService.addCustomer(customer);

        //when
        HttpResponse getByKeyResponse = executeRequest(() ->
                resources.target("/customers/{customerKey}")
                        .resolveTemplate("customerKey", "get_customer_by_key_source")
                        .request().header("Authorization", "Bearer TOKEN").get());

        //then
        assertThat(getByKeyResponse.getStatus()).isEqualTo(200);
        Customer customerByKey = fromJson(getByKeyResponse.getBody(), Customer.class);
        String expectedResult = readFile("get_customer_by_key_response.json", getClass());
        assertThat(toJson(customerByKey))
                .isEqualTo(expectedResult);
    }

    @Test
    public void shouldReturnCustomerByMultipleKeys() throws Exception {
        //given
        Customer customer1 = customerService.addCustomer(createCustomer("NAME", "ALIAS-TEST1"));
        Customer customer2 = customerService.addCustomer(createCustomer("NAME", "ALIAS-TEST2"));
        Customer customer3 = customerService.addCustomer(createCustomer("NAME", "ALIAS-TEST3"));
        List<String> customerKeys = Arrays.asList(customer1.getCustomerKey(), customer2.getCustomerKey(), customer3.getCustomerKey(), "");

        //when
        HttpResponse getByKeyResponse = executeRequest(() -> resources.target("/customers/getbulk")
                .request().header("Authorization", "Bearer TOKEN")
                .post(Entity.json(customerKeys)));

        //then
        assertThat(getByKeyResponse.getStatus()).isEqualTo(200);
        List<Customer> customersByKeys = fromJson(getByKeyResponse.getBody(), new TypeReference<List<Customer>>() {
        });
        assertThat(customersByKeys).hasSize(3)
                .containsOnly(customer1, customer2, customer3);
    }

    @Test
    public void shouldReturnCustomerByAlias() throws Exception {
        //given
        String customersJson = readFile("get_customer_by_alias_source.json", getClass());
        Customer customer = objectMapper.readValue(customersJson, Customer.class);
        customerService.addCustomer(customer);

        //when
        HttpResponse getByKeyResponse = executeRequest(() ->
                resources.target("/customers/alias/{alias}")
                        .resolveTemplate("alias", "FIREWAX-ALIA$")
                        .request().header("Authorization", "Bearer TOKEN").get());

        //then
        assertThat(getByKeyResponse.getStatus()).isEqualTo(200);
        Customer customerByKey = fromJson(getByKeyResponse.getBody(), Customer.class);
        String expectedResult = readFile("get_customer_by_alias_response.json", getClass());
        assertThat(toJson(customerByKey))
                .isEqualTo(expectedResult);
    }

    @Test
    public void shouldFailAddingSameAliasCustomers() throws Exception {
        //given
        Customer customer = createCustomer("NAME", "SAME ALIAS");
        customerService.addCustomer(customer);

        //when
        HttpResponse submitResponse = executeRequest(() -> resources.target("/customers").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(customer)));

        //then
        assertThat(submitResponse.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(submitResponse.getBody()).contains("Alias already exists.");
    }

    @Test
    public void shouldSuccessfullyImportCustomers() throws Exception {
        //given
        String request = readFile("upload/success_customer_import_request.json", getClass());
        String expectedResponse = readFile("upload/success_customer_import_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/customers/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(expectedResponse);
        Optional<Customer> childCompany = customerService.getByAlias(190, "MITSUBISHIJET");
        Optional<Customer> parentCompany = customerService.getByAlias(190, "MITSUBISHI");
        assertThat(childCompany).isPresent();
        assertThat(parentCompany).isPresent();
        assertThat(childCompany.get().getParentCustomerKey())
                .isEqualTo(parentCompany.get().getCustomerKey());
    }


    @Test
    public void shouldFailParseExcelValues() throws Exception {
        //given
        String request = readFile("upload/fail_parse_customer_import_request.json", getClass());
        String expectedResponse = readFile("upload/fail_parse_customer_import_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/customers/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);
        assertThat(response.getBody()).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldFailBecauseOfDuplicateCustomers() throws Exception {
        //given
        String request = readFile("upload/fail_duplicate_customer_import_request.json", getClass());
        String expectedResponse = readFile("upload/fail_duplicate_customer_import_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/customers/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);
        assertThat(response.getBody()).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldIdentifyCustomerAsNotDeletable() {
        //given: customer referenced by one contract
        final String customerId = "customer1";
        Customer customer = Customer.builder()
                .customerKey(customerId)
                .globalManagingParticipantId(GLOBAL_PARTICIPANT_ID)
                .build();

        customerDao.save(customer);

        CustomerReference ref = new CustomerReference();
        ref.setContractId("contract1");
        ref.setCustomerId(customerId);
        customerReferenceDao.save(ref);

        //when
        boolean deletable = resources.target("/customers/{customerKey}/deletable")
                .resolveTemplate("customerKey", customerId)
                .request().header("Authorization", "Bearer TOKEN").get(Boolean.class);

        //then
        assertThat(deletable).isFalse();
    }

    private Customer createCustomer(String name, String alias) {
        return Customer.builder()
                .alias(alias)
                .name(name)
                .address(Address.builder()
                        .street1("Street1")
                        .city("NY")
                        .country("USA")
                        .build())
                .build();
    }

    private Customer ignoreUniqueIds(Customer actual) {
        actual.setCustomerKey("$IGNORED$");
        return actual;
    }
}
