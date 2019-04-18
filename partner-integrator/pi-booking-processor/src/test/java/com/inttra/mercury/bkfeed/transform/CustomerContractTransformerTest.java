package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.bkfeed.TestSupport;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Test;

import static org.junit.Assert.*;

public class CustomerContractTransformerTest {


    @Test
    public void getBookingContract() throws Exception {

        ExportBRPartInt exportBRPartInt = TestSupport.getResourceAsObject("booking_request_partner_message.xml", ExportBRPartInt.class);
        CustomerContractTransformer customerContractTransformer = new CustomerContractTransformer(exportBRPartInt);
        Contract contract =  customerContractTransformer.getBookingContract();

        System.out.println(JsonSupport.toJson(contract));

    }
}