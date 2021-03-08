package com.inttra.mercury.reportbridge.booking.services;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.inttra.mercury.booking.dynamodb.BookingStateConverter;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.reportbridge.TestSupport;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import static com.inttra.mercury.booking.util.Json.DEFAULT_DATE_TIME_PATTERN;

public class ContractDeserializerTest {

  private ObjectMapper om;

  @Before
  public void setUp() throws Exception {

    om = new ObjectMapper();
    om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    om.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
    SimpleModule module = new SimpleModule();
    module.addDeserializer(BookingState.class, new BookingStateConverter());
    module.addDeserializer(OffsetDateTime.class,new OffSetDateTimeDeserializer());
    module.addDeserializer(Contract.class, new ContractDeserializer());
    module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_PATTERN)));
    om.registerModule(module);
  }

  @Test
  public void deserialize() throws IOException {
    String requestJsonString = TestSupport.getResourceAsString("booking/request.json");
    BookingRequestContract requestContract = JsonSupport.fromJson(om, requestJsonString, BookingRequestContract.class);
    Assert.assertNotNull(requestContract);


    String confirmJsonString = TestSupport.getResourceAsString("booking/confirm.json");
    ConfirmPendingMessage confirmPendingMessage = JsonSupport.fromJson(om, confirmJsonString, ConfirmPendingMessage.class);
    Assert.assertNotNull(confirmPendingMessage);

    String bookingDetailString = TestSupport.getResourceAsString("booking/bookingdetail_request.json");
    BookingDetail bookingDetail = JsonSupport.fromJson(om, bookingDetailString, BookingDetail.class);
    Assert.assertNotNull(bookingDetail);

  }
}
