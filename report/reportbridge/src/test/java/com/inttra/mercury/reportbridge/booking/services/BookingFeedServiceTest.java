package com.inttra.mercury.reportbridge.booking.services;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.reportbridge.TestSupport;
import com.inttra.mercury.reportbridge.booking.model.MessageDetail;
import com.inttra.mercury.reportbridge.booking.persistence.BookingFeedDao;
import com.inttra.mercury.reportbridge.common.s3.S3WorkspaceService;
import com.inttra.mercury.reportbridge.config.FeedConfiguration;
import com.inttra.mercury.reportbridge.config.FeedInclusionFilter;
import com.inttra.mercury.reportbridge.config.FeedInclusionFilterType;
import com.inttra.mercury.reportbridge.config.SQSConfiguration;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class BookingFeedServiceTest {

  private S3WorkspaceService s3WorkspaceService = mock(S3WorkspaceService.class);
  private BookingFeedDao bookingFeedDao = mock(BookingFeedDao.class);
  private BookingFeedService bookingFeedService;

  @Before
  public void setUp() throws Exception {
    FeedConfiguration feedConfiguration = FeedConfiguration.builder()
            .enabled(true)
            .s3BucketName("testBucket")
            .sqsConfiguration(SQSConfiguration.builder()
                    .name("Booking")
                    .queueUrl("testUrl")
                    .build())
            .feedInclusionFilterEnabled(false)
            .build();
    this.bookingFeedService = new BookingFeedService(s3WorkspaceService, bookingFeedDao, feedConfiguration);
  }

  @Test
  public void processMessage() throws IOException {

    MessageDetail messageDetail = MessageDetail.builder()
            .bookingId("9b7d593289904461a33241e8b7b441c8")
            .sequenceNumber("m_1593612549641_REQUEST_2002941001")
            .s3FileKey("testS3FilePath")
            .build();

    ArgumentCaptor<BookingFeedDetail> argumentCaptor = ArgumentCaptor.forClass(BookingFeedDetail.class);

    String requestJsonString = TestSupport.getResourceAsString("booking/bookingdetail_request.json");
    when(s3WorkspaceService.getContent("testBucket", "testS3FilePath", Charset.forName("UTF-8"))).thenReturn(requestJsonString);
    bookingFeedService.processMessage(messageDetail);
    verify(bookingFeedDao, times(1)).versionIdExist(anyLong(), anyBoolean());
    verify(bookingFeedDao, times(1)).getPartitionDateForBooking(any(BookingDetail.class));
    verify(bookingFeedDao, times(1)).persistBookingFeedDetail(argumentCaptor.capture());

    Assert.assertNotNull(argumentCaptor.getValue());
    Assert.assertNotNull(argumentCaptor.getValue().getBookingPartyList());
    Assert.assertEquals(4, argumentCaptor.getValue().getBookingPartyList().size());

    verify(s3WorkspaceService, times(1)).getContent("testBucket", "testS3FilePath", Charset.forName("UTF-8"));
    verifyNoMoreInteractions(s3WorkspaceService, bookingFeedDao);
  }

  @Test(expected = IllegalArgumentException.class)
  public void processMessageValidate() throws IOException {

    MessageDetail messageDetail = MessageDetail.builder()
            .bookingId("testBookingId")
            .sequenceNumber("testSequenceNumber")
            .s3FileKey("testS3FilePath")
            .build();

    String requestJsonString = TestSupport.getResourceAsString("booking/bookingdetail_request.json");
    when(s3WorkspaceService.getContent("testBucket", "testS3FilePath", Charset.forName("UTF-8"))).thenReturn(requestJsonString);
    bookingFeedService.processMessage(messageDetail);
  }

  /**
   * This method confirm that existing feed process is not disturbed when filter flag is disabled.
   * @throws Exception
   */
  @Test
  public void processMessageWithInclusionFilterDisabled() throws Exception {
    MessageDetail messageDetail = MessageDetail.builder()
            .bookingId("9b7d593289904461a33241e8b7b441c8")
            .sequenceNumber("m_1593612549641_REQUEST_2002941001")
            .s3FileKey("testS3FilePath")
            .build();

    String requestJsonString = TestSupport.getResourceAsString("booking/bookingdetail_request.json");
    when(s3WorkspaceService.getContent("testBucket", "testS3FilePath", Charset.forName("UTF-8"))).thenReturn(requestJsonString);
    bookingFeedService.processMessage(messageDetail);

    verify(s3WorkspaceService, times(1)).getContent("testBucket", "testS3FilePath",  Charset.forName("UTF-8"));
    verify(bookingFeedDao, times(1)).getPartitionDateForBooking(any(BookingDetail.class));
    verify(bookingFeedDao, times(1)).versionIdExist(anyLong(), anyBoolean());
    verify(bookingFeedDao, times(1)).persistBookingFeedDetail(any(BookingFeedDetail.class));
    verifyNoMoreInteractions(s3WorkspaceService, bookingFeedDao);
  }

  /**
   * This method test with Inclusion filter enabled when payload has Web Channel.
   * @throws Exception
   */
  @Test
  public void processMessageWithInclusionFilterEnabled_Web() throws Exception {
    this.bookingFeedService = new BookingFeedService(s3WorkspaceService, bookingFeedDao, getFeedConfigurationwithFilter());

    MessageDetail messageDetail = MessageDetail.builder()
            .bookingId("9b7d593289904461a33241e8b7b441c8")
            .sequenceNumber("m_1593612549641_REQUEST_2002941001")
            .s3FileKey("testS3FilePath")
            .build();

    // Has Channel as Web. So allowed.
    String requestJsonString = TestSupport.getResourceAsString("booking/bookingdetail_request.json");
    when(s3WorkspaceService.getContent("testBucket", "testS3FilePath", Charset.forName("UTF-8"))).thenReturn(requestJsonString);
    bookingFeedService.processMessage(messageDetail);

    verify(s3WorkspaceService, times(1)).getContent("testBucket", "testS3FilePath",  Charset.forName("UTF-8"));
    verify(bookingFeedDao, times(1)).getPartitionDateForBooking(any(BookingDetail.class));
    verify(bookingFeedDao, times(1)).versionIdExist(anyLong(), anyBoolean());
    verify(bookingFeedDao, times(1)).persistBookingFeedDetail(any(BookingFeedDetail.class));
    verifyNoMoreInteractions(s3WorkspaceService, bookingFeedDao);
  }

  /**
   * This method test with Inclusion filter enabled when payload has EDI Channel & SenderID as CU2000.
   * @throws Exception
   */
  @Test
  public void processMessageWithInclusionFilterEnabled_EDI_CU2000() throws Exception {
    this.bookingFeedService = new BookingFeedService(s3WorkspaceService, bookingFeedDao, getFeedConfigurationwithFilter());

    MessageDetail messageDetail = MessageDetail.builder()
            .bookingId("9b7d593289904461a33241e8b7b441c8")
            .sequenceNumber("m_1593612549641_REQUEST_2002941001")
            .s3FileKey("testS3FilePath")
            .build();

    // Has Channel as Web. So allowed.
    String requestJsonString = TestSupport.getResourceAsString("booking/bookingdetail_request_edi_cu2000.json");
    when(s3WorkspaceService.getContent("testBucket", "testS3FilePath", Charset.forName("UTF-8"))).thenReturn(requestJsonString);
    bookingFeedService.processMessage(messageDetail);

    verify(s3WorkspaceService, times(1)).getContent("testBucket", "testS3FilePath",  Charset.forName("UTF-8"));
    verify(bookingFeedDao, times(1)).getPartitionDateForBooking(any(BookingDetail.class));
    verify(bookingFeedDao, times(1)).versionIdExist(anyLong(), anyBoolean());
    verify(bookingFeedDao, times(1)).persistBookingFeedDetail(any(BookingFeedDetail.class));
    verifyNoMoreInteractions(s3WorkspaceService, bookingFeedDao);
  }

  /**
   * This method test with Inclusion filter enabled when payload has EDI Channel & SenderID as CARGOWISE.
   * @throws Exception
   */
  @Test
  public void processMessageWithInclusionFilterEnabled_EDI_CargoWise() throws Exception {
    this.bookingFeedService = new BookingFeedService(s3WorkspaceService, bookingFeedDao, getFeedConfigurationwithFilter());

    MessageDetail messageDetail = MessageDetail.builder()
            .bookingId("9b7d593289904461a33241e8b7b441c8")
            .sequenceNumber("m_1593612549641_REQUEST_2002941001")
            .s3FileKey("testS3FilePath")
            .build();

    // Has Channel as Web. So allowed.
    String requestJsonString = TestSupport.getResourceAsString("booking/bookingdetail_request_edi_cargowise.json");
    when(s3WorkspaceService.getContent("testBucket", "testS3FilePath", Charset.forName("UTF-8"))).thenReturn(requestJsonString);
    bookingFeedService.processMessage(messageDetail);

    verify(s3WorkspaceService, times(1)).getContent("testBucket", "testS3FilePath",  Charset.forName("UTF-8"));
    verify(bookingFeedDao, times(0)).getPartitionDateForBooking(any(BookingDetail.class));
    verify(bookingFeedDao, times(0)).versionIdExist(anyLong(), anyBoolean());
    verify(bookingFeedDao, times(0)).persistBookingFeedDetail(any(BookingFeedDetail.class));
    verifyNoMoreInteractions(s3WorkspaceService, bookingFeedDao);
  }


  private FeedConfiguration getFeedConfigurationwithFilter() {
    FeedInclusionFilter channelFeedFilter = FeedInclusionFilter.builder().filterType(FeedInclusionFilterType.BK_CHANNEL)
            .enabled(true)
            .parameterValues(Arrays.asList("WEB")).build();

    FeedInclusionFilter ediFeedFilter = FeedInclusionFilter.builder().filterType(FeedInclusionFilterType.BK_EDIID)
            .enabled(true)
            .parameterValues(Arrays.asList("CU2000")).build();

    return FeedConfiguration.builder()
            .enabled(true)
            .s3BucketName("testBucket")
            .sqsConfiguration(SQSConfiguration.builder()
                    .name("Booking")
                    .queueUrl("testUrl")
                    .build())
            .feedInclusionFilterEnabled(true)
            .feedInclusionFilterList(Arrays.asList(channelFeedFilter, ediFeedFilter))
            .build();


  }

}
