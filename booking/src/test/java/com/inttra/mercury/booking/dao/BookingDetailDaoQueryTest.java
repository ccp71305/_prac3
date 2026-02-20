package com.inttra.mercury.booking.dao;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
public class BookingDetailDaoQueryTest {

    DatabaseRepository<BookingDetail, DefaultCompositeKey<String, String>> repository;
    BookingDetailDao bookingDetailDao;
    ObjectMapper mapper;

    @BeforeEach
    public void setUp() throws Exception {

        mapper = new ObjectMapper();
        SimpleModule simpleModule = new SimpleModule();
        simpleModule.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
        simpleModule.addDeserializer(Contract.class, new JsonDeserializer<Contract>() {
            @Override
            public Contract deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
                return new ContractTypeConverter().unconvert(p.getText());
            }
        });
        mapper.registerModule(simpleModule);

        repository = mock(DatabaseRepository.class);

        // Partition key queries return both request and confirm details
        when(repository.query(any(DefaultQuerySpec.class)))
            .thenReturn(Arrays.asList(getBookingDetail("request_detail.json"), getBookingDetail("confirm_detail.json")));

        // findById returns a request detail
        when(repository.findById(any(DefaultCompositeKey.class), any(Boolean.class)))
            .thenReturn(Optional.of(getBookingDetail("request_detail.json")));
        when(repository.findById(any(DefaultCompositeKey.class)))
            .thenReturn(Optional.of(getBookingDetail("request_detail.json")));

        bookingDetailDao = new BookingDetailDao(repository);
    }

    @Test
    public void testFindByBookingId(){
        List<BookingDetail> details = bookingDetailDao.findByBookingId("12345");
        Assertions.assertThat(details!=null);

    }

    @Test
    public void testFindByInttraReferenceNumber(){
        List<BookingDetail> details = bookingDetailDao.findByInttraReferenceNumber("12345");
        Assertions.assertThat(details!=null);

    }


    @Test
    public void testFindByCarrReferenceNumber(){
        List<BookingDetail> details = bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber("12345","ocbntest");
        Assertions.assertThat(details!=null);

    }

    @Test
    public void testFindBySubmitterId(){
        List<BookingDetail> details = bookingDetailDao.findBySubmitterIdAndShipmentId("12345","ShipIdtest");
        Assertions.assertThat(details!=null);

    }

    @Test
    public void testFindByCarrierScacAndCarrierReferenceNumber(){
        List<BookingDetail> details = bookingDetailDao.findByCarrierScacAndCarrierReferenceNumber("12345","ShipIdtest");
        Assertions.assertThat(details!=null);

    }

    @Test
    public void testFindByBookingIdSequenceNumber(){
       BookingDetail detail = bookingDetailDao.findByBookingIdSequenceNumber("12345","ShipIdtest");
        Assertions.assertThat(detail!=null);

    }


    private BookingDetail getBookingDetail(String fileName) throws IOException {
        String bookingDetailStr = TestSupport.getResourceAsString(fileName);
        BookingDetail bookingDetail = mapper.readValue(bookingDetailStr, BookingDetail.class);
        return prepBookingDetail(bookingDetail);
    }

    private BookingDetail prepBookingDetail(BookingDetail bookingDetail) {
        Contract contract = bookingDetail.getPayload();
        contract.calcTransactionReferences().clear();

        if(contract.getBookingStateValue() == BookingState.REQUEST) {
            BookingRequestContract brContract = (BookingRequestContract) contract;
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.PurchaseOrderNumber)
                    .referenceValue(TestSupport.genRandomString("PurchaseOrder_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.ShipperReferenceNumber)
                    .referenceValue(TestSupport.genRandomString("ShipperReferenceNumber_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.BillOfLadingNumber)
                    .referenceValue(TestSupport.genRandomString("BillOfLadingNumber_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.ContractNumber)
                    .referenceValue(TestSupport.genRandomString("ContractNumber_"))
                    .build());
        }

        if(contract.getBookingStateValue() == BookingState.CONFIRM) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.PurchaseOrderNumber)
                    .referenceValue(TestSupport.genRandomString("PurchaseOrder_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.ShipperReferenceNumber)
                    .referenceValue(TestSupport.genRandomString("ShipperReferenceNumber_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.BillOfLadingNumber)
                    .referenceValue(TestSupport.genRandomString("BillOfLadingNumber_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.ContractNumber)
                    .referenceValue(TestSupport.genRandomString("ContractNumber_"))
                    .build());
        }
        return bookingDetail;
    }

    @Test
    public void findLatestCarrierAndCustomerVersions_returnsLatestCarrierAndCustomerVersions() {
        
        List<BookingDetail> result = bookingDetailDao.findLatestCarrierAndCustomerVersions("validReference");

        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.size()).isEqualTo(2);
    }

}
