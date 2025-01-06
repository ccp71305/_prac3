package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DeleteTablesTest {/*

    @Test
    public void testDeleteTables() throws Exception {
        Bootstrap<BookingConfig> bootstrap = mock(Bootstrap.class);
        Namespace namespace = mock(Namespace.class);
        BookingConfig bookingConfig = mock(BookingConfig.class);
        AmazonDynamoDB amazonDynamoDB = mock(AmazonDynamoDB.class);
        DeleteTables deleteTables = new DeleteTables();
        DynamoDBMapper dynamoDBMapper = mock(DynamoDBMapper.class);
        DynamoDBTableMapper dynamoDBTableMapper = mock(DynamoDBTableMapper.class);
        try (MockedStatic<DynamoSupport> dynamoSupport = Mockito.mockStatic(DynamoSupport.class)) {
            dynamoSupport.when(() -> DynamoSupport.newClient(Mockito.any(DynamoDbConfig.class))).thenReturn(amazonDynamoDB);
            dynamoSupport.when(() -> DynamoSupport.newMapper(Mockito.any(), Mockito.any())).thenReturn(dynamoDBMapper);
            when(dynamoDBMapper.newTableMapper(Mockito.any())).thenReturn(dynamoDBTableMapper);
            when(dynamoDBTableMapper.describeTable()).thenReturn(Mockito.mock(TableDescription.class));
            when(dynamoDBTableMapper.deleteTableIfExists()).thenReturn(true);
        }
        deleteTables.run(bootstrap,namespace,bookingConfig);

    }
*/
}
