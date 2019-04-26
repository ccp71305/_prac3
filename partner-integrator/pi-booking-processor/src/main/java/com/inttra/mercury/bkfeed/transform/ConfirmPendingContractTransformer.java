package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;

public class ConfirmPendingContractTransformer implements ContractTransformer {

    private ConfirmPendingMessage confirmPendingMessage;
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
    public BookingDetail getBookingMessage() {
        confirmPendingMessage = new ConfirmPendingMessage();

        if(exportBCPartInt.getHeader() != null) {
            setHeaderValues(exportBCPartInt.getHeader());
        }

        return Utils.getBookingDetail(confirmPendingMessage);
    }

    private void setHeaderValues(ExportCoreHeaderType exportCoreHeaderType) {
        confirmPendingMessage.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        confirmPendingMessage.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }
}
