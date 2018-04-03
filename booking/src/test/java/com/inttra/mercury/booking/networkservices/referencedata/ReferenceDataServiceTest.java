package com.inttra.mercury.booking.networkservices.referencedata;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import java.util.Optional;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ReferenceDataServiceTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetPackageType() throws Exception {

        ReferenceDataService referenceDataService = getInstance(ReferenceDataService.class);
        Optional<PackageType> packageType =
            referenceDataService.getPackageType(PackageTypeCodeType.EDI, "AE");
        Assert.assertTrue(packageType.isPresent());
        Assert.assertEquals(packageType.get().getStandardName(), "Aerosol");
    }

    @Test(groups = {"integration"})
    public void testGetPackageTypeNotFound() throws Exception {

        ReferenceDataService referenceDataService = getInstance(ReferenceDataService.class);
        Optional<PackageType> packageType =
            referenceDataService.getPackageType(PackageTypeCodeType.EDI, "NOT_FOUND");
        Assert.assertFalse(packageType.isPresent());
    }

    @Test(groups = {"integration"})
    public void testGetContainerGroupType() throws Exception {
        ReferenceDataService referenceDataService = getInstance(ReferenceDataService.class);
        Optional<ContainerType> containerType = referenceDataService.getContainerGroupType("20A0");
        Assert.assertTrue(containerType.isPresent());
        Assert.assertEquals(containerType.get().getGroupCode(), "20AS");
    }

    @Test(groups = {"integration"})
    public void testGetContainerGroupTypeNotFound() throws Exception {
        ReferenceDataService referenceDataService = getInstance(ReferenceDataService.class);
        Optional<ContainerType> containerType = referenceDataService.getContainerGroupType("NOT_FOUND");
        Assert.assertFalse(containerType.isPresent());
    }
}
