package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.junit.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;

public class PackageEnrichmentTest {

  @Test
  public void testEnrichCargoLineOuterPackage() throws Exception {

      BookingRequestContract contract = new BookingRequestContract();
      contract.setBookingState(BookingState.REQUEST);

      String packageCodeTypeValue = TestSupport.genRandomString("PKG_CODETYPE_VAL_");
      String packageCodeTypeValueEDI = "AE";
      PackageDetails packageDetails = PackageDetails.builder()
          .count(1)
          .typeCode(PackageTypeCodeType.StandardName.toString())
          .typeValue(packageCodeTypeValue)
          .build();

      contract.setPackageDetails(Arrays.asList(packageDetails));

      PackageType packageType = PackageType.builder()
          .description(TestSupport.genRandomString("DESC_"))
          .edifactCode(packageCodeTypeValueEDI)
          .id(1)
          .shortName(TestSupport.genRandomString("SHORT_NAME"))
          .standardName(packageCodeTypeValue)
          .build();
      EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder()
          .packageTypeList(Arrays.asList(packageType))
          .build();

      PackageEnrichment packageEnrichment = new PackageEnrichment();
      packageEnrichment.enrichCargoLineOuterPackage(contract,enrichedAttributes,PackageTypeCodeType.EDI);

      Assert.assertNotNull(contract);
      Assert.assertNotNull(contract.calcPackageDetails());

      PackageDetails enrichedPackageDetails = contract.calcPackageDetails().get(0);
      Assert.assertNotNull(enrichedPackageDetails);
      Assert.assertNotNull(enrichedPackageDetails.getTypeCode());
      Assert.assertNotNull(enrichedPackageDetails.getTypeValue());
      Assert.assertNotNull(enrichedPackageDetails.getTypeDescription());
      Assert.assertEquals(enrichedPackageDetails.getTypeCode(),PackageTypeCodeType.EDI.toString());
      Assert.assertEquals(enrichedPackageDetails.getTypeValue(),packageCodeTypeValueEDI);
  }
}