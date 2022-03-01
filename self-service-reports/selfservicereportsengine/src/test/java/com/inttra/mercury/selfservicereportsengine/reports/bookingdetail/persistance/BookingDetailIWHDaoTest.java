package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.ResourceHelper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.BookingDetailIWHMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class BookingDetailIWHDaoTest {

    private BookingDetailIWHDao bookingDetailIWHDao;
    private BookingDetailIWHMapper bookingDetailIWHMapper;
    private RequestParameters requestParameters;
    private List<LocationCode> locationCodeList;

    @Before
    public void setUp() throws Exception {
        bookingDetailIWHMapper = mock(BookingDetailIWHMapper.class);
        bookingDetailIWHDao = new BookingDetailIWHDao(bookingDetailIWHMapper, mock(GeographyMapper.class));

        requestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/requestparameters.json"), RequestParameters.class);
        locationCodeList = JsonSupport.fromJsonArrayString(ResourceHelper.getResourceAsString("samples/locationcodes.json"), new TypeReference<List<LocationCode>>() {});

    }

    @Test
    public void getBookingDetails() throws Exception {
        List<BookingDetail> testBookingDetails = JsonSupport.fromJsonArrayString(ResourceHelper.getResourceAsString("samples/bookingdetails_IWH.json"), new TypeReference<List<BookingDetail>>() {});
        when(bookingDetailIWHMapper.getBK2LastRevisionIdList(eq(requestParameters))).thenReturn(Arrays.asList(101L, 102L));
        when(bookingDetailIWHMapper.getBK3LastRevisionIdList_INTTRA(requestParameters, locationCodeList)).thenReturn(Arrays.asList(201L, 202L));
        when(bookingDetailIWHMapper.getBK3LastRevisionIdList_NON_INTTRA(requestParameters, locationCodeList)).thenReturn(Arrays.asList(301L, 302L));

        when(bookingDetailIWHMapper.getBk2GetBookingDetails(eq(Arrays.asList(101L, 102L)))).thenReturn(Collections.emptyList());
        when(bookingDetailIWHMapper.getBk3GetBookingDetails_INTTRA(eq((Arrays.asList(201L, 202L))))).thenReturn(testBookingDetails);
        when(bookingDetailIWHMapper.getBk3GetBookingDetails_NON_INTTRA(Arrays.asList(301L, 302L))).thenReturn(Collections.emptyList());
        List<BookingDetail> bookingDetailList = bookingDetailIWHDao.getBookingDetails(requestParameters, locationCodeList, 10);
        Assert.assertNotNull(bookingDetailList);
        Assert.assertEquals(3, bookingDetailList.size());

        for (BookingDetail bkDetail : bookingDetailList) {
            Assert.assertEquals("12345", bkDetail.getConsigneeCompanyId());
            Assert.assertEquals("TestConsignee", bkDetail.getConsigneeName());

            Assert.assertEquals("78912", bkDetail.getForwarderCompanyId());
            Assert.assertEquals("TestForwarder", bkDetail.getForwarderName());

            Assert.assertEquals("12365", bkDetail.getContractPartyCompanyId());
            Assert.assertEquals("TestContractParty", bkDetail.getContractPartyName());
        }

        verify(bookingDetailIWHMapper, times(1)).getBK2LastRevisionIdList(any(RequestParameters.class));
        verify(bookingDetailIWHMapper, times(1)).getBk2GetBookingDetails(anyList());
        verify(bookingDetailIWHMapper, times(1)).getBK3LastRevisionIdList_INTTRA(any(RequestParameters.class), anyList());
        verify(bookingDetailIWHMapper, times(1)).getBk3GetBookingDetails_INTTRA(anyList());
        verify(bookingDetailIWHMapper, times(1)).getBK3LastRevisionIdList_NON_INTTRA(any(RequestParameters.class), anyList());
        verify(bookingDetailIWHMapper, times(1)).getBk3GetBookingDetails_NON_INTTRA(anyList());
        verifyNoMoreInteractions(bookingDetailIWHMapper);
    }
}