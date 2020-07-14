package com.inttra.mercury.reportbridge.booking.services;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.dynamodb.BookingStateConverter;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.reportbridge.booking.model.MessageDetail;
import com.inttra.mercury.reportbridge.booking.persistence.BookingFeedDao;
import com.inttra.mercury.reportbridge.common.s3.S3WorkspaceService;
import com.inttra.mercury.reportbridge.config.FeedConfiguration;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

import java.nio.charset.Charset;
import java.time.OffsetDateTime;
import java.util.Date;

@Slf4j
public class BookingFeedService {

    private static final Charset CHARSET_UTF8 = Charset.forName("UTF-8");
    private S3WorkspaceService s3WorkspaceService;
    private BookingFeedDao bookingFeedDao;
    private FeedConfiguration bookingFeedConfiguration;
    private static final ObjectMapper objectMapperForBookingDetail;

    static {
        objectMapperForBookingDetail = configureObjectMapper();
    }


    @Inject
    public BookingFeedService(S3WorkspaceService s3WorkspaceService, BookingFeedDao bookingFeedDao, @Named("Booking") FeedConfiguration bookingFeedConfiguration) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.bookingFeedDao = bookingFeedDao;
        this.bookingFeedConfiguration = bookingFeedConfiguration;
    }


    public boolean processMessage(MessageDetail messageDetail)  {
        log.debug(String.format("processing message: %s", JsonSupport.toJson(messageDetail)));
        log.info(String.format("processing message with BookingId : %s  & sequenceNumber: %s" , messageDetail.getBookingId(), messageDetail.getSequenceNumber()));
        String bookingJsonString = s3WorkspaceService.getContent(bookingFeedConfiguration.getS3BucketName(), messageDetail.getS3FileKey(), CHARSET_UTF8);
        if(Strings.isNullOrEmpty(bookingJsonString)) {
           throw new IllegalArgumentException("Invalid S3 details.");
        }
        BookingDetail bookingDetail = JsonSupport.fromJson(objectMapperForBookingDetail, bookingJsonString, BookingDetail.class);
        validateBookingDetail(messageDetail, bookingDetail);
        Date partitionDate = bookingFeedDao.getPartitionDateForBooking(bookingDetail);
        BookingFeedDetail bookingFeedDetail = new BookingFeedDetail(bookingDetail, partitionDate);
        if(bookingFeedDetail.getBookingDetail().isCoreBooking()) {
            log.info(String.format("Core booking are ignored with bookingId: %s", messageDetail.getBookingId()));
            return true;
        }
        return persistBookingFeedDetail(bookingFeedDetail);
    }

    private boolean persistBookingFeedDetail(BookingFeedDetail bookingFeedDetail) {
        try {
            if (bookingFeedDao.versionIdExist(bookingFeedDetail.getVersionId(), bookingFeedDetail.isNonInttra())) {
                log.info("Booking version already exists: " + bookingFeedDetail.getVersionId());
                return true;
            }
            bookingFeedDao.persistBookingFeedDetail(bookingFeedDetail);
            return true;
        }catch (PersistenceException pEx) {
            log.error("Error during DB operation: " , pEx);
            throw pEx;
        }
    }

    private static ObjectMapper configureObjectMapper() {
        ObjectMapper om = new ObjectMapper();
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        om.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(BookingState.class, new BookingStateConverter());
        module.addDeserializer(OffsetDateTime.class,new OffSetDateTimeDeserializer());
        module.addDeserializer(Contract.class, new ContractDeserializer());
        om.registerModule(module);
        return om;
    }

    private void validateBookingDetail(MessageDetail messageDetail, BookingDetail bookingDetail) {
        if(!messageDetail.getBookingId().equalsIgnoreCase(bookingDetail.getBookingId()) ||
                !messageDetail.getSequenceNumber().equalsIgnoreCase(bookingDetail.getSequenceNumber())) {
            throw new IllegalArgumentException(String.format("BookingId or SequenceNumber from message input does not match booking details." +
                    " BookingId(input): %s , BookingId(bookingdetail) %s , SequenceNumber(input) %s, SequenceNumber(bookingdetail) %s", messageDetail.getBookingId()
                    , bookingDetail.getBookingId(), messageDetail.getSequenceNumber(), bookingDetail.getSequenceNumber()));
        }
    }
}
