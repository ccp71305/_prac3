package com.inttra.mercury.sefeed.service;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.document.ItemUtils;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.sefeed.dao.SERepository;
import com.inttra.mercury.sefeed.dao.StatusEventHeaderInfo;
import com.inttra.mercury.sefeed.util.CContentVO;
import org.apache.commons.io.IOUtils;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SEFeedServiceTest {
    @Mock
    private SERepository repository;

    @Mock
    AmazonDynamoDB dbClient;

    @Test
    public void testAllMethods() throws Exception {
        String transactionId = "385393121";
        StatusEventHeaderInfo statusEventHeaderInfo = new StatusEventHeaderInfo();
        statusEventHeaderInfo.setTransactionId(transactionId);
        statusEventHeaderInfo.setCarrierId("972276");
        statusEventHeaderInfo.setCarrier("ONEY");
        statusEventHeaderInfo.setCarrierReferenceNum("LIVC42652900");
        statusEventHeaderInfo.setBk2_match_ind(true);
        statusEventHeaderInfo.setSi_match_ind(false);
        statusEventHeaderInfo.setBl_match_ind(false);
        statusEventHeaderInfo.setFour_f_match_ind(true);
        Booking booking = getBooking();

        SEFeedService service = new SEFeedService(null, repository, null, null);
        CContentVO contentVO = service.getContent(transactionId, booking, statusEventHeaderInfo);
        Assertions.assertThat(contentVO.getProperties().getParties().size()).isEqualTo(1);
    }

    @Test
    public void testNullBookingEnrichment() throws Exception {
        String transactionId = "385393121";
        StatusEventHeaderInfo statusEventHeaderInfo = new StatusEventHeaderInfo();
        statusEventHeaderInfo.setTransactionId(transactionId);
        statusEventHeaderInfo.setCarrierId("972276");
        statusEventHeaderInfo.setCarrier("ONEY");
        statusEventHeaderInfo.setCarrierReferenceNum("LIVC42652900");
        statusEventHeaderInfo.setBk2_match_ind(true);
        statusEventHeaderInfo.setSi_match_ind(false);
        statusEventHeaderInfo.setBl_match_ind(false);
        statusEventHeaderInfo.setFour_f_match_ind(true);
        Booking booking = getBooking();
        booking.getLatestCarrierBookingDetail().setEnrichedAttributes(null);

        SEFeedService service = new SEFeedService(null, repository, null, null);
        CContentVO contentVO = service.getContent(transactionId, booking, statusEventHeaderInfo);
        Assertions.assertThat(contentVO.getProperties().getParties().size()).isEqualTo(0);
    }

    @Test
    public void testNullBookingEnrichmentTransactionParties() throws Exception {
        String transactionId = "385393121";
        StatusEventHeaderInfo statusEventHeaderInfo = new StatusEventHeaderInfo();
        statusEventHeaderInfo.setTransactionId(transactionId);
        statusEventHeaderInfo.setCarrierId("972276");
        statusEventHeaderInfo.setCarrier("ONEY");
        statusEventHeaderInfo.setCarrierReferenceNum("LIVC42652900");
        statusEventHeaderInfo.setBk2_match_ind(true);
        statusEventHeaderInfo.setSi_match_ind(false);
        statusEventHeaderInfo.setBl_match_ind(false);
        statusEventHeaderInfo.setFour_f_match_ind(true);
        Booking booking = getBooking();
        booking.getLatestCarrierBookingDetail().getEnrichedAttributes().setTransactionPartyList(null);

        SEFeedService service = new SEFeedService(null, repository, null, null);
        CContentVO contentVO = service.getContent(transactionId, booking, statusEventHeaderInfo);
        Assertions.assertThat(contentVO.getProperties().getParties().size()).isEqualTo(0);
    }

    private Booking getBooking() throws Exception {
        String lastCarrierBk  = loadResource("dynamoDB-booking.json");
        Map<String, Object> objs = Json.fromJsonArrayString(lastCarrierBk, new TypeReference<>() {});
        Map<String, AttributeValue> attributes = ItemUtils.fromSimpleMap(objs);
        DynamoDBMapper dbMapper = createMapper();
        BookingDetail bookingDetail = dbMapper.marshallIntoObject(BookingDetail.class, attributes);
        return new Booking(List.of(bookingDetail));
    }

    private DynamoDBMapper createMapper() {
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        dynamoDbConfig.setEnvironment("inttra_int");
        dynamoDbConfig.setSseEnabled(false);
        dynamoDbConfig.setWriteCapacityUnits(25L);
        dynamoDbConfig.setReadCapacityUnits(25L);

        String prefix = (dynamoDbConfig.getEnvironment() != null) ? dynamoDbConfig.getEnvironment() : "";
        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameResolver((Class<?> arg0, DynamoDBMapperConfig arg1) -> {
                    if (BookingDetail.class.equals(arg0)) {
                        String prefixStr = prefix + "_booking";
                        return String.format("%s_%s", prefixStr, Optional.ofNullable(arg0.getAnnotation(DynamoDBTable.class)).map(DynamoDBTable::tableName).orElse(arg0.getSimpleName()));
                    } else {
                        return String.format("%s_%s", prefix, Optional.ofNullable(arg0.getAnnotation(DynamoDBTable.class)).map(DynamoDBTable::tableName).orElse(arg0.getSimpleName()));
                    }
                })
                .build();

        DynamoDBMapper mapper;
        String environment = dynamoDbConfig.getEnvironment();
        if (environment != null && !"".equals(environment.trim())) {
            mapper = new DynamoDBMapper(dbClient, dynamoDBMapperConfig);
        } else {
            mapper = new DynamoDBMapper(dbClient);
        }
        return mapper;
    }

    private String loadResource(String fileName) throws Exception {
        try (InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream != null) {
                return IOUtils.toString(inputStream, Charset.defaultCharset());
            } else {
                throw new IOException("Could not find file: " + fileName);
            }
        }
    }

}