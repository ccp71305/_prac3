package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;

public class CustomerContractTransformer implements ContractTransformer{

    private BookingRequestContract bookingRequestContract;
    private ExportBRPartInt exportBRPartInt;

    public CustomerContractTransformer(Object exportBRPartInt) throws Exception {
        if(exportBRPartInt instanceof ExportBRPartInt) {
            this.exportBRPartInt = (ExportBRPartInt)exportBRPartInt;
        }
        else {
            throw new Exception("Invalid ExportBRPartInt message");
        }
    }

    @Override
    public Contract getBookingContract() {

        bookingRequestContract = new BookingRequestContract();

        if(exportBRPartInt.getHeader() != null) {
            setHeaderValues(exportBRPartInt.getHeader());
        }

        if(exportBRPartInt.getTransactions() != null && exportBRPartInt.getTransactions().getTransaction() != null
                && exportBRPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBRContentType content = exportBRPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBRPropertiesType properties = content.getProperties();
                setBookingState(properties.getBRTransactionState());
            }

        }


        return bookingRequestContract;

    }

    private void setHeaderValues(ExportCoreHeaderType exportCoreHeaderType) {
        bookingRequestContract.setSenderID(Strings.nullToEmpty(exportCoreHeaderType.getSenderId()));
        bookingRequestContract.setPayloadID(Strings.nullToEmpty(exportCoreHeaderType.getPayloadId()));
    }

    private void setBookingState(PIBRMessageStateTypeValues stateTypeValues) {
        if(stateTypeValues != null) {
            switch (stateTypeValues) {
                case BOOKING_REQUEST:
                    bookingRequestContract.setBookingState(BookingState.REQUEST);
                    break;

                case BOOKING_AMENDMENT:
                    bookingRequestContract.setBookingState(BookingState.AMEND);
                    break;

                    default:
                        break;
            }
        }
    }
}
