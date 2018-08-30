package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.util.CollectionSupport;

import java.time.LocalDateTime;
import java.util.Collections;

import org.testng.Assert;
import org.testng.annotations.Test;

public class HaulagePointTest {

	@Test
	public void testCalcEmptyPositioningDate() {
		HaulagePoint haulagePoint0 = new HaulagePoint();
		haulagePoint0.setDates(CollectionSupport.list(
				new HaulageDate(LocalDateTime.parse("2018-07-01T00:00:00"), HaulageDateType.EmptyPickupDate),
				new HaulageDate(LocalDateTime.parse("2018-06-01T00:00:00"), HaulageDateType.EmptyPositioningDate),
				new HaulageDate(LocalDateTime.parse("2018-09-01T00:00:00"), HaulageDateType.ClosingDate)));
		Assert.assertEquals(haulagePoint0.calcEmptyPositioningDate(), new HaulageDate(LocalDateTime.parse("2018-06-01T00:00:00"), HaulageDateType.EmptyPositioningDate));

		HaulagePoint haulagePoint1 = new HaulagePoint();
		Assert.assertNull(haulagePoint1.calcEmptyPositioningDate());
		
		HaulagePoint haulagePoint2 = new HaulagePoint();
		haulagePoint2.setDates(Collections.emptyList());
		Assert.assertNull(haulagePoint2.calcEmptyPositioningDate());
	}
	
	@Test
	public void testIsShipFrom() {
		HaulagePoint haulagePoint0 = new HaulagePoint();
		haulagePoint0.setHaulageParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.ShipFrom)).build());
		Assert.assertTrue(haulagePoint0.isShipFrom());
		
		HaulagePoint haulagePoint1 = new HaulagePoint();
		Assert.assertFalse(haulagePoint1.isShipFrom());
	}

}
