package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.google.common.util.concurrent.Uninterruptibles;
import com.google.gson.JsonObject;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.config.DynamoDbUtilities;
import com.inttra.mercury.cam.config.ElasticSearchConfig;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchIndex;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.AuthClient;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import com.inttra.mercury.rest.ServiceLocator;
import io.dropwizard.jackson.Jackson;
import io.searchbox.action.GenericResultAbstractAction;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.CreateIndex;
import io.searchbox.indices.DeleteIndex;
import io.searchbox.indices.aliases.GetAliases;
import io.searchbox.indices.mapping.PutMapping;
import lombok.extern.slf4j.Slf4j;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
public class CustomersMigration implements Migration {
    private final ContainerAllocationConfig appConfig;
    private final NetworkParticipantServiceClient serviceClient;
    private final GeographyClient geographyClient;
    private CustomerService customerService;
    private JestClient jestClient;

    public CustomersMigration(ContainerAllocationConfig appConfig) {
        this.appConfig = appConfig;
        ServiceLocator serviceLocator = new ServiceLocator(appConfig);
        Client client = ClientBuilder.newClient();
        AuthClient authClient = new AuthClient(client, serviceLocator);
        serviceClient = new NetworkParticipantServiceClient(client, serviceLocator, authClient);
        geographyClient = new GeographyClient(client, serviceLocator, authClient);
    }

    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {
        initServices(dynamoDBMapper);

        if (appConfig.isResetElasticSearchIndex()) {
            resetElasticSearch();
        }

        log.info("Skipping: " + appConfig.isSkipAllMigrations());
        if (!appConfig.isSkipAllMigrations()) {
            log.info("Created write service.");
            int chunk = 100;
            int wcu = DynamoDbUtilities.get90PercentOfWCUFor(Customer.class, client, config);
            log.info("Using WCU: " + wcu);
            log.info("Using chunks: " + chunk);

            for (int from = 0; from < Integer.MAX_VALUE; from += chunk) {
                log.info("Processing " + from + ", " + (from + chunk));
                List<Customer> customers = serviceClient.getCustomers(from, chunk);
                log.info("Fetched chunk of size: " + customers.size());

                if (customers.isEmpty()) {
                    break;
                }
                saveCustomers(customers, wcu);
            }
            log.info("Complete.");

            new ForecastCustomerKeyMigration(customerService, serviceClient).migrate(client, dynamoDBMapper, config);
            new ContractCustomerKeyMigration(customerService, serviceClient).migrate(client, dynamoDBMapper, config);
        }
    }

    private void resetElasticSearch() {
        GetAliases getAliases = new GetAliases.Builder().build();
        JestResult result = jestExecute(getAliases);
        JsonObject customerIndex = result.getJsonObject().getAsJsonObject(ElasticSearchIndex.CUSTOMER.getIndexName());
        log.info("Customers index exists: " + customerIndex);
        if (customerIndex != null) {
            log.info("Deleting existing index");
            DeleteIndex cleanIndex = new DeleteIndex.Builder(ElasticSearchIndex.CUSTOMER.getIndexName())
                    .build();
            JestResult indexCleanupResult = jestExecute(cleanIndex);
            log.info("Existing index removed: " + indexCleanupResult.isSucceeded());
        }

        log.info("Creating index");
        CreateIndex createIndex = new CreateIndex.Builder(ElasticSearchIndex.CUSTOMER.getIndexName())
                .build();
        JestResult createIndexResult = jestExecute(createIndex);
        log.info("Index created: " + createIndexResult.isSucceeded());


        log.info("Create mapping");
        String mapping = getMappingStr();
        PutMapping putMapping = new PutMapping.Builder(ElasticSearchIndex.CUSTOMER.getIndexName(),
                ElasticSearchIndex.CUSTOMER.getIndexType(),
                mapping).build();
        JestResult mappingResult = jestExecute(putMapping);
        log.info("Mapping created." + mappingResult.isSucceeded());
    }

    private String getMappingStr() {
        try {
            return Resources.toString(Resources.getResource("es/customer-type-mapping.json"), Charsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private JestResult jestExecute(GenericResultAbstractAction action) {
        try {
            JestResult execute = jestClient.execute(action);
            if (!execute.isSucceeded()) {
                throw new RuntimeException("Jest op is not successful: " + execute.getErrorMessage());
            }
            return execute;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveCustomers(List<Customer> customers, int wcu) {
        for (Customer customer : customers) {
            Optional<Customer> customerByAlias = customerService.getByAlias(customer.getGlobalManagingParticipantId(), customer.getAlias());
            if (!customerByAlias.isPresent()) {
                log.info("Saving new customer: " + customer);
                if (customer.getParentCustomerParticipantId() != null) {
                    Optional<Alias> aliasBetween = serviceClient.getAliasBetween(customer.getParentCustomerParticipantId(), customer.getGlobalManagingParticipantId());
                    Alias alias = aliasBetween
                            .orElseThrow(() -> new RuntimeException("Cannot find parent alias. " + customer.getParentCustomerParticipantId() + " <-> " + customer.getGlobalManagingParticipantId()));
                    Optional<Customer> parentByAlias = customerService.getByAlias(customer.getGlobalManagingParticipantId(), alias.getAlias());
                    Customer parentCustomer = parentByAlias.orElseThrow(() -> new RuntimeException("Parent with alias " + alias.getAlias() + " does not exist."));
                    customer.setParentCustomerKey(parentCustomer.getCustomerKey());
                    customer.setParentCustomerName(parentCustomer.getName());
                }
                Customer savedCustomer = customerService.addCustomer(customer);
                log.info("Success " + savedCustomer.getAlias() + " -> " + savedCustomer.getCustomerKey());
            }
            Uninterruptibles.sleepUninterruptibly(1000 / wcu, TimeUnit.MILLISECONDS);
        }
    }

    private void initServices(DynamoDBMapper dynamoDBMapper) {
        CustomerDao dao = new CustomerDao(dynamoDBMapper);

        InttraSecurityContext securityContext = new InttraSecurityContext(() -> null);
        Clock clock = Clock.systemUTC();
        AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        ElasticSearchConfig elasticSearchServiceConfig = appConfig.getElasticSearchServiceConfig();
        final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider, elasticSearchServiceConfig.getRegion(),
                elasticSearchServiceConfig.getService(), () -> LocalDateTime.now(clock));
        final AWSSigningRequestInterceptor requestInterceptor =
                new AWSSigningRequestInterceptor(awsSigner);
        jestClient = new JestClientBuilder(requestInterceptor, elasticSearchServiceConfig.
                getEndpointUrl()).getJestClient();
        ElasticSearchRepository elasticSearchRepository = new ElasticSearchRepository(jestClient, Jackson.newObjectMapper());
        customerService = new CustomerService(dao, serviceClient, new AuditService(clock, securityContext), securityContext, elasticSearchRepository, new CachingCompanyToParticipantResolver(serviceClient), geographyClient);
    }
}
