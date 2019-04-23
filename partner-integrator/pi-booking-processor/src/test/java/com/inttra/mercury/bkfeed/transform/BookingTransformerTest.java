package com.inttra.mercury.bkfeed.transform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.bkfeed.TestSupport;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.util.XmlSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class BookingTransformerTest {

    public static ObjectMapper objectMapper;

    @Before
    public void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    public void getContractTransformer_RequestAmendContract() throws Exception {

        ExportBRPartInt exportBRPartInt = XmlSupport.getAsObject(TestSupport.getResourceAsString("booking_request_partner_message.xml"), ExportBRPartInt.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBRPartInt);
        BookingTransformer bookingTransformer = new BookingTransformer(bookingVO);
        ContractTransformer contractTransformer = bookingTransformer.getContractTransformer();

        Assert.assertNotNull(contractTransformer);
        Contract contract =  contractTransformer.getBookingContract();

        Assert.assertNotNull(contract);
        Assert.assertEquals(contract.getClass(), BookingRequestContract.class);
        Assert.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);

        System.out.println(contract);
        System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(contract));

    }
}