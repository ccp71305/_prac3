package com.inttra.mercury.reportbridge.booking;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.reportbridge.TestSupport;
import com.inttra.mercury.reportbridge.booking.model.MessageDetail;
import com.inttra.mercury.reportbridge.booking.services.BookingFeedService;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class BookingFeedProcessorTaskTest {

  private ExecutorService executorService = Executors.newSingleThreadExecutor();
  private BookingFeedService bookingFeedService = mock(BookingFeedService.class);
  private Consumer<Message> consumer = mock(Consumer.class);
  private BookingFeedProcessorTask bookingFeedProcessorTask;

  @Before
  public void setUp() throws Exception {
    this.bookingFeedProcessorTask = new BookingFeedProcessorTask(executorService, bookingFeedService);
  }

  @Test
  public void process() throws IOException, ExecutionException, InterruptedException {
    String sqsMessageString = TestSupport.getResourceAsString("booking/sqsmessage.json");
    Message sqsMessage = JsonSupport.fromJson(sqsMessageString, Message.class);
    List<Message> messageList = Arrays.asList(sqsMessage, sqsMessage, sqsMessage, sqsMessage, sqsMessage);
    bookingFeedProcessorTask.process(messageList, consumer).get();
    verify(bookingFeedService, times(5)).processMessage(any(MessageDetail.class));
    verify(consumer, times(5)).accept(any(Message.class));
    verifyNoMoreInteractions(bookingFeedService, consumer);
  }
}
