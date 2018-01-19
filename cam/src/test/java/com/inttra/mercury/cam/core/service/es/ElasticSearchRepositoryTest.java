package com.inttra.mercury.cam.core.service.es;

import com.inttra.mercury.cam.core.model.PaginatedResult;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import io.dropwizard.jackson.Jackson;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

public class ElasticSearchRepositoryTest {
    public static final String INDEX_NAME = "customers";
    public static final String INDEX_TYPE = "customer";

    @ClassRule
    public static ElasticSearchNodeRule NODE_RULE = new ElasticSearchNodeRule();

    private ElasticSearchRepository repository;

    @Before
    public void setUp() throws IOException, InterruptedException {
        repository = new ElasticSearchRepository(NODE_RULE.client(), Jackson.newObjectMapper());
    }

    @Test
    public void testDocumentSubmit() throws IOException {
        //given
        Customer customer = createCustomer();
        customer.setCustomerKey("someKey");

        //when
        repository.submit(INDEX_NAME, INDEX_TYPE, customer);

        NODE_RULE.refresh();

        PaginatedResult<Customer> customers = repository.search(INDEX_NAME, INDEX_TYPE,
                getAllQuery().toString(), Customer.class);

        //then
        assertThat(customers.getItems()).hasSize(1);
        assertThat(customers.getCount()).isEqualTo(1);
        assertThat(customers.getItems().get(0)).isEqualTo(customer);
    }

    private SearchSourceBuilder getAllQuery() {
        return new SearchSourceBuilder().query(
                QueryBuilders.boolQuery()
                        .must(QueryBuilders
                                .matchAllQuery())
        );
    }

    private Customer createCustomer() {
        return Customer.builder()
                .globalManagingParticipantId(10)
                .name("Mitsubishi JP")
                .alias("MITSUBISHIJP")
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
}
