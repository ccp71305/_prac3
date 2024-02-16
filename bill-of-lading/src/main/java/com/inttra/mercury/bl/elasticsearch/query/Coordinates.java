package com.inttra.mercury.bl.elasticsearch.query;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Latitude/longitude pair in decimal form.
 */
public class Coordinates {

	static final Pattern COORDINATE_PATTERN = Pattern.compile("(\\d{2,7})(N|S|E|W)");
	
	/**
	 * Parse a coordinate formed as a space-separated latitude/longitude pair
	 * as described here: https://en.wikipedia.org/wiki/ISO_6709#String_expression_.28Annex_H.29
	 * (e.g. "4246N 02326E"). 
	 */
	public static Coordinates parseCoordinate(String coordAsString) {
		String[] latLon = coordAsString.split(" ", 2);
		if (latLon.length == 2) {
			int[] latDms = toDegreeMinuteSecond(latLon[0]);
			int[] lonDms = toDegreeMinuteSecond(latLon[1]);
			double latDec = toDecimal(latDms[0], latDms[1], latDms[2]);
			double lonDec =toDecimal(lonDms[0], lonDms[1], lonDms[2]);
			if (latDec > 90.0 || latDec < -90.0) {
				throw new IllegalArgumentException(String.format("Can't parse %s: latitude out of bounds: %f", coordAsString, latDec));
			}
			if (lonDec > 180.0 || lonDec < -180.0) {
				throw new IllegalArgumentException(String.format("Can't parse %s: longitude out of bounds: %f", coordAsString, lonDec));
			}
			return new Coordinates(latDec, lonDec);
					
		}
		else {
			throw new IllegalArgumentException(String.format("Can't parse: %s", coordAsString));
		}
	}
	
	static int[] toDegreeMinuteSecond(String coordAsString) {

		Matcher m = COORDINATE_PATTERN.matcher(coordAsString);
		m.find();
		String dms = m.group(1);
		String signChar = m.group(2);

		if (dms == null || signChar == null) {
			throw new IllegalArgumentException(String.format("Can't parse coordinate: %s", coordAsString));
		}

		int sign = -1;
		switch (signChar) {
		case "N":
		case "E":
			sign = 1;
			break;
		case "S":
		case "W":
			sign = -1;
			break;
		}

		int degrees = 0;
		int minutes = 0;
		int seconds = 0;
		switch (dms.length()) {
		case 2:
		case 3:
			degrees = Integer.parseInt(dms); 
			break;
		case 4:
			degrees = Integer.parseInt(dms.substring(0, 2));
			minutes = Integer.parseInt(dms.substring(2));
			break;
		case 5:
			// this doesn't match the spec but the port files have lots
			// of 5 digit longitudes where the intention clearly is DDMM.M
			if (dms.startsWith("1") || dms.startsWith("0")) {
				degrees = Integer.parseInt(dms.substring(0, 3));
				minutes = Integer.parseInt(dms.substring(3));
			}
			else {
				degrees = Integer.parseInt(dms.substring(0, 2));
				minutes = Integer.parseInt(dms.substring(2));
			}
			break;
		case 6:
			degrees = Integer.parseInt(dms.substring(0, 2));
			minutes = Integer.parseInt(dms.substring(2, 4));
			seconds = Integer.parseInt(dms.substring(4));
			break;
		case 7:
			degrees = Integer.parseInt(dms.substring(0, 3));
			minutes = Integer.parseInt(dms.substring(3, 5));
			seconds = Integer.parseInt(dms.substring(5));
			break;
		}

		return new int[] { degrees * sign, minutes, seconds };
	}

	public static double toDecimal(int degrees, int minutes, int seconds) {
		return Math.signum(degrees) * (Math.abs(degrees) + (minutes / 60.0) + (seconds / 3600.0));
	}

	private double lat;
	
	private double lon;
	
	public Coordinates() {
		super();
	}
	
	public Coordinates(double lat, double lon) {
		this.lat = lat;
		this.lon = lon;
	}
	
	public double getLat() {
		return lat;
	}
	
	public double getLon() {
		return lon;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		long temp;
		temp = Double.doubleToLongBits(lat);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		temp = Double.doubleToLongBits(lon);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Coordinates other = (Coordinates) obj;
		if (Double.doubleToLongBits(lat) != Double.doubleToLongBits(other.lat))
			return false;
		if (Double.doubleToLongBits(lon) != Double.doubleToLongBits(other.lon))
			return false;
		return true;
	}

}
