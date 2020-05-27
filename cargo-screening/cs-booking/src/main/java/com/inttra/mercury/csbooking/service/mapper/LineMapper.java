package com.inttra.mercury.csbooking.service.mapper;

import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.csbooking.service.APIConstants;

import javax.xml.bind.JAXBElement;
import javax.xml.namespace.QName;
import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.csbooking.service.APIConstants.*;

public class LineMapper {
    List<TRANSACTIONHEADERTYPE.TRANSACTIONLINE> buildTransactionLine(List<PackageDetails> packageDetails, String countryOfOrigin) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONLINE> transactionlines = new ArrayList<>();
        if (packageDetails != null) {
            for (PackageDetails pd : packageDetails) {
                if(!Strings.isNullOrEmpty(pd.getGoodsDescription())) {
                    TRANSACTIONHEADERTYPE.TRANSACTIONLINE transactionLine = new TRANSACTIONHEADERTYPE.TRANSACTIONLINE();
                    transactionLine.setCTRYOFORIGIN(new JAXBElement<>(new QName(APIConstants.CTRY_OF_ORIGIN),
                            String.class, countryOfOrigin));
                    transactionLine.setPRODDESCRIPTION(pd.getGoodsDescription());
                    transactionLine.setLINEID(pd.getLineNumber().toString());
                    transactionLine.setPRODID(pd.getLineNumber().toString());
                    transactionLine.setLINETYPE(LINE_TYPE_MAIN);
                    transactionLine.setPRODORGCODE(COMPANY_CODE);
                    transactionLine.setISACTIVE(new JAXBElement<>(new QName(APIConstants.IS_ACTIVE),
                            String.class, ACTIVE_Y));
                    transactionlines.add(transactionLine);
                }
            }
        }
        return transactionlines;
    }
}
