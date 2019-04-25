package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;

public class ConfirmPendingContractTransformer implements ContractTransformer {

    private ExportBCPartInt exportBCPartInt;

    public ConfirmPendingContractTransformer(Object exportBCPartInt) throws Exception {
        if(exportBCPartInt instanceof ExportBCPartInt) {
            this.exportBCPartInt = (ExportBCPartInt) exportBCPartInt;
        }
        else {
            throw new Exception("Invalid ExportBRPartInt message");
        }
    }

    @Override
    public BookingDetail getBookingContract() {
        return null;
    }
}
