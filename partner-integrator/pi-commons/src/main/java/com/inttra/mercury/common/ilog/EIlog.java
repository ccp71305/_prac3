package com.inttra.mercury.common.ilog;


public class EIlog extends Error
{
   	private static final long	serialVersionUID	= 1L;

	public EIlog( String s )
    {
        super(s);
    }
        
    public EIlog(String s, Throwable t) {
        super(s, t);
    }
}
