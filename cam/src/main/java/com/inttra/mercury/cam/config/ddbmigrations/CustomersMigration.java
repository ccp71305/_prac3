package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.config.ElasticSearchConfig;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.AuthClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import com.inttra.mercury.rest.ServiceLocator;
import io.dropwizard.jackson.Jackson;
import io.searchbox.client.JestClient;
import lombok.extern.slf4j.Slf4j;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
public class CustomersMigration implements Migration {
    private final ContainerAllocationConfig appConfig;
    private final NetworkParticipantServiceClient serviceClient;
    private CustomerService customerService;

    public CustomersMigration(ContainerAllocationConfig appConfig) {
        this.appConfig = appConfig;
        ServiceLocator serviceLocator = new ServiceLocator(appConfig);
        Client client = ClientBuilder.newClient();
        AuthClient authClient = new AuthClient(client, serviceLocator);
        serviceClient = new NetworkParticipantServiceClient(client, serviceLocator, authClient);
    }

    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {
        customerService = getCustomerService(dynamoDBMapper);

        if (appConfig.isMigrateExistingCustomers()) {
            log.info("Created write service.");
            int chunk = 100;
            int wcu = get90PercentOfCustomerWCU(client, config);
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
        }

        new ForecastCustomerKeyMigration(customerService, serviceClient).migrate(client, dynamoDBMapper, config);
        new ContractCustomerKeyMigration(customerService, serviceClient).migrate(client, dynamoDBMapper, config);
    }

    private int get90PercentOfCustomerWCU(AmazonDynamoDB client, DynamoDbConfig config) {
        String tableName = config.getTableName(Customer.class);
        Long writeCapacityUnits = client.describeTable(tableName)
                .getTable().getProvisionedThroughput()
                .getWriteCapacityUnits();
        int floor = (int) (Math.floor(writeCapacityUnits * 0.9));
        return floor == 0 ? 1 : floor;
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

    private CustomerService getCustomerService(DynamoDBMapper dynamoDBMapper) {
        CustomerDao dao = new CustomerDao(dynamoDBMapper);

        InttraSecurityContext securityContext = new InttraSecurityContext(() -> null);
        Clock clock = Clock.systemUTC();
        AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        ElasticSearchConfig elasticSearchServiceConfig = appConfig.getElasticSearchServiceConfig();
        final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider, elasticSearchServiceConfig.getRegion(),
                elasticSearchServiceConfig.getService(), () -> LocalDateTime.now(clock));
        final AWSSigningRequestInterceptor requestInterceptor =
                new AWSSigningRequestInterceptor(awsSigner);
        JestClient jestClient = new JestClientBuilder(requestInterceptor, elasticSearchServiceConfig.
                getEndpointUrl()).getJestClient();
        ElasticSearchRepository elasticSearchRepository = new ElasticSearchRepository(jestClient, Jackson.newObjectMapper());
        return new CustomerService(dao, serviceClient, new AuditService(clock, securityContext), securityContext, elasticSearchRepository);
    }
}
