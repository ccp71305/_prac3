package com.inttra.shared.booking;

import com.inttra.common.EException;
import com.inttra.common.ERuntime;

public enum NStatus {

	Draft(7),

	Confirmed(3),

	Template(8),
	
	Replaced(9),

	Amended(4),

	Declined(6),

	Cancelled(5),

	Pending(2),

	Request(1);

	Integer fStatusId = null;

	String fDescription = null;
/*
	@AEnumTable(table = "BK_STATUS", primaryKey = "STATUS_ID", columns = {

	@AEnumColumn(column = "DESCRIPTION", method = "setDescription"),

	})
	*/
	// Constructors
	// default constuctor
	private NStatus(Integer key) {
		fStatusId = key;
	}

	private void setDescription(String str) {

		fDescription = str;

	}

	public String getDescription() {
		return fDescription;
	}

	public int getCode() {
		return fStatusId;
	}

	public String getName() {
		return name();
	}

	public static NStatus resolve(Integer code) {
		if (code == null)
			return null;
		NStatus[] all = values();
		for (NStatus each : all) {
			if (each.getCode() == code)
				return each;
		}
		throw new ERuntime("NStatus : Invalid Code:" + code);
	}

	public static NStatus resolve(String name) throws EException {
		if (name == null)
			return null;
		try {
			NStatus f = valueOf(NStatus.class, name);
			if (f == null)
				throw new EException("Unable to resolve NStatus " + name);
			return f;
		} catch (IllegalArgumentException e) {
			throw new EException("Unable to resolve NStatus " + name);
		}
	}

    public static NStatus resolveIgnoreCase(String name) {
        if (name == null) {
            return null;
        }
        
        NStatus[] all = values();
        for (NStatus each : all) {
            if (each.getName().equalsIgnoreCase(name)) {
                return each;
            }
        }
        return null;
    }

}