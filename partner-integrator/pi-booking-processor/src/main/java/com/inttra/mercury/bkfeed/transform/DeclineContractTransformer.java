package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;

public class DeclineContractTransformer implements ContractTransformer {

    private ExportBCPartInt exportBCPartInt;

    public DeclineContractTransformer(CBookingVO bookingVO) throws Exception {
        if(bookingVO != null && bookingVO.getPartnerObj() != null && bookingVO.getPartnerObj() instanceof ExportBCPartInt) {
            this.exportBCPartInt = (ExportBCPartInt) bookingVO.getPartnerObj();
        }
        else {
            throw new Exception("Invalid ExportBCPartInt message");
        }
    }

    @Override
    public BookingDetail getBookingMessage() {
        return null;
    }
}
