package com.inttra.mercury.booking.elasticsearch;

import java.time.LocalDateTime;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;

public class IndexedBookingTest {

	@Test
	public void testToLocalDateTimeNoTime() {
		
		LocationDate date = new LocationDate(LocationDateType.EstimatedArrivalDate, "20180401", DateFormat.CCYYMMDD);
		
		LocalDateTime localDateTime = IndexedBooking.toLocalDateTime(date);
		
		Assert.assertNotNull(localDateTime);
		Assert.assertEquals(localDateTime, LocalDateTime.parse("2018-04-01T00:00:00"));
		
	}
	
	@Test
	public void testToLocalDateTimeHoursMinutes() {
		LocationDate date = new LocationDate(LocationDateType.EstimatedArrivalDate, "201804010930", DateFormat.CCYYMMDDHHMM);
		
		LocalDateTime localDateTime = IndexedBooking.toLocalDateTime(date);
		
		Assert.assertNotNull(localDateTime);
		Assert.assertEquals(localDateTime, LocalDateTime.parse("2018-04-01T09:30:00"));
		
	}

	@Test
	public void testToLocalDateTimeHoursMinutesSeconds() {
		LocationDate date = new LocationDate(LocationDateType.EstimatedArrivalDate, "20180401234515", DateFormat.CCYYMMDDHHMMSS);
		
		LocalDateTime localDateTime = IndexedBooking.toLocalDateTime(date);
		
		Assert.assertNotNull(localDateTime);
		Assert.assertEquals(localDateTime, LocalDateTime.parse("2018-04-01T23:45:15"));
		
	}

}
