package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.LinkedList;

public class BackwardCompatibilityUtilTest {

    BackwardCompatibilityUtil backwardCompatibilityUtil = new BackwardCompatibilityUtil();


    @Test
    public void testNullSegregationGroup() {
        BookingRequestContract contract = new BookingRequestContract();
        DangerousGoods dgs = DangerousGoods.builder().segregationGroup(null).
                segregationGroups(Arrays.asList(SegregationGroup.BROMATES)).build();
        contract.setPackageDetails(Arrays.asList(PackageDetails.builder().dangerousGoods(Arrays.asList(dgs)).build()));

        BackwardCompatibilityUtil.mergeSegregationGroups(contract);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroup()==null);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups()!=null);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups().size()==1);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).
                getSegregationGroups().get(0)==SegregationGroup.BROMATES);
    }

    @Test
    public void testSegregationGroupExists() {
        BookingRequestContract contract = new BookingRequestContract();
        DangerousGoods dgs = DangerousGoods.builder().code("123").segregationGroup(SegregationGroup.ACIDS).
                segregationGroups(new LinkedList<>(Arrays.asList(SegregationGroup.BROMATES))).build();
        contract.setPackageDetails(Arrays.asList(PackageDetails.builder().dangerousGoods(Arrays.asList(dgs)).build()));

        BackwardCompatibilityUtil.mergeSegregationGroups(contract);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroup()==null);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups()!=null);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups().size()==2);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).
                getSegregationGroups().get(0)==SegregationGroup.BROMATES);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).
                getSegregationGroups().get(1)==SegregationGroup.ACIDS);
    }

    @Test
    public void testSegregationGroupsEmpty() {
        BookingRequestContract contract = new BookingRequestContract();
        DangerousGoods dgs = DangerousGoods.builder().code("123").segregationGroup(SegregationGroup.ACIDS).build();
        contract.setPackageDetails(Arrays.asList(PackageDetails.builder().dangerousGoods(Arrays.asList(dgs)).build()));

        BackwardCompatibilityUtil.mergeSegregationGroups(contract);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroup()==null);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups()!=null);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups().size()==1);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).
                getSegregationGroups().get(0)==SegregationGroup.ACIDS);
    }

    @Test
    public void testDuplicateSegregationGroup() {
        BookingRequestContract contract = new BookingRequestContract();
        DangerousGoods dgs = DangerousGoods.builder().code("123").segregationGroup(SegregationGroup.ACIDS)
                .segregationGroups(new LinkedList<>(Arrays.asList(SegregationGroup.ACIDS))).build();
        contract.setPackageDetails(Arrays.asList(PackageDetails.builder().dangerousGoods(Arrays.asList(dgs)).build()));

        BackwardCompatibilityUtil.mergeSegregationGroups(contract);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroup()==null);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups()!=null);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups().size()==1);
        Assert.assertTrue(contract.getPackageDetails().get(0).getDangerousGoods().get(0).
                getSegregationGroups().get(0)==SegregationGroup.ACIDS);
    }

}
