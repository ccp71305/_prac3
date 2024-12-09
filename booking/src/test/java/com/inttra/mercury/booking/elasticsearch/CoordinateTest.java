package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Assertions;
import org.testng.annotations.Test;

public class CoordinateTest {

	@Test
	public void testParseCoordinate4() {
		Assertions.assertArrayEquals(new int[] { 17, 1, 0 }, Coordinates.toDegreeMinuteSecond("1701N"));
		Assertions.assertArrayEquals(new int[] { 17, 1, 0 }, Coordinates.toDegreeMinuteSecond("1701E"));
		Assertions.assertArrayEquals(new int[] { -17, 1, 0 }, Coordinates.toDegreeMinuteSecond("1701S"));
		Assertions.assertArrayEquals(new int[] { -17, 1, 0 }, Coordinates.toDegreeMinuteSecond("1701W"));
	}
	
	@Test
	public void testParseCoordinate5() {
		Assertions.assertArrayEquals(new int[] { 64, 17, 0 }, Coordinates.toDegreeMinuteSecond("06417N"));
		Assertions.assertArrayEquals(new int[] { 64, 17, 0 }, Coordinates.toDegreeMinuteSecond("06417E"));
		Assertions.assertArrayEquals(new int[] { -64, 17, 0 }, Coordinates.toDegreeMinuteSecond("06417S"));
		Assertions.assertArrayEquals(new int[] { -64, 17, 0 }, Coordinates.toDegreeMinuteSecond("06417W"));
	}
	
	@Test
	public void testToDecimal() {
		Assertions.assertEquals(-18.213, Coordinates.toDecimal(-18, 12, 46), 3);
	}
	
	@Test
	public void testParseCoordinateX() {
		Coordinates c = Coordinates.parseCoordinate("4331N 73113W");
		Assertions.assertNotNull(c);
		Assertions.assertEquals(c.getLat(), 43.517, 3);
		Assertions.assertEquals(c.getLon(), -74.883, 3);
	}
	
}
