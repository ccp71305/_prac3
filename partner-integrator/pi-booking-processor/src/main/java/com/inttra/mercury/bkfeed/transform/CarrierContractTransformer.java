package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;

public class CarrierContractTransformer implements ContractTransformer {


    private ConfirmPendingMessage confirmPendingMessage;
    private ExportBCPartInt exportBCPartInt;

    public CarrierContractTransformer(Object exportBCPartInt) throws Exception {
        if(exportBCPartInt instanceof ExportBCPartInt) {
            this.exportBCPartInt = (ExportBCPartInt)exportBCPartInt;
        }
        else {
            throw new Exception("Invalid ExportBRPartInt message");
        }
    }


    @Override
    public Contract getBookingContract() {
        return null;
    }
}
