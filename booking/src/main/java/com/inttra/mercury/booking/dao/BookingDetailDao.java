package com.inttra.mercury.booking.dao;

import com.amazonaws.services.dynamodbv2.model.ComparisonOperator;
import com.amazonaws.services.dynamodbv2.model.Condition;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedList;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.booking.model.BookingDetail;

public class BookingDetailDao {
	
	private static final Logger logger = LoggerFactory.getLogger(BookingDetailDao.class);

    private DynamoDBTableMapper<BookingDetail, String, Integer> tableMapper;

    @Inject
    public BookingDetailDao(DynamoDBMapper mapper) {
        tableMapper = mapper.newTableMapper(BookingDetail.class);
    }

    public List<BookingDetail> findByBookingId(String bookingId) {

        Map<String, AttributeValue> eav = new HashMap<String, AttributeValue>();
        eav.put(":bookingId", new AttributeValue().withS(bookingId));

        DynamoDBQueryExpression<BookingDetail> query = new DynamoDBQueryExpression<BookingDetail>()
                .withKeyConditionExpression("bookingId = :bookingId")
                .withExpressionAttributeValues(eav);

        List<BookingDetail> details = tableMapper.query(query);
        
        logger.debug(String.format("Found %d records for bookingId %s", details.size(), bookingId));
        
        return details;
    }
    
    public List<BookingDetail> findByBookingIds(Set<String> bookingIds) {
    	return bookingIds.stream().flatMap(bookingId -> findByBookingId(bookingId).stream()).collect(Collectors.toList());
    }
    
    public List<BookingDetail> query(final DynamoDBQueryExpression<BookingDetail> queryExpression) {
        final PaginatedQueryList<BookingDetail> queryResult = tableMapper.query(queryExpression);
        List<BookingDetail> results = fetchAllResults(queryResult);
        if (queryExpression.getIndexName() != null) {
            // for index-based queries no data may be returned except keys
            return tableMapper.batchLoad(results);
        }
        return results;
    }

    private List<BookingDetail> fetchAllResults(PaginatedList<BookingDetail> paginatedList) {
        paginatedList.loadAllResults();
        return new ArrayList<>(paginatedList);
    }

    public BookingDetail save(BookingDetail entity) {
        tableMapper.save(entity);
        return entity;
    }
    
    public List<BookingDetail> findByCarrierIdAndCarrierReferenceNumber(
            String carrierId, String carrierReferenceNumber) throws Exception {

    	BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setCarrierId(carrierId);
        bookingDetail.setCarrierReferenceNumber(carrierReferenceNumber);

        DynamoDBQueryExpression<BookingDetail> query =
                new DynamoDBQueryExpression<BookingDetail>()
                        .withIndexName(BookingDetail.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
                        .withHashKeyValues(bookingDetail)
                        .withConsistentRead(false);

        List<BookingDetail> details = query(query);
        
        Set<String> bookingIds = details.stream().map(detail -> detail.getBookingId()).collect(Collectors.toSet());
        
        logger.debug(String.format("Found %d bookingIds for carrierId %s, carrierReferenceNumber %s", bookingIds.size(), carrierId, carrierReferenceNumber));
        
        return findByBookingIds(bookingIds);
    }

    public List<BookingDetail> findBySubmitterIdAndShipmentId(String bookerId, String shipmentId)
            throws Exception {

    	BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setBookerId(bookerId);
        bookingDetail.setShipmentId(shipmentId);

        DynamoDBQueryExpression<BookingDetail> query =
                new DynamoDBQueryExpression<BookingDetail>()
                        .withIndexName(BookingDetail.BOOKER_ID_SHIPMENT_ID_INDEX)
                        .withHashKeyValues(bookingDetail)
                        .withRangeKeyCondition("shipmentId",
                            (new Condition().withComparisonOperator(ComparisonOperator.EQ)
                                .withAttributeValueList(new AttributeValue().withS(shipmentId))))
                        .withConsistentRead(false);




        List<BookingDetail> details = query(query);
        
        Set<String> bookingIds = details.stream().map(detail -> detail.getBookingId()).collect(Collectors.toSet());

        logger.debug(String.format("Found %d bookingIds for bookerId %s, shipmentId %s", bookingIds.size(), bookerId, shipmentId));
        
        return findByBookingIds(bookingIds);
    }

}
