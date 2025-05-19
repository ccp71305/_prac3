package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class CoordinateTest {

	@Test
	public void testParseCoordinateValidInput() {
		Coordinates coordinates = Coordinates.parseCoordinate("4246N 02326E");
		Assertions.assertEquals(42.766666666666666, coordinates.getLat());
		Assertions.assertEquals(23.433333333333334, coordinates.getLon());
	}

	@Test
	public void testParseCoordinateInvalidLatitude() {
		IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () ->
				Coordinates.parseCoordinate("9146N 02326E"));
		Assertions.assertTrue(exception.getMessage().contains("latitude out of bounds"));
	}

	@Test
	public void testParseCoordinateInvalidLongitude() {
		IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () ->
				Coordinates.parseCoordinate("4246N 18326E"));
		Assertions.assertTrue(exception.getMessage().contains("longitude out of bounds"));
	}

	@Test
	public void testParseCoordinateInvalidFormat() {
		IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () ->
				Coordinates.parseCoordinate("InvalidInput"));
		Assertions.assertTrue(exception.getMessage().contains("Can't parse"));
	}

	@Test
	public void testToDegreeMinuteSecondValidInput() {
		int[] dms = Coordinates.toDegreeMinuteSecond("4246N");
		Assertions.assertArrayEquals(new int[]{42, 46, 0}, dms);
	}

	@Test
	public void testToDegreeMinuteSecondInvalidInput() {
		IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class, () ->
				Coordinates.toDegreeMinuteSecond("InvalidInput"));
	}

	@Test
	public void testToDecimal() {
		double decimal = Coordinates.toDecimal(42, 46, 0);
		Assertions.assertEquals(42.766666666666666, decimal);
	}

	@Test
	public void testEqualsAndHashCode() {
		Coordinates coordinates1 = new Coordinates(42.766666666666666, 23.433333333333334);
		Coordinates coordinates2 = new Coordinates(42.766666666666666, 23.433333333333334);
		Coordinates coordinates3 = new Coordinates(43.0, 24.0);

		Assertions.assertEquals(coordinates1, coordinates2);
		Assertions.assertNotEquals(coordinates1, coordinates3);
		Assertions.assertEquals(coordinates1.hashCode(), coordinates2.hashCode());
		Assertions.assertNotEquals(coordinates1.hashCode(), coordinates3.hashCode());
	}
}