package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.assertj.core.api.Assertions;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class DiffGeneratorTest {


     EquipmentDiff equipmentDiff;
     HeaderPartiesDiff headerPartiesDiff;
     HeaderReferencesDiff headerReferencesDiff;
     PackageDetailsDiff packageDetailsDiff;
     TransactionLocationsDiff transactionLocationsDiff;
     TransportLegDiff transportLegDiff;
     OtherAttributesDiff otherAttributesDiff;
     Util util;

     DiffGenerator generator;

     @BeforeClass
     public void setUp(){
         equipmentDiff = new EquipmentDiff();
         headerPartiesDiff = new HeaderPartiesDiff();
         headerReferencesDiff = new HeaderReferencesDiff();
         packageDetailsDiff = new PackageDetailsDiff();
         transactionLocationsDiff = new TransactionLocationsDiff();
         util = new Util();
         transportLegDiff = new TransportLegDiff(util);
         otherAttributesDiff = new OtherAttributesDiff();
         generator = new DiffGenerator(equipmentDiff,headerPartiesDiff,headerReferencesDiff,packageDetailsDiff,transactionLocationsDiff,transportLegDiff,otherAttributesDiff,util);
     }

     @Test
     public void testDiffGenerator() throws IOException {

         BookingRequestContract req1 = TestSupport.getJsonResource("payload_1.json", BookingRequestContract.class);
         BookingRequestContract req2 = TestSupport.getJsonResource("payload_2.json", BookingRequestContract.class);
         BookingDetail detail1 = new BookingDetail();
         BookingDetail detail2 = new BookingDetail();
         detail1.setPayload(req1);
         detail2.setPayload(req2);
         Booking booking = new Booking();
         booking.setDetails(Arrays.asList(detail1,detail2));


         List<TranslatedDiff> result = generator.generateDiff(booking);
         Assertions.assertThat(result.size()>0);
         Assertions.assertThat(result.get(0).getDiffType().getDescription().equals("CARGO"));

     }


    @Test
    public void testDiffGenerator_Reefer() throws IOException {

        BookingRequestContract req1 = TestSupport.getJsonResource("payload_3.json", BookingRequestContract.class);
        BookingRequestContract req2 = TestSupport.getJsonResource("payload_4.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        BookingDetail detail2 = new BookingDetail();
        detail1.setPayload(req1);
        detail2.setPayload(req2);
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(detail1,detail2));


        List<TranslatedDiff> result = generator.generateDiff(booking);
        Assertions.assertThat(result.size()>0);
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("CARGO")));
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("CONTAINER")));
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("TRANSPORT PLAN")));

    }

    @Test
    public void testDiffGenerator_Cargo_Container() throws IOException {

        BookingRequestContract req1 = TestSupport.getJsonResource("payload_5.json", BookingRequestContract.class);
        BookingRequestContract req2 = TestSupport.getJsonResource("payload_6.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        BookingDetail detail2 = new BookingDetail();
        detail1.setPayload(req1);
        detail2.setPayload(req2);
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(detail1,detail2));


        List<TranslatedDiff> result = generator.generateDiff(booking);
        Assertions.assertThat(result.size()>0);
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("CARGO")));
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("CONTAINER")));
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("TRANSPORT PLAN")));
    }

    @Test
    public void testDiffGenerator_Hazmat() throws IOException {

        BookingRequestContract req1 = TestSupport.getJsonResource("payload_5.json", BookingRequestContract.class);
        BookingRequestContract req2 = TestSupport.getJsonResource("payload_7.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        BookingDetail detail2 = new BookingDetail();
        detail1.setPayload(req1);
        detail2.setPayload(req2);
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(detail1,detail2));


        List<TranslatedDiff> result = generator.generateDiff(booking);
        Assertions.assertThat(result.size()>0);
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("CARGO")));
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("CONTAINER")));
        Assertions.assertThat(result.stream().anyMatch(x->x.getDiffType().getDescription().equals("TRANSPORT PLAN")));

    }


}
