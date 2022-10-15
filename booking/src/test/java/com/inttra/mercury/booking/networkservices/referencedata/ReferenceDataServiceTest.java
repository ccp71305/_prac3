package com.inttra.mercury.booking.networkservices.referencedata;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.util.CollectionSupport;

import java.util.List;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class ReferenceDataServiceTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetPackageType() throws Exception {

        ReferenceDataService referenceDataService = getInstance(ReferenceDataServiceImpl.class);
        Optional<PackageType> packageType =
            referenceDataService.getPackageType(PackageTypeCodeType.EDI, "AE");
        Assert.assertTrue(packageType.isPresent());
        Assert.assertEquals(packageType.get().getStandardName(), "Aerosol");
    }

    @Test(groups = {"integration"})
    public void testGetPackageTypeNotFound() throws Exception {

        ReferenceDataService referenceDataService = getInstance(ReferenceDataServiceImpl.class);
        Optional<PackageType> packageType =
            referenceDataService.getPackageType(PackageTypeCodeType.EDI, "NOT_FOUND");
        Assert.assertFalse(packageType.isPresent());
    }

    @Test(groups = {"integration"})
    public void testGetContainerGroupType() throws Exception {
        ReferenceDataService referenceDataService = getInstance(ReferenceDataServiceImpl.class);
        Optional<ContainerType> containerType = referenceDataService.getContainerGroupType("20A0");
        Assert.assertTrue(containerType.isPresent());
        Assert.assertEquals(containerType.get().getGroupCode(), "20AS");
    }

    @Test(groups = {"integration"})
    public void testGetContainerGroupTypeNotFound() throws Exception {
        ReferenceDataService referenceDataService = getInstance(ReferenceDataServiceImpl.class);
        Optional<ContainerType> containerType = referenceDataService.getContainerGroupType("NOT_FOUND");
        Assert.assertFalse(containerType.isPresent());
    }
    
    @Test(groups = { "integration"})
    public void testGetContainersByTypeCategory() throws Exception {
        ReferenceDataService referenceDataService = getInstance(ReferenceDataServiceImpl.class);
        List<ContainerType> containerTypes = referenceDataService.getContainersByTypeCategory(
        		CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER, 
        		ContainerType.TYPE_CATEGORY_HYBRID));
        Assert.assertTrue(containerTypes.size() > 0);
    	Assert.assertTrue(containerTypes.stream()
    			.allMatch(x -> ContainerType.TYPE_CATEGORY_REEFER.equals(x.getTypeCategory()) || 
    					ContainerType.TYPE_CATEGORY_HYBRID.equals(x.getTypeCategory())));
    }
    
    @Test(groups = { "integration"})
    public void testGetContainersByTypeCategoryNotFound() throws Exception {
        ReferenceDataService referenceDataService = getInstance(ReferenceDataServiceImpl.class);
        List<ContainerType> containerTypes = referenceDataService.getContainersByTypeCategory(
        		CollectionSupport.set(TestSupport.genRandomString("CONTAINER_TYPE_CATEGORY_")));
        Assert.assertTrue(containerTypes.isEmpty());
    }

    @Test(groups = { "integration"})
    public void testGetDangerousPackageType() {
        ReferenceDataService referenceDataService = getInstance(ReferenceDataServiceImpl.class);
        Optional<PackageType> packageTypes = referenceDataService.getDangerousPackageType(PackageTypeCodeType.IMO,
                "1A1");
        assertThat(packageTypes).isNotEmpty().get().hasFieldOrPropertyWithValue("standardName","STEEL DRUMS, NON-REMOVABLE HEAD");
    }
    
}
