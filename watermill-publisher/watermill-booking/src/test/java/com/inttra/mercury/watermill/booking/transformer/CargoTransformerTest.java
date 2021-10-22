package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.CargoLine;
import com.e2open.watermill.proto.logistics.PackageDetails;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class CargoTransformerTest {
    private final Helper helper = new Helper();

    @Test
    public void shouldMatchCargo() throws Exception {
        ConfirmPendingMessage confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        CargoLine cargoLine = confirmBuilder.build().getCargoList().get(0);
        PackageDetails packageDetails = cargoLine.getOuterPackage().getPackageDetails();

        Assert.assertEquals(1, cargoLine.getLineNumber());
        Assert.assertEquals(2, packageDetails.getPackageCount());
        Assert.assertEquals("PX", packageDetails.getPackageTypeCode());
        Assert.assertEquals("Pallet", packageDetails.getPackageTypeDescription());
        Assert.assertEquals(2, cargoLine.getOuterPackage().getInnerPackageCount());
        Assert.assertEquals(5, confirmBuilder.build().getCargoCount());
    }
}
