package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;

public class CancelContractTransformer implements ContractTransformer {

    private ExportBRPartInt exportBRPartInt;

    public CancelContractTransformer(Object exportBRPartInt) throws Exception {
        if(exportBRPartInt instanceof ExportBRPartInt) {
            this.exportBRPartInt = (ExportBRPartInt)exportBRPartInt;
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
