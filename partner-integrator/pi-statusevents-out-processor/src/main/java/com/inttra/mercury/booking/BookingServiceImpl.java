package com.inttra.mercury.booking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.dynamodb.BookingStateConverter;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.booking.util.Json.DEFAULT_DATE_TIME_PATTERN;

@Slf4j
@Singleton
public class BookingServiceImpl implements  BookingService {

    private static final String BOOKING_SERVICE_KEY = "booking-service";
    private final ServiceDefinition bookingServiceDefinition;
    private final NetworkServiceClient client;
    private static final ObjectMapper objectMapperForBookingDetail;

    static {
        objectMapperForBookingDetail = configureObjectMapper();
    }

    private static ObjectMapper configureObjectMapper() {
        ObjectMapper om = new ObjectMapper();
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        om.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(BookingState.class, new BookingStateConverter());
        module.addDeserializer(OffsetDateTime.class,new OffSetDateTimeDeserializer());
        module.addDeserializer(Contract.class, new ContractDeserializer());
        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_PATTERN)));
        om.registerModule(module);
        return om;
    }


    @Inject
    public BookingServiceImpl(@Named(BOOKING_SERVICE_KEY) final ServiceDefinition bookingServiceDefinition,
                              final NetworkServiceClient client) {
        this.bookingServiceDefinition = bookingServiceDefinition;
        this.client = client;
    }

    public Optional<Booking> getBookingByInttraReference(String inttraRef) throws JsonProcessingException {
        if (StringUtils.isNotBlank(inttraRef)) {
            Optional<String> bookingDetailList =
                    client.get(bookingServiceDefinition.getUri() + "/" + inttraRef,
                            new MultivaluedHashMap<>(), String.class);
            if (bookingDetailList.isPresent()) {
                try{
                    List<BookingDetail> bookingDetail = objectMapperForBookingDetail.readValue(bookingDetailList.get(), new TypeReference<List<BookingDetail>>(){});
                    return  Optional.of(new Booking(bookingDetail));
                } catch (JsonProcessingException e) {
                    log.error("Transforming Booking Details from service response failed ", e);
                    throw e;
                }
            }
        }
        return Optional.empty();
    }
}
