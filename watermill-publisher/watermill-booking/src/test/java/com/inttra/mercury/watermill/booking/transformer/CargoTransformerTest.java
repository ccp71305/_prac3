package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.CargoLine;
import com.e2open.watermill.proto.logistics.DangerousGoods;
import com.e2open.watermill.proto.logistics.GoodsReferenceType;
import com.e2open.watermill.proto.logistics.PackageDangerType;
import com.e2open.watermill.proto.logistics.PackageDetails;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class CargoTransformerTest {
    private final Helper helper = new Helper();
    private ConfirmPendingMessage confirm;

    @Before
    public void setup() throws Exception {
        confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
    }

    @Test
    public void shouldMatchCargoCount()  {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        BookingConfirmationTransaction confirmationTransaction = confirmBuilder.build();
        CargoLine cargoLine = confirmationTransaction.getCargoList().get(0);

        Assert.assertEquals(5, confirmationTransaction.getCargoList().size());
        Assert.assertEquals(2, cargoLine.getOuterPackage().getInnerPackageCount());
        Assert.assertEquals(1, cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackageCount());
        Assert.assertEquals(5, confirmBuilder.build().getCargoCount());
    }

    @Test
    public void shouldMatchCargoPackageDetails() throws Exception {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        BookingConfirmationTransaction confirmationTransaction = confirmBuilder.build();
        CargoLine cargoLine = confirmationTransaction.getCargoList().get(0);
        PackageDetails packageDetails = cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackage(0).getPackageDetails();

        Assert.assertEquals(8, packageDetails.getPackageCount());
        Assert.assertEquals("PR", packageDetails.getPackageTypeCode());
        Assert.assertEquals("Receptacle, plastic", packageDetails.getPackageTypeDescription());
    }

    @Test
    public void shouldMatchGoodsReferences() {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        BookingConfirmationTransaction confirmationTransaction = confirmBuilder.build();
        CargoLine cargoLine = confirmationTransaction.getCargoList().get(0);
        PackageDetails packageDetails = cargoLine.getOuterPackage().getPackageDetails();

        Assert.assertEquals(GoodsReferenceType.GOODS_REFERENCE_TYPE_UNIQUE_CONSIGNMENT_NUMBER, packageDetails.getGoodsReferences(0).getReferenceType());
        Assert.assertEquals( "VALUE_phwxt1jrw", packageDetails.getGoodsReferences(0).getReferenceValue());
    }

    @Test
    public void shouldMatchDangerousGoods() throws Exception {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        BookingConfirmationTransaction confirmationTransaction = confirmBuilder.build();
        CargoLine cargoLine = confirmationTransaction.getCargoList().get(0);
        DangerousGoods dangerousGoods = cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackage(0).getPackageDetails().getDangerousGoods(0);

        Assert.assertEquals("8", dangerousGoods.getImoClassCode());
        Assert.assertEquals(PackageDangerType.DANGER_TYPE_MINOR_DANGER, dangerousGoods.getPackageDangerType());
        Assert.assertEquals("<45% SULPHURIC ACID SOLUTION ", dangerousGoods.getTechnicalName());
        Assert.assertEquals("3456", dangerousGoods.getUNDGNumber());
        Assert.assertEquals("CORROSIVE LIQUID", dangerousGoods.getShippingName());
    }
}
