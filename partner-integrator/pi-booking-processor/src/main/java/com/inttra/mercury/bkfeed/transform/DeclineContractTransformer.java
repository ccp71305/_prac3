package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;

public class DeclineContractTransformer implements ContractTransformer {

    private ExportBCPartInt exportBCPartInt;

    public DeclineContractTransformer(Object exportBCPartInt) throws Exception {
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
