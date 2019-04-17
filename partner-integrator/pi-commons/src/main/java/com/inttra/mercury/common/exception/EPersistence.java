package com.inttra.mercury.common.exception;

import java.io.Serializable;
import java.sql.SQLException;


public class EPersistence extends ETransaction implements Serializable {
    /**
     * invalid column name
     * e.getErrorCode() == 17006
     */
    private static final long serialVersionUID = -776634890469473919L;
    private int _code = 0;

    public EPersistence() {
        super("Persistence Exception");
    }

    /**
     * Display specified error message
     *
     * @param - message to display
     * @since 1.0
     */
    public EPersistence(SQLException t) {
        this(t.getMessage(), t.getErrorCode());


    }

    public EPersistence(String message) {
        super(message);
    }

    public EPersistence(String s, int code) {
        super(s);
        /*
        if (CPersistenceManager.getInstance().isOracleRACError(code))
			throw new EOracleRAC(s);
		if (code == 1013)
			throw new ERuntimePersistence(s);
		*/
        _code = code;
    }


    public EPersistence(String s, Throwable t) {
        super(s, t);
    }

    public int getErrorCode() {
        return _code;
    }

    public String toString() {
        if (_code != 0)
            return "SQL Exception Code : " + _code + "  Message : " + super.toString();
        else
            return super.toString();
    }


}
