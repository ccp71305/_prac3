/**
 * $Id: //Eng/Sch/JBoss/MAIN/gen2/modules/common/src/com/inttra/common/EException.java#1 $
 * Copyright (c) 2006 INTTRA.
 * All rights Reserved.
 */
package com.inttra.mercury.common.exception;

/**
 * Generic exception object
 *
 * @author Vitali Klinchik
 * @version 1.0
 * @see ENotFound
 * @see ERecordNotFound
 */
public class EException extends Exception {
    /**
     *
     */
    private static final long serialVersionUID = 7962944549293171860L;
    private static final String DEFAULT_ERR_MESSAGE = "Unexpected exception.";

    /**
     * Display default error message
     *
     * @since 1.0
     */
    public EException() {
        super(DEFAULT_ERR_MESSAGE);
    }

    /**
     * Display specified error message
     *
     * @param s - message to display
     * @since 1.0
     */
    public EException(String s) {
        super(s);
    }

    /**
     * Constructor
     *
     * @param s Error message
     * @param t Throwable cause
     */
    public EException(String s, Throwable t) {
        super(s, t);
    }

    public EException(Throwable t) {
        super(t);
    }
}