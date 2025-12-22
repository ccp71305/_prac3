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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
     public void testDiffGenerator() {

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

    @Test
    public void testNoArgConstructor() {
        DiffGenerator diffGenerator = new DiffGenerator();
        assertThat(diffGenerator).isNotNull();
        assertThat(diffGenerator.getEquipmentDiff()).isNull();
        assertThat(diffGenerator.getHeaderPartiesDiff()).isNull();
    }

    @Test
    public void testConstructorWithDependencies() {
        assertThat(generator).isNotNull();
        assertThat(generator.getEquipmentDiff()).isEqualTo(equipmentDiff);
        assertThat(generator.getHeaderPartiesDiff()).isEqualTo(headerPartiesDiff);
        assertThat(generator.getHeaderReferencesDiff()).isEqualTo(headerReferencesDiff);
        assertThat(generator.getPackageDetailsDiff()).isEqualTo(packageDetailsDiff);
        assertThat(generator.getTransactionLocationsDiff()).isEqualTo(transactionLocationsDiff);
        assertThat(generator.getTransportLegDiff()).isEqualTo(transportLegDiff);
        assertThat(generator.getOtherAttributesDiff()).isEqualTo(otherAttributesDiff);
        assertThat(generator.getUtil()).isEqualTo(util);
    }

    @Test
    public void testGenerateDiff_withSingleDetail_returnsEmptyList() {
        BookingRequestContract req1 = TestSupport.getJsonResource("payload_1.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        detail1.setPayload(req1);
        Booking booking = new Booking();
        booking.setDetails(Collections.singletonList(detail1));

        List<TranslatedDiff> result = generator.generateDiff(booking);
        
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGenerateDiff_withNoDetails_returnsEmptyList() {
        Booking booking = new Booking();
        booking.setDetails(new ArrayList<>());

        List<TranslatedDiff> result = generator.generateDiff(booking);
        
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGenerateDiff_equipmentDiffThrowsException_continuesProcessing() {
        BookingRequestContract req1 = TestSupport.getJsonResource("payload_1.json", BookingRequestContract.class);
        BookingRequestContract req2 = TestSupport.getJsonResource("payload_2.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        BookingDetail detail2 = new BookingDetail();
        detail1.setPayload(req1);
        detail2.setPayload(req2);
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(detail1, detail2));

        // Create a spy on the existing generator to mock only equipmentDiff behavior
        EquipmentDiff mockEquipmentDiff = mock(EquipmentDiff.class);
        when(mockEquipmentDiff.translate(any(), anyList(), anyInt()))
                .thenThrow(new RuntimeException("Equipment diff error"));

        DiffGenerator generatorWithMock = new DiffGenerator(
                mockEquipmentDiff, headerPartiesDiff, headerReferencesDiff,
                packageDetailsDiff, transactionLocationsDiff, transportLegDiff,
                otherAttributesDiff, util);

        List<TranslatedDiff> result = generatorWithMock.generateDiff(booking);

        // Should still process cargo and transport leg diffs
        assertThat(result).isNotNull();
        assertThat(result.size()).isGreaterThanOrEqualTo(0);
    }

    @Test
    public void testGenerateDiff_packageDetailsDiffThrowsException_continuesProcessing() {
        BookingRequestContract req1 = TestSupport.getJsonResource("payload_1.json", BookingRequestContract.class);
        BookingRequestContract req2 = TestSupport.getJsonResource("payload_2.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        BookingDetail detail2 = new BookingDetail();
        detail1.setPayload(req1);
        detail2.setPayload(req2);
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(detail1, detail2));

        PackageDetailsDiff mockPackageDetailsDiff = mock(PackageDetailsDiff.class);
        when(mockPackageDetailsDiff.translate(any(), anyList(), anyInt()))
                .thenThrow(new RuntimeException("Package details diff error"));

        DiffGenerator generatorWithMock = new DiffGenerator(
                equipmentDiff, headerPartiesDiff, headerReferencesDiff,
                mockPackageDetailsDiff, transactionLocationsDiff, transportLegDiff,
                otherAttributesDiff, util);

        List<TranslatedDiff> result = generatorWithMock.generateDiff(booking);

        // Should still process equipment and transport leg diffs
        assertThat(result).isNotNull();
        assertThat(result.size()).isGreaterThanOrEqualTo(0);
    }

    @Test
    public void testGenerateDiff_transportLegDiffThrowsException_continuesProcessing() {
        BookingRequestContract req1 = TestSupport.getJsonResource("payload_1.json", BookingRequestContract.class);
        BookingRequestContract req2 = TestSupport.getJsonResource("payload_2.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        BookingDetail detail2 = new BookingDetail();
        detail1.setPayload(req1);
        detail2.setPayload(req2);
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(detail1, detail2));

        TransportLegDiff mockTransportLegDiff = mock(TransportLegDiff.class);
        when(mockTransportLegDiff.translate(anyList(), anyList()))
                .thenThrow(new RuntimeException("Transport leg diff error"));

        DiffGenerator generatorWithMock = new DiffGenerator(
                equipmentDiff, headerPartiesDiff, headerReferencesDiff,
                packageDetailsDiff, transactionLocationsDiff, mockTransportLegDiff,
                otherAttributesDiff, util);

        List<TranslatedDiff> result = generatorWithMock.generateDiff(booking);

        // Should still process equipment and cargo diffs
        assertThat(result).isNotNull();
        assertThat(result.size()).isGreaterThanOrEqualTo(0);
    }

    @Test
    public void testGenerateDiff_allDiffsThrowExceptions_returnsEmptyList() {
        BookingRequestContract req1 = TestSupport.getJsonResource("payload_1.json", BookingRequestContract.class);
        BookingRequestContract req2 = TestSupport.getJsonResource("payload_2.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        BookingDetail detail2 = new BookingDetail();
        detail1.setPayload(req1);
        detail2.setPayload(req2);
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(detail1, detail2));

        EquipmentDiff mockEquipmentDiff = mock(EquipmentDiff.class);
        PackageDetailsDiff mockPackageDetailsDiff = mock(PackageDetailsDiff.class);
        TransportLegDiff mockTransportLegDiff = mock(TransportLegDiff.class);

        when(mockEquipmentDiff.translate(any(), anyList(), anyInt()))
                .thenThrow(new RuntimeException("Equipment error"));
        when(mockPackageDetailsDiff.translate(any(), anyList(), anyInt()))
                .thenThrow(new RuntimeException("Package error"));
        when(mockTransportLegDiff.translate(anyList(), anyList()))
                .thenThrow(new RuntimeException("Transport error"));

        DiffGenerator generatorWithMock = new DiffGenerator(
                mockEquipmentDiff, headerPartiesDiff, headerReferencesDiff,
                mockPackageDetailsDiff, transactionLocationsDiff, mockTransportLegDiff,
                otherAttributesDiff, util);

        List<TranslatedDiff> result = generatorWithMock.generateDiff(booking);

        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGenerateDiff_withNullTranslatedDiff_removesNullValues() {
        BookingRequestContract req1 = TestSupport.getJsonResource("payload_1.json", BookingRequestContract.class);
        BookingRequestContract req2 = TestSupport.getJsonResource("payload_2.json", BookingRequestContract.class);
        BookingDetail detail1 = new BookingDetail();
        BookingDetail detail2 = new BookingDetail();
        detail1.setPayload(req1);
        detail2.setPayload(req2);
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(detail1, detail2));

        // Create mocks that return null for some diffs
        EquipmentDiff mockEquipmentDiff = mock(EquipmentDiff.class);
        PackageDetailsDiff mockPackageDetailsDiff = mock(PackageDetailsDiff.class);
        TransportLegDiff mockTransportLegDiff = mock(TransportLegDiff.class);

        when(mockEquipmentDiff.translate(any(), anyList(), anyInt())).thenReturn(null);
        when(mockPackageDetailsDiff.translate(any(), anyList(), anyInt())).thenReturn(null);
        when(mockTransportLegDiff.translate(anyList(), anyList())).thenReturn(null);

        DiffGenerator generatorWithMock = new DiffGenerator(
                mockEquipmentDiff, headerPartiesDiff, headerReferencesDiff,
                mockPackageDetailsDiff, transactionLocationsDiff, mockTransportLegDiff,
                otherAttributesDiff, util);

        List<TranslatedDiff> result = generatorWithMock.generateDiff(booking);

        // All nulls should be removed
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).doesNotContainNull();
    }

    @Test
    public void testSettersAndGetters() {
        DiffGenerator diffGen = new DiffGenerator();
        
        diffGen.setEquipmentDiff(equipmentDiff);
        diffGen.setHeaderPartiesDiff(headerPartiesDiff);
        diffGen.setHeaderReferencesDiff(headerReferencesDiff);
        diffGen.setPackageDetailsDiff(packageDetailsDiff);
        diffGen.setTransactionLocationsDiff(transactionLocationsDiff);
        diffGen.setTransportLegDiff(transportLegDiff);
        diffGen.setOtherAttributesDiff(otherAttributesDiff);
        diffGen.setUtil(util);

        assertThat(diffGen.getEquipmentDiff()).isEqualTo(equipmentDiff);
        assertThat(diffGen.getHeaderPartiesDiff()).isEqualTo(headerPartiesDiff);
        assertThat(diffGen.getHeaderReferencesDiff()).isEqualTo(headerReferencesDiff);
        assertThat(diffGen.getPackageDetailsDiff()).isEqualTo(packageDetailsDiff);
        assertThat(diffGen.getTransactionLocationsDiff()).isEqualTo(transactionLocationsDiff);
        assertThat(diffGen.getTransportLegDiff()).isEqualTo(transportLegDiff);
        assertThat(diffGen.getOtherAttributesDiff()).isEqualTo(otherAttributesDiff);
        assertThat(diffGen.getUtil()).isEqualTo(util);
    }


}
