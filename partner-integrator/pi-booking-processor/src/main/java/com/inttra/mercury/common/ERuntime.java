/**
 * $Id: //Eng/Sch/JBoss/MAIN/gen2/modules/common/src/com/inttra/common/ERuntime.java#1 $
 * Copyright (c) 2006 INTTRA. 
 * All rights Reserved.
 */
package com.inttra.mercury.common;

public class ERuntime extends RuntimeException
{
    /**
     * Display specified error message
     * @since 1.0
     * @param s - message to display
     */
    public ERuntime( String s )
    {
        super(s);
    }
        
    /**
     * Constructor
     * @param s Error message
     * @param t Throwable cause
     */
    public ERuntime(String s, Throwable t) {
        super(s, t);
    }
}