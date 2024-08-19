package com.inttra.mercury.visibility.common.booking;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.inttra.mercury.booking.model.BookingDetail;

@DynamoDBTable(
        tableName = "booking_BookingDetail"
)
public class BookingDetailVisibility extends BookingDetail {
}
