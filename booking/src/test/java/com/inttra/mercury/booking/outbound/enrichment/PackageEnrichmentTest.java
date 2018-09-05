package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OuterPackage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.Assert;
import org.testng.annotations.Test;

public class PackageEnrichmentTest {

  @Test
  public void testEnrichCargoLineOuterPackage() throws Exception {

      BookingRequestContract contract = new BookingRequestContract();
      contract.setBookingState(BookingRequestStateType.BookingRequest);

      String packageCodeTypeValue = TestSupport.genRandomString("PKG_CODETYPE_VAL_");
      String packageCodeTypeValueEDI = "AE";
      PackageDetails packageDetails = PackageDetails.builder()
          .count(1)
          .typeCode(PackageTypeCodeType.StandardName.toString())
          .typeValue(packageCodeTypeValue)
          .build();

      contract.getCargoLines().add(CargoLine.builder()
              .lineNumber(1)
              .outerPackage(OuterPackage.builder().packageDetails(packageDetails).build())
              .build());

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
      Assert.assertNotNull(contract.getCargoLines());
      Assert.assertNotNull(contract.getCargoLines().get(0));

      PackageDetails enrichedPackageDetails = contract.getCargoLines().get(0).getOuterPackage().getPackageDetails();
      Assert.assertNotNull(enrichedPackageDetails);
      Assert.assertNotNull(enrichedPackageDetails.getTypeCode());
      Assert.assertNotNull(enrichedPackageDetails.getTypeValue());
      Assert.assertNotNull(enrichedPackageDetails.getTypeDescription());
      Assert.assertEquals(enrichedPackageDetails.getTypeCode(),PackageTypeCodeType.EDI.toString());
      Assert.assertEquals(enrichedPackageDetails.getTypeValue(),packageCodeTypeValueEDI);
  }
}