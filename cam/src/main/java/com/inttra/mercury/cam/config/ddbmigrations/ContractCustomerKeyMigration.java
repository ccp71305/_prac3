package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
public class ContractCustomerKeyMigration implements Migration {
    private final CustomerService customerService;
    private final NetworkParticipantServiceClient serviceClient;

    public ContractCustomerKeyMigration(CustomerService customerService, NetworkParticipantServiceClient serviceClient) {
        this.customerService = customerService;
        this.serviceClient = serviceClient;
    }

    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {
        PaginatedScanList<Contract> scan = dynamoDBMapper.scan(Contract.class,
                new DynamoDBScanExpression());

        scan.loadAllResults();
        log.info("Found " + scan.size() + " items.");

        int wcu = get90PercentOfCustomerWCU(client, config);

        for (Contract contract : scan) {
            try {
                log.info("Started processing " + contract);
                if (setKeys(contract)) {
                    dynamoDBMapper.save(contract);
                }
            } catch (ConditionalCheckFailedException e) {
                log.info("Contract outdated, updating fresh one.");
                String freshContract = dynamoDBMapper.load(contract.getUniqueId());
                if (setKeys(contract)) {
                    dynamoDBMapper.save(freshContract);
                }
            }
            log.info("Updated " + contract.getUniqueId());
            Uninterruptibles.sleepUninterruptibly(1000 / wcu, TimeUnit.MILLISECONDS);
        }
        log.info("Done updating contracts.");
    }

    private boolean setKeys(Contract contract) {
        boolean updateRequired = false;
        try {
            List<Commitment> commitments = contract.getCommitments();
            for (Commitment commitment : commitments) {
                Integer accountId = commitment.getAccountId();
                if (accountId == null) {
                    continue;
                }
                Optional<Alias> aliasBetween = serviceClient.getAliasBetween(accountId, contract.getGlobalParticipantId());
                Alias alias = aliasBetween
                        .orElseThrow(() -> new RuntimeException("Cannot find parent alias. " + accountId + " <-> " + contract.getGlobalParticipantId()));
                Optional<Customer> newCustomer = customerService.getByAlias(contract.getGlobalParticipantId(), alias.getAlias());

                if (newCustomer.isPresent()) {
                    commitment.setAccountKey(newCustomer.get().getCustomerKey());
                    updateRequired = true;
                } else {
                    throw new RuntimeException("Not found new customer for id: " + accountId + ", alias: " + alias.getAlias());
                }
            }
        } catch (RuntimeException e) {
            log.error("Unable to migrate contract: " + contract.getUniqueId(), e);
            return false;
        }
        return updateRequired;
    }

    private int get90PercentOfCustomerWCU(AmazonDynamoDB client, DynamoDbConfig config) {
        String tableName = config.getTableName(Contract.class);
        Long writeCapacityUnits = client.describeTable(tableName)
                .getTable().getProvisionedThroughput()
                .getWriteCapacityUnits();
        int floor = (int) (Math.floor(writeCapacityUnits * 0.9));
        return floor == 0 ? 1 : floor;
    }
}
