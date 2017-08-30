package com.inttra.mercury.cam;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.model.*;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;

@Slf4j
public class CreateTableLocalTest {

    /**
     * To bring up local dynamo
     *
     * java -Djava.library.path=./DynamoDBLocal_lib -jar DynamoDBLocal.jar -sharedDb
     */
    public static void main(String[] args) throws Exception {
        AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
                //.withRegion(Regions.US_EAST_1)
                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration("http://localhost:8000", "us-west-2"))
                .build();

        DynamoDB dynamoDB = new DynamoDB(client);

       create(dynamoDB);
       //delete(dynamoDB);
    }

    private static void create(DynamoDB dynamoDB) {
        try {
            System.out.println("Attempting to create table; please wait...");

            // Attributes
            ArrayList<AttributeDefinition> attributeDefinitions = new ArrayList<AttributeDefinition>();
            attributeDefinitions.add(new AttributeDefinition()
                    .withAttributeName("companyId")
                    .withAttributeType("N"));
            attributeDefinitions.add(new AttributeDefinition()
                    .withAttributeName("primaryKey")
                    .withAttributeType("S"));

            // Table key schema
            ArrayList<KeySchemaElement> tableKeySchema = new ArrayList<>();
            tableKeySchema.add(new KeySchemaElement()
                    .withAttributeName("primaryKey")
                    .withKeyType(KeyType.HASH));  //Partition key
            
            // GSI
            GlobalSecondaryIndex companyIdIndex = new GlobalSecondaryIndex()
                    .withIndexName("companyIdIndex")
                    .withProvisionedThroughput(new ProvisionedThroughput()
                            .withReadCapacityUnits((long) 10)
                            .withWriteCapacityUnits((long) 1))
                    .withProjection(new Projection().withProjectionType(ProjectionType.ALL));
            ArrayList<KeySchemaElement> companyIdIndexKeySchema = new ArrayList<>();
            companyIdIndexKeySchema.add(new KeySchemaElement()
                    .withAttributeName("companyId")
                    .withKeyType(KeyType.HASH));  //Partition key
            companyIdIndexKeySchema.add(new KeySchemaElement()
                    .withAttributeName("primaryKey")
                    .withKeyType(KeyType.RANGE));  //Partition key
            companyIdIndex.setKeySchema(companyIdIndexKeySchema);

            // create table using GSI and Hash
            CreateTableRequest createTableRequest = new CreateTableRequest()
                    .withTableName("CamContract")
                    .withProvisionedThroughput(new ProvisionedThroughput()
                            .withReadCapacityUnits((long) 5)
                            .withWriteCapacityUnits((long) 1))
                    .withAttributeDefinitions(attributeDefinitions)
                    .withKeySchema(tableKeySchema)
                    .withGlobalSecondaryIndexes(companyIdIndex);

            Table table = dynamoDB.createTable(createTableRequest);
            table.waitForActive();
            System.out.println("Success.  Table status: "/* + table.getDescription().getTableStatus()*/);

        } catch (Exception e) {
            System.err.println("Unable to create table: ");
            System.err.println(e.getMessage());
        }
    }

    private static void delete(DynamoDB dynamoDB) {
        Table table = dynamoDB.getTable("CamContract");

        try {
            System.out.println("Attempting to delete table; please wait...");
            table.delete();
            table.waitForDelete();
            System.out.print("Success.");
        }
        catch (Exception e) {
            System.err.println("Unable to delete table: ");
            System.err.println(e.getMessage());
        }
    }
}