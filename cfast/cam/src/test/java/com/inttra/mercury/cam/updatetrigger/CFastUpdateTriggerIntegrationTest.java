package com.inttra.mercury.cam.updatetrigger;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.DescribeStreamRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeStreamResult;
import com.amazonaws.services.dynamodbv2.model.GetRecordsRequest;
import com.amazonaws.services.dynamodbv2.model.GetRecordsResult;
import com.amazonaws.services.dynamodbv2.model.GetShardIteratorRequest;
import com.amazonaws.services.dynamodbv2.model.GetShardIteratorResult;
import com.amazonaws.services.dynamodbv2.model.ListStreamsRequest;
import com.amazonaws.services.dynamodbv2.model.ListStreamsResult;
import com.amazonaws.services.dynamodbv2.model.Record;
import com.amazonaws.services.dynamodbv2.model.Shard;
import com.amazonaws.services.dynamodbv2.model.ShardIteratorType;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.customer.model.CustomerReference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cfast.updatetrigger.CFastUpdateTrigger;
import com.inttra.mercury.cfast.updatetrigger.TriggerResponse;
import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class CFastUpdateTriggerIntegrationTest extends TestDataContext {

    private static final String FORECAST_TABLE_NAME = "test_" + Forecast.TABLE_NAME;
    private static final String CONTRACT_TABLE_NAME = "test_" + Contract.TABLE_NAME;

    @Test
    public void shouldInsertCustomerReferenceOnForecastCreation() {
        // given
        String customerKey = "somecustomerkey";

        Forecast forecast = createForecast(customerKey);
        forecastDao.save(forecast);

        //when
        DynamodbEvent dynamodbEvent = generateEventFromStreamRecords(FORECAST_TABLE_NAME);
        TriggerResponse response = new CFastUpdateTrigger(dbMapper).handleRequest(dynamodbEvent, mock(Context.class));

        // then
        assertThat(response.getStatusCode()).isEqualTo(200);

        List<CustomerReference> result = findReferences(customerKey);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCustomerId()).isEqualTo(customerKey);
    }

    @Test
    public void shouldDeleteCustomerReferenceOnForecastDeletion() {
        // given
        String customerKey = "somecustomerkey";

        Forecast forecast = createForecast(customerKey);
        Forecast savedForecast = forecastDao.save(forecast);
        forecastDao.delete(savedForecast.getUniqueId());

        //when
        DynamodbEvent dynamodbEvent = generateEventFromStreamRecords(FORECAST_TABLE_NAME);
        TriggerResponse response = new CFastUpdateTrigger(dbMapper).handleRequest(dynamodbEvent, mock(Context.class));

        // then
        assertThat(response.getStatusCode()).isEqualTo(200);

        List<CustomerReference> result = findReferences(customerKey);

        assertThat(result).isEmpty();
    }

    @Test
    public void shouldUpdateCustomerReferenceOnForecastModification() {
        String customerKeyInitial = "somecustomerkey";
        String customerKeyUpdated = "somecustomerkey_updated";

        // given
        Forecast forecast = createForecast(customerKeyInitial);
        forecast = forecastDao.save(forecast);
        forecast = forecastDao.findOne(forecast.getUniqueId()).get();
        forecast.getDetails().setCustomerKey(customerKeyUpdated);
        forecastDao.save(forecast);

        //when
        DynamodbEvent dynamodbEvent = generateEventFromStreamRecords(FORECAST_TABLE_NAME);
        TriggerResponse response = new CFastUpdateTrigger(dbMapper).handleRequest(dynamodbEvent, mock(Context.class));

        // then
        assertThat(response.getStatusCode()).isEqualTo(200);

        assertThat(findReferences(customerKeyInitial)).isEmpty();
        assertThat(findReferences(customerKeyUpdated)).hasSize(1);
    }

    @Test
    public void shouldCreateCustomerReferenceOnContractCreation() {
        String customerKey1 = "someCustomerKey1";
        String customerKey2 = "someCustomerKey2";

        //given
        Contract contract = createContract();
        contract.setCommitments(asList(createCommitment(customerKey1), createCommitment(customerKey2)));
        contract = contractDao.save(contract);

        //when
        DynamodbEvent dynamodbEvent = generateEventFromStreamRecords(CONTRACT_TABLE_NAME);
        TriggerResponse response = new CFastUpdateTrigger(dbMapper).handleRequest(dynamodbEvent, mock(Context.class));

        //then
        assertThat(response.getStatusCode()).isEqualTo(200);

        assertThat(findReferences(customerKey1)).hasSize(1);
        assertThat(findReferences(customerKey2)).hasSize(1);
    }

    @Test
    public void shouldDeleteCustomerReferencesOnContractDeletion() {
        String customerKey1 = "someCustomerKey1";
        String customerKey2 = "someCustomerKey2";

        //given
        Contract contract = createContract();
        contract.setCommitments(asList(createCommitment(customerKey1), createCommitment(customerKey2)));
        contract = contractDao.save(contract);
        contractDao.delete(contract.getUniqueId());

        //when
        DynamodbEvent dynamodbEvent = generateEventFromStreamRecords(CONTRACT_TABLE_NAME);
        TriggerResponse response = new CFastUpdateTrigger(dbMapper).handleRequest(dynamodbEvent, mock(Context.class));

        //then
        assertThat(response.getStatusCode()).isEqualTo(200);

        assertThat(findReferences(customerKey1)).isEmpty();
        assertThat(findReferences(customerKey2)).isEmpty();
    }

    @Test
    public void shouldUpdateCustomerReferencesOnContractModification() {
        String customerKey1 = "someCustomerKey1";
        String customerKey2 = "someCustomerKey2";
        String customerKey3 = "someCustomerKey3";
        String customerKey4 = "someCustomerKey4";

        //given
        Contract contract = createContract();
        contract.setCommitments(asList(createCommitment(customerKey1), createCommitment(customerKey2)));
        contract = contractDao.save(contract);

        contract.setCommitments(asList(createCommitment(customerKey2), createCommitment(customerKey3), createCommitment(customerKey4)));
        contractDao.save(contract);

        //when
        DynamodbEvent dynamodbEvent = generateEventFromStreamRecords(CONTRACT_TABLE_NAME);
        TriggerResponse response = new CFastUpdateTrigger(dbMapper).handleRequest(dynamodbEvent, mock(Context.class));

        //then
        assertThat(response.getStatusCode()).isEqualTo(200);

        assertThat(findReferences(customerKey1)).isEmpty();
        assertThat(findReferences(customerKey2)).hasSize(1);
        assertThat(findReferences(customerKey3)).hasSize(1);
        assertThat(findReferences(customerKey4)).hasSize(1);
    }

    @Test
    public void shouldUpdateCustomerReferencesOnPreBasketContractModification() {
        String customerKey1 = "someCustomerKey1";
        String customerKey2 = "someCustomerKey2";
        String customerKey3 = "someCustomerKey3";
        String customerKey4 = "someCustomerKey4";

        //given
        Contract contract = createContract();
        contract.setCommitments(asList(createPreBasketCommitment(customerKey1), createPreBasketCommitment(customerKey2)));
        contract = contractDao.save(contract);

        contract.setCommitments(asList(createPreBasketCommitment(customerKey2), createPreBasketCommitment(customerKey3), createPreBasketCommitment(customerKey4)));
        contractDao.save(contract);

        //when
        DynamodbEvent dynamodbEvent = generateEventFromStreamRecords(CONTRACT_TABLE_NAME);
        TriggerResponse response = new CFastUpdateTrigger(dbMapper).handleRequest(dynamodbEvent, mock(Context.class));

        //then
        assertThat(response.getStatusCode()).isEqualTo(200);

        assertThat(findReferences(customerKey1)).isEmpty();
        assertThat(findReferences(customerKey2)).hasSize(1);
        assertThat(findReferences(customerKey3)).hasSize(1);
        assertThat(findReferences(customerKey4)).hasSize(1);
    }

    private Forecast createForecast(String customerKey) {
        final Forecast forecast = new Forecast();
        forecast.setUniqueId(new RandomIdFactory().get());
        forecast.setDetails(new ForecastDetails());

        forecast.getDetails().setCustomerKey(customerKey);
        return forecast;
    }

    private List<CustomerReference> findReferences(String customerKey) {
        final DynamoDBQueryExpression<CustomerReference> queryExpression = new DynamoDBQueryExpression<CustomerReference>()
                .withIndexName(CustomerReference.CUSTOMER_ID_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression("customerId = :customerKey")
                .withExpressionAttributeValues(singletonMap(":customerKey", new AttributeValue(customerKey)));

        PaginatedQueryList<CustomerReference> result = dbMapper.query(CustomerReference.class, queryExpression);
        result.loadAllResults();
        return result;
    }

    private GetShardIteratorResult getShardIterator(String tableName) {
        String streamArn = getStreamArn(tableName);

        DescribeStreamResult describeStreamResult = dynamoDB.getAmazonDynamoDBStreams()
                .describeStream(new DescribeStreamRequest().withStreamArn(streamArn));

        Shard shard = describeStreamResult.getStreamDescription().getShards().get(0);
        GetShardIteratorRequest getShardIteratorRequest = new GetShardIteratorRequest();

        getShardIteratorRequest.setShardId(shard.getShardId());
        getShardIteratorRequest.setStreamArn(streamArn);
        getShardIteratorRequest.setShardIteratorType(ShardIteratorType.TRIM_HORIZON);

        return dynamoDB.getAmazonDynamoDBStreams().getShardIterator(getShardIteratorRequest);
    }

    private String getStreamArn(String tableName) {
        ListStreamsResult listStreamsResult = dynamoDB.getAmazonDynamoDBStreams()
                .listStreams(new ListStreamsRequest().withTableName(tableName));

        return listStreamsResult.getStreams().get(0).getStreamArn();
    }

    private DynamodbEvent mapToDynamodbEvent(List<Record> records, String streamArn) {
        List<DynamodbEvent.DynamodbStreamRecord> streamRecords = records.stream().map(record -> {
            DynamodbEvent.DynamodbStreamRecord streamRecord = new DynamodbEvent.DynamodbStreamRecord();
            streamRecord.setEventName(record.getEventName());
            streamRecord.setEventSourceARN(streamArn);
            streamRecord.setDynamodb(record.getDynamodb());
            return streamRecord;
        }).collect(Collectors.toList());

        DynamodbEvent dynamodbEvent = new DynamodbEvent();
        dynamodbEvent.setRecords(streamRecords);
        return dynamodbEvent;
    }

    private DynamodbEvent generateEventFromStreamRecords(String tableName) {
        GetShardIteratorResult shardIterator = getShardIterator(tableName);
        GetRecordsRequest getRecordsRequest = new GetRecordsRequest();
        getRecordsRequest.setShardIterator(shardIterator.getShardIterator());
        GetRecordsResult recordsResult = dynamoDB.getAmazonDynamoDBStreams().getRecords(getRecordsRequest);

        return mapToDynamodbEvent(recordsResult.getRecords(), getStreamArn(tableName));
    }

    private Commitment createCommitment(String customerKey) {
        Commitment commitment = new Commitment();
        commitment.setRateType(RateType.NAC);
        commitment.setAccounts(Stream.of(Account.builder().key(customerKey).build()).collect(Collectors.toList()));
        return commitment;
    }

    private Commitment createPreBasketCommitment(String customerKey) {
        Commitment commitment = new Commitment();
        commitment.setRateType(RateType.NAC);
        commitment.setAccountKey(customerKey);
        return commitment;
    }
}


