package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class GeoDistanceTest {

    @Test
    public void testDefaultConstructor() {
        GeoDistance geoDistance = new GeoDistance();
        assertNull(geoDistance.getField());
        assertNull(geoDistance.getCoordinates());
        assertNull(geoDistance.getDistance());
    }

    @Test
    public void testParameterizedConstructor() {
        Coordinates coordinates = new Coordinates();
        GeoDistance geoDistance = new GeoDistance("location", coordinates, "10km");

        assertEquals("location", geoDistance.getField());
        assertEquals(coordinates, geoDistance.getCoordinates());
        assertEquals("10km", geoDistance.getDistance());
    }

    @Test
    public void testGettersAndSetters() {
        GeoDistance geoDistance = new GeoDistance();

        geoDistance.setField("location");
        assertEquals("location", geoDistance.getField());

        Coordinates coordinates = new Coordinates();
        geoDistance.setCoordinates(coordinates);
        assertEquals(coordinates, geoDistance.getCoordinates());

        geoDistance.setDistance("10km");
        assertEquals("10km", geoDistance.getDistance());
    }
}