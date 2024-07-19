package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import org.junit.Assert;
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

        Assert.assertNotNull(contract);
        Assert.assertNotNull(contract.calcPackageDetails());

        PackageDetails enrichedPackageDetails = contract.calcPackageDetails().get(0);
        Assert.assertNotNull(enrichedPackageDetails);
        Assert.assertNotNull(enrichedPackageDetails.getTypeCode());
        Assert.assertNotNull(enrichedPackageDetails.getTypeValue());
        Assert.assertNotNull(enrichedPackageDetails.getTypeDescription());
        Assert.assertNotNull(enrichedPackageDetails.getTypeDescription().length() <= 35);
        Assert.assertEquals(enrichedPackageDetails.getTypeCode(), PackageTypeCodeType.EDI.toString());
        Assert.assertEquals(enrichedPackageDetails.getTypeValue(), packageCodeTypeValueEDI);

        PackageDetails enrichedInnerPackageDetails = contract.calcPackageDetails().get(1);
        Assert.assertNotNull(enrichedInnerPackageDetails.getInTypeCode());
        Assert.assertNotNull(enrichedInnerPackageDetails.getInTypeValue());
        Assert.assertNotNull(enrichedInnerPackageDetails.getInTypeDescription());
        Assert.assertNotNull(enrichedInnerPackageDetails.getInTypeDescription().length() <= 35);
        Assert.assertEquals(PackageTypeCodeType.EDI.toString(), enrichedInnerPackageDetails.getInTypeCode());
        Assert.assertEquals(enrichedInnerPackageDetails.getInTypeValue(), packageCodeTypeValueEDI);

        PackageDetails enrichedInnerInnerPackageDetails = contract.calcPackageDetails().get(2);
        Assert.assertNotNull(enrichedInnerInnerPackageDetails.getInInTypeCode());
        Assert.assertNotNull(enrichedInnerInnerPackageDetails.getInInTypeValue());
        Assert.assertNotNull(enrichedInnerInnerPackageDetails.getInInTypeDescription());
        Assert.assertNotNull(enrichedInnerInnerPackageDetails.getInInTypeDescription().length() <= 35);
        Assert.assertEquals(enrichedInnerInnerPackageDetails.getInInTypeCode(), PackageTypeCodeType.EDI.toString());
        Assert.assertEquals(enrichedInnerInnerPackageDetails.getInInTypeValue(), packageCodeTypeValueEDI);

        subscription =
                Subscription.builder().actions(Arrays.asList(new Action[]{Action.builder().actionType(ActionType.EMAIL).build()})).build();
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);
        enrichedPackageDetails = contract.calcPackageDetails().get(0);
        Assert.assertNotNull(enrichedPackageDetails.getTypeDescription().length() > 35);

        subscription = null;
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);
        enrichedPackageDetails = contract.calcPackageDetails().get(0);
        Assert.assertNotNull(enrichedPackageDetails.getTypeDescription().length() > 35);
    }
}
