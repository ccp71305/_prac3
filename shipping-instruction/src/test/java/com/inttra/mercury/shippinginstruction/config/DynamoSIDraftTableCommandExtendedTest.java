package com.inttra.mercury.shippinginstruction.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbGsiConfig;
import com.inttra.mercury.shippinginstruction.model.dynamodb.DynamoDBSIDraft;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Extended branch coverage tests for {@link DynamoSIDraftTableCommand}.
 *
 * Scenarios covered:
 * 1. Known table name with null GSIs (empty list path).
 * 2. Known table name with non-empty GSIs (index creation path).
 * 3. Unknown table name (warning path).
 */
class DynamoSIDraftTableCommandExtendedTest {

    @Test
    @DisplayName("Run should invoke table + GSI creation for known tables and skip unknown")
    void testRunBranches() throws InterruptedException {
        // Local mock instances (manual to avoid extension dependency)
        Bootstrap<SIApplicationConfig> bt = Mockito.mock(Bootstrap.class);
        Namespace ns = Mockito.mock(Namespace.class);
        SIApplicationConfig appCfg = Mockito.mock(SIApplicationConfig.class);
        DynamoDbConfig dynCfg = Mockito.mock(DynamoDbConfig.class);
        DynamoDbTableCreationCommandConfig cfgKnownNoGsi = Mockito.mock(DynamoDbTableCreationCommandConfig.class);
        DynamoDbTableCreationCommandConfig cfgKnownWithGsi = Mockito.mock(DynamoDbTableCreationCommandConfig.class);
        DynamoDbTableCreationCommandConfig cfgUnknown = Mockito.mock(DynamoDbTableCreationCommandConfig.class);
        DynamoDbGsiConfig gsiCfg = Mockito.mock(DynamoDbGsiConfig.class);
        CommandWrapper cmd = Mockito.spy(new CommandWrapper());

        // Application config base wiring
        Mockito.doReturn(dynCfg).when(appCfg).getDynamoDbConfig();
        Mockito.doReturn("int").when(dynCfg).getEnvironment();
        Mockito.doReturn("us-east-1").when(dynCfg).getSigningRegion();
        Mockito.doReturn("https://dynamodb.mock").when(dynCfg).getRegionEndpoint();

        // Table config 1: known table, no GSIs
        Mockito.doReturn(DynamoDBSIDraft.TABLE_NAME).when(cfgKnownNoGsi).getTableName();
        Mockito.doReturn(null).when(cfgKnownNoGsi).getGlobalSecondaryIndexes();
        Mockito.doReturn(10L).when(cfgKnownNoGsi).getReadThroughput();
        Mockito.doReturn(5L).when(cfgKnownNoGsi).getWriteThroughput();

        // Table config 2: known table, with one GSI
        Mockito.doReturn(DynamoDBSIDraft.TABLE_NAME).when(cfgKnownWithGsi).getTableName();
        Mockito.doReturn(List.of(gsiCfg)).when(cfgKnownWithGsi).getGlobalSecondaryIndexes();
        Mockito.doReturn(15L).when(cfgKnownWithGsi).getReadThroughput();
        Mockito.doReturn(7L).when(cfgKnownWithGsi).getWriteThroughput();

        // Table config 3: unknown table name
        Mockito.doReturn("UNKNOWN_TABLE").when(cfgUnknown).getTableName();

        // Provide list containing all three entries
        Mockito.doReturn(List.of(cfgKnownNoGsi, cfgKnownWithGsi, cfgUnknown)).when(appCfg).getDynamoDbTableConfig();

        // Execute
        cmd.run(bt, ns, appCfg);

        // Verify table creation called twice (for two known table configs)
        verify(cmd, times(2)).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());
        // Verify GSI creation called once (only for config with non-empty GSI list)
        verify(cmd, times(1)).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());
    }

    /**
     * Wrapper overriding heavy AWS interaction methods to avoid real client
     * creation and networking; execute is overridden to invoke supplied lambda
     * with null placeholders since overridden methods ignore arguments.
     */
    static class CommandWrapper extends DynamoSIDraftTableCommand {
        @Override
        protected void execute(Command command, DynamoDbConfig dynamoDbConfig) throws InterruptedException {
            // Directly invoke with nulls; branch logic relies only on overridden methods
            command.run(null, null);
        }

        @Override
        protected void createTableAndWaitUntilActive(AmazonDynamoDB c, DynamoDBMapper m, Class clazz, Long r, Long w,
                List<DynamoDbGsiConfig> gsi) {
            // no-op for test
        }

        @Override
        protected void createGlobalSecondaryIndexesIfNotExist(List<DynamoDbGsiConfig> g, AmazonDynamoDB c,
                DynamoDBMapper m, Class clazz) {
            // no-op for test
        }
    }
}
