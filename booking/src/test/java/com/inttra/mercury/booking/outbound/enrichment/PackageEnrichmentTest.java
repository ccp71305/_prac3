package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PackageEnrichmentTest {

    @Test
    public void testEnrichPackageLines() {
        Subscription subscription =
                Subscription.builder().actions(Arrays.asList(new Action[]{Action.builder().actionType(ActionType.EDI).build()})).build();
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        String packageCodeTypeValue = TestSupport.genRandomString("PKG_CODETYPE_VAL_");
        String packageCodeTypeValueEDI = "AE";

        List<PackageDetails> packageDetails = new ArrayList<>();

        PackageDetails outerPackageDetails = PackageDetails.builder()
                .count(1)
                .typeCode(PackageTypeCodeType.StandardName.toString())
                .typeValue(packageCodeTypeValue)
                .build();

        PackageDetails innerPackageDetails = PackageDetails.builder()
                .count(1)
                .inTypeCode(PackageTypeCodeType.StandardName.toString())
                .inTypeValue(packageCodeTypeValue)
                .build();

        PackageDetails innerInnerPackageDetails = PackageDetails.builder()
                .count(1)
                .inInTypeCode(PackageTypeCodeType.StandardName.toString())
                .inInTypeValue(packageCodeTypeValue)
                .build();

        packageDetails.add(outerPackageDetails);
        packageDetails.add(innerPackageDetails);
        packageDetails.add(innerInnerPackageDetails);
        contract.setPackageDetails(packageDetails);

        PackageType packageType = PackageType.builder()
                .description("Package Type Description Length Test" + TestSupport.genRandomString("DESC_"))
                .edifactCode(packageCodeTypeValueEDI)
                .id(1)
                .shortName(TestSupport.genRandomString("SHORT_NAME"))
                .standardName(packageCodeTypeValue)
                .build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .packageTypeList(Collections.singletonList(packageType))
                .build();

        PackageEnrichment packageEnrichment = new PackageEnrichment();
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);

        Assertions.assertNotNull(contract);
        Assertions.assertNotNull(contract.calcPackageDetails());

        PackageDetails enrichedPackageDetails = contract.calcPackageDetails().get(0);
        Assertions.assertNotNull(enrichedPackageDetails);
        Assertions.assertNotNull(enrichedPackageDetails.getTypeCode());
        Assertions.assertNotNull(enrichedPackageDetails.getTypeValue());
        Assertions.assertNotNull(enrichedPackageDetails.getTypeDescription());
        Assertions.assertNotNull(enrichedPackageDetails.getTypeDescription().length() <= 35);
        Assertions.assertEquals(enrichedPackageDetails.getTypeCode(), PackageTypeCodeType.EDI.toString());
        Assertions.assertEquals(enrichedPackageDetails.getTypeValue(), packageCodeTypeValueEDI);

        PackageDetails enrichedInnerPackageDetails = contract.calcPackageDetails().get(1);
        Assertions.assertNotNull(enrichedInnerPackageDetails.getInTypeCode());
        Assertions.assertNotNull(enrichedInnerPackageDetails.getInTypeValue());
        Assertions.assertNotNull(enrichedInnerPackageDetails.getInTypeDescription());
        Assertions.assertNotNull(enrichedInnerPackageDetails.getInTypeDescription().length() <= 35);
        Assertions.assertEquals(PackageTypeCodeType.EDI.toString(), enrichedInnerPackageDetails.getInTypeCode());
        Assertions.assertEquals(enrichedInnerPackageDetails.getInTypeValue(), packageCodeTypeValueEDI);

        PackageDetails enrichedInnerInnerPackageDetails = contract.calcPackageDetails().get(2);
        Assertions.assertNotNull(enrichedInnerInnerPackageDetails.getInInTypeCode());
        Assertions.assertNotNull(enrichedInnerInnerPackageDetails.getInInTypeValue());
        Assertions.assertNotNull(enrichedInnerInnerPackageDetails.getInInTypeDescription());
        Assertions.assertNotNull(enrichedInnerInnerPackageDetails.getInInTypeDescription().length() <= 35);
        Assertions.assertEquals(enrichedInnerInnerPackageDetails.getInInTypeCode(), PackageTypeCodeType.EDI.toString());
        Assertions.assertEquals(enrichedInnerInnerPackageDetails.getInInTypeValue(), packageCodeTypeValueEDI);

        subscription =
                Subscription.builder().actions(Arrays.asList(new Action[]{Action.builder().actionType(ActionType.EMAIL).build()})).build();
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);
        enrichedPackageDetails = contract.calcPackageDetails().get(0);
        Assertions.assertNotNull(enrichedPackageDetails.getTypeDescription().length() > 35);

        subscription = null;
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);
        enrichedPackageDetails = contract.calcPackageDetails().get(0);
        Assertions.assertNotNull(enrichedPackageDetails.getTypeDescription().length() > 35);
    }

    @Test
    public void enrichPackageLines_updatesTypeCodeAndValueWhenValidPackageDetailsExist() {
        Contract contract = Mockito.mock(Contract.class);
        PackageDetails packageDetails = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.StandardName.toString())
                .typeValue("VALID_VALUE")
                .build();
        Mockito.when(contract.calcPackageDetails()).thenReturn(Collections.singletonList(packageDetails));

        PackageType packageType = PackageType.builder()
                .standardName("VALID_VALUE")
                .edifactCode("EDI_VALUE")
                .build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .packageTypeList(Collections.singletonList(packageType))
                .build();

        Subscription subscription = Subscription.builder()
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.EDI).build()))
                .build();

        PackageEnrichment packageEnrichment = new PackageEnrichment();
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);

        Assertions.assertEquals(PackageTypeCodeType.EDI.toString(), packageDetails.getTypeCode());
        Assertions.assertEquals("EDI_VALUE", packageDetails.getTypeValue());
    }

    @Test
    public void enrichPackageLines_doesNotUpdateWhenPackageDetailsAreEmpty() {
        Contract contract = Mockito.mock(Contract.class);
        Mockito.when(contract.calcPackageDetails()).thenReturn(Collections.emptyList());

        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .packageTypeList(Collections.emptyList())
                .build();

        Subscription subscription = Subscription.builder()
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.EDI).build()))
                .build();

        PackageEnrichment packageEnrichment = new PackageEnrichment();
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);

        Mockito.verify(contract, Mockito.times(1)).calcPackageDetails();
    }

    @Test
    public void enrichPackageLines_truncatesDescriptionWhenExceedsMaxLengthAndSubscriptionIsEDI() {
        Contract contract = Mockito.mock(Contract.class);
        PackageDetails packageDetails = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.StandardName.toString())
                .typeValue("VALID_VALUE")
                .typeDescription("A".repeat(40))
                .build();
        Mockito.when(contract.calcPackageDetails()).thenReturn(Collections.singletonList(packageDetails));

        PackageType packageType = PackageType.builder()
                .standardName("VALID_VALUE")
                .shortName("A".repeat(40))
                .build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .packageTypeList(Collections.singletonList(packageType))
                .build();

        Subscription subscription = Subscription.builder()
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.EDI).build()))
                .build();

        PackageEnrichment packageEnrichment = new PackageEnrichment();
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);

        Assertions.assertEquals(35, packageDetails.getTypeDescription().length());
    }

    @Test
    public void enrichPackageLines_doesNotTruncateDescriptionWhenSubscriptionIsNotEDI() {
        Contract contract = Mockito.mock(Contract.class);
        PackageDetails packageDetails = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.StandardName.toString())
                .typeValue("VALID_VALUE")
                .typeDescription("A".repeat(40))
                .build();
        Mockito.when(contract.calcPackageDetails()).thenReturn(Collections.singletonList(packageDetails));

        PackageType packageType = PackageType.builder()
                .standardName("VALID_VALUE")
                .shortName("A".repeat(40))
                .build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .packageTypeList(Collections.singletonList(packageType))
                .build();

        Subscription subscription = Subscription.builder()
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.EMAIL).build()))
                .build();

        PackageEnrichment packageEnrichment = new PackageEnrichment();
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);

        Assertions.assertEquals(40, packageDetails.getTypeDescription().length());
    }

    @Test
    public void enrichPackageLines_doesNotUpdateWhenPackageTypeListIsEmpty() {
        Contract contract = Mockito.mock(Contract.class);
        PackageDetails packageDetails = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.StandardName.toString())
                .typeValue("INVALID_VALUE")
                .build();
        Mockito.when(contract.calcPackageDetails()).thenReturn(Collections.singletonList(packageDetails));

        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .packageTypeList(Collections.emptyList())
                .build();

        Subscription subscription = Subscription.builder()
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.EDI).build()))
                .build();

        PackageEnrichment packageEnrichment = new PackageEnrichment();
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);

        Assertions.assertEquals(PackageTypeCodeType.StandardName.toString(), packageDetails.getTypeCode());
        Assertions.assertEquals("INVALID_VALUE", packageDetails.getTypeValue());
    }


    @Test
    public void enrichPackageLines_MultiPackageTypes() {
        Contract contract = Mockito.mock(Contract.class);
        PackageDetails packageDetails = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.StandardName.toString())
                .typeValue("VALID_VALUE")
                .build();
        PackageDetails packageDetails1 = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.ShortName.toString())
                .typeValue("VALID_SHORT")
                .build();
        PackageDetails packageDetails2 = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.EDI.toString())
                .typeValue("VALID_EDI")
                .build();
        PackageDetails packageDetails3 = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.X12.toString())
                .typeValue("VALID_X12")
                .build();
        PackageDetails packageDetails4 = PackageDetails.builder()
                .typeCode(PackageTypeCodeType.IMO.toString())
                .typeValue("VALID_IMO")
                .build();
        PackageDetails packageDetails5 = PackageDetails.builder()
                .typeValue("VALID_VALUE")
                .build();
        PackageDetails packageDetails6 = PackageDetails.builder()
                .typeCode("INVALID_CODE")
                .typeValue("INVALID_VALUE")
                .build();
        Mockito.when(contract.calcPackageDetails()).thenReturn(List.of(
                packageDetails, packageDetails1, packageDetails2, packageDetails3, packageDetails4, packageDetails5, packageDetails6));

        PackageType packageType = PackageType.builder()
                .standardName("VALID_VALUE")
                .build();
        PackageType packageType1 = PackageType.builder()
                .shortName("VALID_SHORT")
                .build();
        PackageType packageType2 = PackageType.builder()
                .x12Code("VALID_X12")
                .build();
        PackageType packageType3 = PackageType.builder()
                .imoCode("VALID_IMO")
                .build();
        PackageType packageType4 = PackageType.builder()
                .edifactCode("VALID_EDI")
                .build();
        PackageType packageType5 = PackageType.builder()
                .standardName("INVALID_VALUE")
                .build();


        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
                .packageTypeList(List.of(
                        packageType, packageType1, packageType2, packageType3, packageType4, packageType5))
                .build();

        Subscription subscription = Subscription.builder()
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.EDI).build()))
                .build();

        PackageEnrichment packageEnrichment = new PackageEnrichment();
        try{
            packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);
        } catch (Exception e) {
            Assert.fail("The code threw an unexpected exception: " + e.getMessage());
        }
    }
}
