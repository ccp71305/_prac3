package com.inttra.mercury.booking.elasticsearch;

import org.junit.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.elasticsearch.Coordinates;

public class CoordinateTest {

	@Test
	public void testParseCoordinate4() {
		Assert.assertArrayEquals(new int[] { 17, 1, 0 }, Coordinates.toDegreeMinuteSecond("1701N"));
		Assert.assertArrayEquals(new int[] { 17, 1, 0 }, Coordinates.toDegreeMinuteSecond("1701E"));
		Assert.assertArrayEquals(new int[] { -17, 1, 0 }, Coordinates.toDegreeMinuteSecond("1701S"));
		Assert.assertArrayEquals(new int[] { -17, 1, 0 }, Coordinates.toDegreeMinuteSecond("1701W"));
	}
	
	@Test
	public void testParseCoordinate5() {
		Assert.assertArrayEquals(new int[] { 64, 17, 0 }, Coordinates.toDegreeMinuteSecond("06417N"));
		Assert.assertArrayEquals(new int[] { 64, 17, 0 }, Coordinates.toDegreeMinuteSecond("06417E"));
		Assert.assertArrayEquals(new int[] { -64, 17, 0 }, Coordinates.toDegreeMinuteSecond("06417S"));
		Assert.assertArrayEquals(new int[] { -64, 17, 0 }, Coordinates.toDegreeMinuteSecond("06417W"));
	}
	
	@Test
	public void testToDecimal() {
		Assert.assertEquals(-18.213, Coordinates.toDecimal(-18, 12, 46), 3);
	}
	
	@Test
	public void testParseCoordinateX() {
		Coordinates c = Coordinates.parseCoordinate("4331N 73113W");
		Assert.assertNotNull(c);
		Assert.assertEquals(c.getLat(), 43.517, 3);
		Assert.assertEquals(c.getLon(), -74.883, 3);
	}
	
}
