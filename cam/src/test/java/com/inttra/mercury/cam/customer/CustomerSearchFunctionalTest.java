package com.inttra.mercury.cam.customer;

import com.amazonaws.services.kinesis.clientlibrary.lib.worker.Worker;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.core.model.Bucket;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerService;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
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
import static com.jayway.awaitility.Awaitility.await;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class CustomerSearchFunctionalTest extends CustomerTestFixture {

    private CustomerSearchService customerSearchService = injector.getInstance(CustomerSearchService.class);
    private CustomerService customerService = injector.getInstance(CustomerService.class);
    private ObjectMapper objectMapper = injector.getInstance(ObjectMapper.class);

    @Before
    public void setUp() throws Exception {
        super.setUp();

        Executors.newSingleThreadExecutor().submit(injector.getInstance(Worker.class));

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
    public void shouldDeleteCustomer() {
        //given
        Customer customer = customerService.addCustomer(createCustomer("Elite Inc", "EliteIncAlias"));

        //when
        NODE_RULE.refresh();

        resources.target("/customers").path("/" + customer.getCustomerKey()).request()
                .header("Authorization", "Bearer TOKEN")
                .delete();

        NODE_RULE.refresh();

        //then
        Optional<Customer> optionalCustomer = customerService.getByKey(customer.getCustomerKey());
        assertThat(optionalCustomer).isNotPresent();

        await("Customers removed from index").atMost(25, TimeUnit.SECONDS).until(() -> {
            NODE_RULE.refresh();
            List<Customer> indexedCustomers = customerSearchService
                    .findCustomers("Elite", null, false, 0, 50)
                    .getItems();
            return indexedCustomers.isEmpty();
        });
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
