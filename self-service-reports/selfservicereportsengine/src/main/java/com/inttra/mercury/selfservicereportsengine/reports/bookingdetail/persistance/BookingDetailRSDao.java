package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift.BookingDetailRSMapper;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionParty;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionReference;
import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.PIPE_SEPARATOR;

@Slf4j
public class BookingDetailRSDao extends BookingDetailDao {

    private BookingDetailRSMapper bookingDetailRSMapper;
    private GeographyMapper geographyMapper;

    @Inject
    public BookingDetailRSDao(BookingDetailRSMapper bookingDetailRSMapper,
                              GeographyMapper geographyMapper) {
        this.bookingDetailRSMapper = bookingDetailRSMapper;
        this.geographyMapper = geographyMapper;
    }

    @Override
    public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
        return geographyMapper.getLocationCodes(geographyAreaCodeIdList);
    }

    @Override
    public List<BookingDetail> getBookingDetails(RequestParameters requestParameters, List<LocationCode> locationCodeList, int revisionBatchSize) {
        List<BigInteger> filteredRevisionList = bookingDetailRSMapper.getBookingFilteredRevisionIdList(requestParameters, locationCodeList);
        filteredRevisionList = filteredRevisionList.stream().distinct().collect(Collectors.toList());

        List<BookingDetail> bookingDetailList = new ArrayList<>();
        for (List<BigInteger> batchedFilterRevisionList : Lists.partition(filteredRevisionList, revisionBatchSize)) {
            List<BookingDetail> tempBookingDetailList = bookingDetailRSMapper.getBookingDetails(batchedFilterRevisionList);
            prepBookingDetails(tempBookingDetailList);
            bookingDetailList.addAll(tempBookingDetailList);
        }
        return bookingDetailList;

    }

    @Override
    protected List<TransactionParty> getTransactionParties(BookingDetail bookingDetail) {
        return super.getTransactionParties(bookingDetail);
    }

    @Override
    protected List<TransactionReference> getTransactionReferences(BookingDetail bookingDetail) {
        String[] references = bookingDetail.getBk_references().split(PIPE_SEPARATOR);
        if(references != null && references.length > 0) {
            return Arrays.stream(references)
                    .filter(reference -> !Strings.isNullOrEmpty(reference))
                    .map(reference -> TransactionReference.builder(reference).build())
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    protected void prepAdditionalInfo(BookingDetail bookingDetail) {
        // Not required
    }
}
