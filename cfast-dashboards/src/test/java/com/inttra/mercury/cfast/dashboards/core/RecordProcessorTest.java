package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.Record;
import com.amazonaws.services.dynamodbv2.streamsadapter.model.RecordAdapter;
import com.amazonaws.services.dynamodbv2.streamsadapter.model.RecordObjectMapper;
import com.amazonaws.services.kinesis.clientlibrary.interfaces.IRecordProcessorCheckpointer;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.ShutdownReason;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;

import static java.util.Arrays.asList;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class RecordProcessorTest {

    private final static String INSERT_RECORD_JSON = "{\"eventID\":\"cc645a7a617f56d10b4a14815fe8a312\",\"eventName\":\"INSERT\",\"eventVersion\":\"1.1\",\"eventSource\":\"aws:dynamodb\",\"awsRegion\":\"us-east-1\",\"dynamodb\":{\"ApproximateCreationDateTime\":1520590800000,\"Keys\":{\"customerKey\":{\"S\":\"test\"}},\"NewImage\":{\"customerKey\":{\"S\":\"test\"},\"aliasKey\":{\"S\":\"test\"},\"parentCustomerKey\":{\"S\":\"test\"}},\"SequenceNumber\":\"246832800000000003125532277\",\"SizeBytes\":59,\"StreamViewType\":\"NEW_AND_OLD_IMAGES\"}}";
    private final static String MODIFY_RECORD_JSON = "{\"eventID\":\"7cc7110508c92ef27173c75aefca07fd\",\"eventName\":\"MODIFY\",\"eventVersion\":\"1.1\",\"eventSource\":\"aws:dynamodb\",\"awsRegion\":\"us-east-1\",\"dynamodb\":{\"ApproximateCreationDateTime\":1520590920000,\"Keys\":{\"customerKey\":{\"S\":\"test\"}},\"NewImage\":{\"customerKey\":{\"S\":\"test\"},\"aliasKey\":{\"S\":\"test2\"},\"parentCustomerKey\":{\"S\":\"test\"}},\"OldImage\":{\"customerKey\":{\"S\":\"test\"},\"aliasKey\":{\"S\":\"test\"},\"parentCustomerKey\":{\"S\":\"test\"}},\"SequenceNumber\":\"246832900000000003125622442\",\"SizeBytes\":105,\"StreamViewType\":\"NEW_AND_OLD_IMAGES\"}}";
    private final static String REMOVE_RECORD_JSON = "{\"eventID\":\"7907dd58aa1ee4edcf0b58c0655a118b\",\"eventName\":\"REMOVE\",\"eventVersion\":\"1.1\",\"eventSource\":\"aws:dynamodb\",\"awsRegion\":\"us-east-1\",\"dynamodb\":{\"ApproximateCreationDateTime\":1520590920000,\"Keys\":{\"customerKey\":{\"S\":\"test\"}},\"OldImage\":{\"customerKey\":{\"S\":\"test\"},\"aliasKey\":{\"S\":\"test2\"},\"parentCustomerKey\":{\"S\":\"test\"}},\"SequenceNumber\":\"246833000000000003125640730\",\"SizeBytes\":60,\"StreamViewType\":\"NEW_AND_OLD_IMAGES\"}}";

    private RecordAdapter createdRecord;
    private RecordAdapter modifiedRecord;
    private RecordAdapter removedRecord;

    @Mock
    private Subscriber<Map<String, AttributeValue>> subscriberMock;
    @Mock
    private IRecordProcessorCheckpointer checkpointerMock;

    @InjectMocks
    private RecordProcessor testInstance;

    @Before
    public void setUp() throws Exception {
        createdRecord = new RecordAdapter(new RecordObjectMapper().readerFor(Record.class).readValue(INSERT_RECORD_JSON.getBytes()));
        modifiedRecord = new RecordAdapter(new RecordObjectMapper().readerFor(Record.class).readValue(MODIFY_RECORD_JSON.getBytes()));
        removedRecord = new RecordAdapter(new RecordObjectMapper().readerFor(Record.class).readValue(REMOVE_RECORD_JSON.getBytes()));
    }

    @Test
    public void shouldProcessCreatedRecords() throws Exception {
        //given
        Map<String, AttributeValue> newImage = createdRecord.getInternalObject().getDynamodb().getNewImage();

        //when
        testInstance.processRecords(asList(createdRecord, modifiedRecord, removedRecord), checkpointerMock);

        //then
        verify(subscriberMock).onAdd(newImage);
        verify(checkpointerMock).checkpoint(createdRecord);
    }

    @Test
    public void shouldProcessRemovedRecords() throws Exception {
        //given
        Map<String, AttributeValue> oldImage = removedRecord.getInternalObject().getDynamodb().getOldImage();

        //when
        testInstance.processRecords(asList(createdRecord, modifiedRecord, removedRecord), checkpointerMock);

        //then
        verify(subscriberMock).onRemove(oldImage);
        verify(checkpointerMock).checkpoint(removedRecord);
    }

    @Test
    public void shouldProcessModifiedRecords() throws Exception {
        //given
        Map<String, AttributeValue> oldImage = modifiedRecord.getInternalObject().getDynamodb().getOldImage();
        Map<String, AttributeValue> newImage = modifiedRecord.getInternalObject().getDynamodb().getNewImage();

        //when
        testInstance.processRecords(asList(createdRecord, modifiedRecord, removedRecord), checkpointerMock);

        //then
        verify(subscriberMock).onUpdate(oldImage, newImage);
        verify(checkpointerMock).checkpoint(modifiedRecord);
    }

    @Test
    public void shouldCloseEmptyShards() throws Exception {
        //when
        testInstance.shutdown(checkpointerMock, ShutdownReason.TERMINATE);

        //then
        verify(checkpointerMock).checkpoint();
    }

}