package com.inttra.mercury.registration.archive;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.kms.model.NotFoundException;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.registration.archive.util.JsonSupport;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ProcessorTest {

  private Processor processor;

  private static final String S3_BUCKET_NAME = "testBucketName";
  private Table dynamoDBTable;
  private AmazonS3 s3;
  private Context lambdaContext;

  @Before
  public void setUp() throws Exception {
    dynamoDBTable = mock(Table.class);
    s3 = mock(AmazonS3.class);
    processor = new Processor(dynamoDBTable, s3, S3_BUCKET_NAME);
    lambdaContext = mock(Context.class);
  }

  @Test
  public void handleRequest() throws IOException {
    DynamodbEvent dynamodbEvent = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
    String registrationString = ResourceHelper.getResourceAsString("registration.json");
    when(dynamoDBTable.getItem(any(GetItemSpec.class))).thenReturn(Item.fromJSON(registrationString));
    processor.handleRequest(dynamodbEvent, lambdaContext);
    verify(dynamoDBTable, times(1)).getItem(any(GetItemSpec.class));
    verify(s3, times(1)).putObject(eq(S3_BUCKET_NAME), anyString(), anyString());
    verifyNoMoreInteractions(dynamoDBTable, s3);
  }

  @Test(expected = NotFoundException.class)
  public void handleRequest_Exception1() throws IOException {
    DynamodbEvent dynamodbEvent = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
    when(dynamoDBTable.getItem(any(GetItemSpec.class))).thenReturn(null);
    processor.handleRequest(dynamodbEvent, lambdaContext);
  }

  @Test(expected = IllegalStateException.class)
  public void handleRequest_Exception2() throws IOException {
    DynamodbEvent dynamodbEvent = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
    when(dynamoDBTable.getItem(any(GetItemSpec.class))).thenThrow(new RuntimeException("Test exception"));
    processor.handleRequest(dynamodbEvent, lambdaContext);
  }
}
