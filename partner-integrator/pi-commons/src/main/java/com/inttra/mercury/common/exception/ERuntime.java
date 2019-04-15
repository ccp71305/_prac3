/**
 * $Id: //Eng/Sch/JBoss/MAIN/gen2/modules/common/src/com/inttra/common/ERuntime.java#1 $
 * Copyright (c) 2006 INTTRA. 
 * All rights Reserved.
 */
package com.inttra.mercury.common.exception;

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

    /**
     * @author sja002
     *
     */
    public static class EInvalidMessageException extends EException
    {
        private static final long	serialVersionUID	= -5911794121260090671L;
        private String				message;
        private static final String	DEFAULT_MESSAGE		= "The message is invalid or message generation failed";

        public EInvalidMessageException()
        {
            super();
            message = DEFAULT_MESSAGE;
        }

        public EInvalidMessageException(final String message)
        {
            super();
            this.message = message;
        }

        public String getMessage()
        {
            return message;
        }

        public void setMessage(final String strMessage)
        {
            this.message = strMessage;
        }
    }
}