package com.inttra.mercury.cam.customer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.core.model.Bucket;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.model.CustomerReference;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.resources.HttpStatus;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.COMPANY_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class CustomerFunctionalTest extends CustomerTestFixture {

    private CustomerSearchService customerSearchService = injector.getInstance(CustomerSearchService.class);
    private CustomerService customerService = injector.getInstance(CustomerService.class);
    private ObjectMapper objectMapper = injector.getInstance(ObjectMapper.class);

    @Before
    public void setUp() throws Exception {
        super.setUp();

        NetworkParticipant controllingBranchParticipant = new NetworkParticipant();
        controllingBranchParticipant.setGlobalParentId(GLOBAL_PARTICIPANT_ID);
        controllingBranchParticipant.setId(100);
        controllingBranchParticipant.setName("TEST me");

        networkServices.addStubMapping(get(urlPathEqualTo("/network/reference/participants"))
                .withQueryParam("inttraCompanyId", equalTo(COMPANY_ID.toString()))
                .atPriority(0)
                .willReturn(aResponse()
                        .withBody(toJson(singletonList(controllingBranchParticipant)))
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build());

        networkServices.addStubMapping(get(urlEqualTo("/network/reference/geography/search/198887"))
                .willReturn(aResponse()
                        .withBody(toJson(new Geography()))
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build());
    }

    @Test
    public void shouldAddNewCustomer() throws Exception {
        //given
        String newCustomerJson = readFile("add_customer_request.json", getClass());

        //when
        HttpResponse submitResponse = executeRequest(() -> resources.target("/customers").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(newCustomerJson)));
        NODE_RULE.refresh();

        //then
        assertThat(submitResponse.getStatus()).isEqualTo(200);
        String expectedResponse = readFile("add_customer_response.json", getClass());
        Customer actual = fromJson(submitResponse.getBody(), Customer.class);
        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);

        List<Customer> customers = customerSearchService.findCustomers("New customer", null, false, 0, 50)
                .getItems();
        assertThat(customers).hasSize(1);
    }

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
        NODE_RULE.refresh();

        //then
        assertThat(submitResponse.getStatus()).isEqualTo(200);

        Optional<Customer> updatedCustomer = customerService.getByKey(customer.getCustomerKey());
        assertThat(toJson(ignoreUniqueIds(updatedCustomer.get()))).isEqualTo(expectedResponse);
}

    @Test
    public void shouldAddCustomersWithParentChildRelation() throws Exception {
        //given
        String customersJson = readFile("parent_child_customers.json", getClass());
        List<Customer> customers = objectMapper.readValue(customersJson, new TypeReference<List<Customer>>() {
        });
        customers.forEach(customerService::addCustomer);
        NODE_RULE.refresh();

        //when
        HttpResponse searchResponse = executeRequest(() ->
                resources.target("/customers")
                        .queryParam("input", "Child Customer")
                        .request().header("Authorization", "Bearer TOKEN").get());

        //then
        List<Customer> searchResult = fromJson(searchResponse.getBody(), new TypeReference<List<Customer>>() {
        });
        searchResult.forEach(this::ignoreUniqueIds);
        String expectedSearchResult = readFile("parent_child_customers_found.json", getClass());
        assertThat(toJson(searchResult))
                .isEqualTo(expectedSearchResult);
    }

    @Test
    public void shouldFilterOutResults() throws Exception {
        //given
        String customersJson = readFile("customers_list.json", getClass());
        List<Customer> customers = objectMapper.readValue(customersJson, new TypeReference<List<Customer>>() {
        });
        customers.forEach(customerService::addCustomer);
        NODE_RULE.refresh();

        //when
        final String inputQuery = "maldonado";
        HttpResponse searchResponse = executeRequest(() ->
                resources.target("/customers")
                        .queryParam("onlyGlobal", "true")
                        .queryParam("input", inputQuery)
                        .request().header("Authorization", "Bearer TOKEN").get());

        //then
        assertThat(searchResponse.getStatus()).isEqualTo(200);
        List<Customer> searchResult = fromJson(searchResponse.getBody(), new TypeReference<List<Customer>>() {
        });
        searchResult.forEach(this::ignoreUniqueIds);
        String expectedSearchResult = readFile("customers_found.json", getClass());
        assertThat(toJson(searchResult))
                .isEqualTo(expectedSearchResult);
    }

    @Test
    public void shouldSuggestByAliasOrName() {
        //given
        customerService.addCustomer(createCustomer("Y Test Com", "A B C"));
        customerService.addCustomer(createCustomer("Y Testing Company", "A B C1"));
        customerService.addCustomer(createCustomer("Test Company", "A B C2"));
        customerService.addCustomer(createCustomer("Company For Testing", "A B C3"));
        NODE_RULE.refresh();

        //when
        PaginatedResult<Customer> suggestTest = customerSearchService.findCustomers("test", null, false, 0, 50);
        PaginatedResult<Customer> suggestTest_ = customerSearchService.findCustomers("test ", null, false, 0, 50);
        PaginatedResult<Customer> suggestYTest = customerSearchService.findCustomers("Y tEst", null, false, 0, 50);
        PaginatedResult<Customer> suggestYTest_ = customerSearchService.findCustomers("Y TesT ", null, false, 0, 50);
        PaginatedResult<Customer> suggestComp = customerSearchService.findCustomers("comP", null, false, 0, 50);
        PaginatedResult<Customer> suggestABC = customerSearchService.findCustomers("A b c", null, false, 0, 50);
        PaginatedResult<Customer> suggestABC_ = customerSearchService.findCustomers("A b c ", null, false, 0, 50);
        PaginatedResult<Customer> suggestABC1 = customerSearchService.findCustomers("A b c1", null, false, 0, 50);

        //then
        assertThat(collectCustomerNames(suggestTest)).containsOnly(
                "Y Test Com",
                "Y Testing Company",
                "Test Company",
                "Company For Testing"
        );
        assertThat(collectCustomerNames(suggestTest_)).containsOnly(
                "Y Test Com",
                "Test Company"
        );
        assertThat(collectCustomerNames(suggestYTest)).containsOnly(
                "Y Test Com",
                "Y Testing Company"
        );
        assertThat(collectCustomerNames(suggestYTest_)).containsOnly(
                "Y Test Com"
        );
        assertThat(collectCustomerNames(suggestComp)).containsOnly(
                "Y Testing Company",
                "Test Company",
                "Company For Testing"
        );
        assertThat(collectCustomerNames(suggestABC)).containsOnly(
                "Y Test Com",
                "Y Testing Company",
                "Test Company",
                "Company For Testing"
        );
        assertThat(collectCustomerNames(suggestABC_)).containsOnly(
                "Y Test Com"
        );
        assertThat(collectCustomerNames(suggestABC1)).containsOnly(
                "Y Testing Company"
        );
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
        NODE_RULE.refresh();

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

    @Test
    public void shouldFilterNameByFirstLetter() throws Exception {
        //given
        customerService.addCustomer(createCustomer("Q Is not Very Popular", "1"));
        customerService.addCustomer(createCustomer("Question starts with q", "2"));
        customerService.addCustomer(createCustomer("$omething $pecial", "3"));
        customerService.addCustomer(createCustomer(" Space in front", "4"));
        NODE_RULE.refresh();

        //when
        PaginatedResult<Customer> startsWithQ = customerSearchService.findCustomers(null, "q", false, 0, 50);
        PaginatedResult<Customer> startsWithQ_ = customerSearchService.findCustomers(null, "Q7", false, 0, 50);
        PaginatedResult<Customer> startsWithSpecialChar = customerSearchService.findCustomers(null, "$pecial", false, 0, 50);
        PaginatedResult<Customer> startsWithSpace = customerSearchService.findCustomers(null, " <-- space", false, 0, 50);
        PaginatedResult<Customer> combinedSearch = customerSearchService.findCustomers("Very", "Q popular", false, 0, 50);

        //then
        assertThat(collectCustomerNames(startsWithQ)).containsOnly(
                "Q Is not Very Popular",
                "Question starts with q"
        );
        assertThat(collectCustomerNames(startsWithQ_)).containsOnly(
                "Q Is not Very Popular",
                "Question starts with q"
        );
        assertThat(collectCustomerNames(startsWithSpecialChar)).containsOnly(
                "$omething $pecial"
        );
        assertThat(collectCustomerNames(startsWithSpace)).containsOnly(
                " Space in front"
        );
        assertThat(collectCustomerNames(combinedSearch)).containsOnly(
                "Q Is not Very Popular"
        );
    }

    @Test
    public void shouldCountGroupedByFirstLetter() {
        //given
        customerService.addCustomer(createCustomer("Abercrombie", "1"));
        customerService.addCustomer(createCustomer("Bubbles", "2"));
        customerService.addCustomer(createCustomer("Cian", "3"));
        customerService.addCustomer(createCustomer("Daft", "4"));
        customerService.addCustomer(createCustomer("Andalusia", "5"));
        NODE_RULE.refresh();

        //when
        List<Bucket> buckets = customerSearchService.aggregateByNameFirstLetter(StringUtils.EMPTY);

        //then
        assertThat(buckets).containsExactly(
                new Bucket("a", 2L),
                new Bucket("b", 1L),
                new Bucket("c", 1L),
                new Bucket("d", 1L)
        );
    }

    @Test
    public void shouldCountGroupedByFirstLetterAndInput() {
        //given
        customerService.addCustomer(createCustomer("Abercrombie Co", "1"));
        customerService.addCustomer(createCustomer("Bubbles", "2"));
        customerService.addCustomer(createCustomer("Cian Co", "3"));
        customerService.addCustomer(createCustomer("Daft Co", "4"));
        customerService.addCustomer(createCustomer("Andalusia", "5"));
        NODE_RULE.refresh();

        //when
        List<Bucket> buckets = customerSearchService.aggregateByNameFirstLetter("co");

        //then
        assertThat(buckets).containsExactly(
                new Bucket("a", 1L),
                new Bucket("c", 1L),
                new Bucket("d", 1L)
        );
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

    private List<String> collectCustomerNames(PaginatedResult<Customer> suggestTest) {
        return suggestTest.getItems().stream()
                .map(Customer::getName)
                .collect(Collectors.toList());
    }

    private Customer ignoreUniqueIds(Customer actual) {
        actual.setCustomerKey("$IGNORED$");
        return actual;
    }
}
