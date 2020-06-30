package com.inttra.mercury.reportbridge.booking.services;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.dynamodb.BookingStateConverter;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.reportbridge.booking.model.MessageDetail;
import com.inttra.mercury.reportbridge.booking.persistence.BookingFeedDao;
import com.inttra.mercury.reportbridge.common.s3.S3WorkspaceService;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

import java.nio.charset.Charset;
import java.time.OffsetDateTime;

@Slf4j
public class BookingFeedService {

    public static final Charset CHARSET_UTF8 = Charset.forName("UTF-8");
    private S3WorkspaceService s3WorkspaceService;
    private BookingFeedDao bookingFeedDao;
    private static final ObjectMapper objectMapperForBookingDetail;

    static {
        objectMapperForBookingDetail = configureObjectMapper();
    }


    @Inject
    public BookingFeedService(S3WorkspaceService s3WorkspaceService, BookingFeedDao bookingFeedDao ) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.bookingFeedDao = bookingFeedDao;
    }

    public boolean processMessage(MessageDetail messageDetail)  {
        log.debug(String.format("processing message: %s", JsonSupport.toJson(messageDetail)));
        if(messageDetail.isCoreBooking()) {
            log.info(String.format("Core booking are ignored with bookingId: %s", messageDetail.getBookingId()));
            return true;
        }

        String bookingJsonString = s3WorkspaceService.getContent(messageDetail.getS3BucketName(), messageDetail.getS3FileKey(), CHARSET_UTF8);
        if(Strings.isNullOrEmpty(bookingJsonString)) {
           throw new IllegalArgumentException("Invalid S3 details.");
        }
        BookingDetail bookingDetail = JsonSupport.fromJson(objectMapperForBookingDetail, bookingJsonString, BookingDetail.class);
        BookingFeedDetail bookingFeedDetail = new BookingFeedDetail(bookingDetail);
        return persistBookingFeedDetail(bookingFeedDetail);
    }

    private boolean persistBookingFeedDetail(BookingFeedDetail bookingFeedDetail) {
        try {
            if (bookingFeedDao.versionIdExist(bookingFeedDetail.getBookingVersion().getVersionId())) {
                throw new IllegalArgumentException("Booking version already exists");
            }
            bookingFeedDao.persistBookingFeedDetail(bookingFeedDetail);
            return true;
        }catch (PersistenceException pEx) {
            log.error("Error during DB operation: " , pEx);
            return false;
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
}
