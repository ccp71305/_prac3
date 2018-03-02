package com.inttra.mercury.cam.stream;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.dynamodbv2.model.Record;
import com.amazonaws.services.dynamodbv2.model.StreamRecord;
import com.amazonaws.services.dynamodbv2.streamsadapter.model.RecordAdapter;
import com.amazonaws.services.kinesis.clientlibrary.interfaces.IRecordProcessorCheckpointer;
import com.inttra.mercury.cam.core.service.es.ElasticSearchIndex;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static com.inttra.mercury.cam.customer.model.Customer.CUSTOMER_KEY;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CustomerRecordProcessorTest {

    private static final String CUSTOMER_KEY_VAL = "0f7e1ce5-f2b5-48b7-b3ad-44905a48ad14";

    @Mock
    private ElasticSearchRepository elasticSearchRepositoryMock;

    @Mock
    private IRecordProcessorCheckpointer checkpointerMock;

    @Captor
    private ArgumentCaptor<RecordAdapter> recordCaptor;

    @InjectMocks
    private CustomerRecordProcessor testInstance;

    @Test
    public void shouldDeleteCustomerFromElasticSearch() throws Exception {
        //given
        RecordAdapter insertedRecord = new RecordAdapter(new Record()
                .withEventName(OperationType.INSERT)
                .withDynamodb(new StreamRecord()
                        .withKeys(Collections.singletonMap(CUSTOMER_KEY, new AttributeValue(CUSTOMER_KEY_VAL)))));

        RecordAdapter removedRecord = new RecordAdapter(new Record()
                .withEventName(OperationType.REMOVE)
                .withDynamodb(new StreamRecord()
                        .withKeys(Collections.singletonMap(CUSTOMER_KEY, new AttributeValue(CUSTOMER_KEY_VAL)))));

        //when
        testInstance.processRecords(asList(insertedRecord, removedRecord), checkpointerMock);

        //then
        verify(checkpointerMock).checkpoint(recordCaptor.capture());

        verify(elasticSearchRepositoryMock).delete(
                eq(ElasticSearchIndex.CUSTOMER.getIndexName()),
                eq(ElasticSearchIndex.CUSTOMER.getIndexType()),
                eq(CUSTOMER_KEY_VAL));

        assertThat(recordCaptor.getValue()).isEqualTo(removedRecord);
    }

    @Test
    public void shouldNotCheckpointRecordIfUnableToProcess() throws Exception {
        //given: 2 times exception, 3rd time success
        willThrow(
                new ElasticSearchRepository.UnableToDeleteException(),
                new ElasticSearchRepository.UnableToDeleteException())
                .willDoNothing()
                .given(elasticSearchRepositoryMock).delete(any(), any(), any());

        RecordAdapter removedRecord = new RecordAdapter(new Record()
                .withEventName(OperationType.REMOVE)
                .withDynamodb(new StreamRecord()
                        .withKeys(Collections.singletonMap(CUSTOMER_KEY, new AttributeValue(CUSTOMER_KEY_VAL)))));

        //when
        testInstance.processRecords(singletonList(removedRecord), checkpointerMock);

        //then
        verify(elasticSearchRepositoryMock, times(3)).delete(
                eq(ElasticSearchIndex.CUSTOMER.getIndexName()),
                eq(ElasticSearchIndex.CUSTOMER.getIndexType()),
                eq(CUSTOMER_KEY_VAL));

        verify(checkpointerMock).checkpoint(recordCaptor.capture());

        assertThat(recordCaptor.getValue()).isEqualTo(removedRecord);
    }

    @Test
    public void shouldSkipPreviouslyDeletedRecords() throws Exception {
        //given
        willThrow(new ElasticSearchRepository.UnableToDeleteException(HttpStatus.SC_NOT_FOUND))
                .given(elasticSearchRepositoryMock).delete(any(), any(), any());

        RecordAdapter removedRecord = new RecordAdapter(new Record()
                .withEventName(OperationType.REMOVE)
                .withDynamodb(new StreamRecord()
                        .withKeys(Collections.singletonMap(CUSTOMER_KEY, new AttributeValue(CUSTOMER_KEY_VAL)))));

        //when
        testInstance.processRecords(singletonList(removedRecord), checkpointerMock);

        //then
        verify(elasticSearchRepositoryMock).delete(
                eq(ElasticSearchIndex.CUSTOMER.getIndexName()),
                eq(ElasticSearchIndex.CUSTOMER.getIndexType()),
                eq(CUSTOMER_KEY_VAL));

        verify(checkpointerMock).checkpoint(recordCaptor.capture());

        assertThat(recordCaptor.getValue()).isEqualTo(removedRecord);
    }

}