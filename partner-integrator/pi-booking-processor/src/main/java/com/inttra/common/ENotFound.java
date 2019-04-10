package com.inttra.common;

import com.inttra.common.EException;

/**
 * Generic data not found exception
 *@author Vitali Klinchik
 *@version 1.0
 */
public class ENotFound extends EException
{
    /**
	 * 
	 */
	private static final long serialVersionUID = -2638374568314623370L;
	private static final String DEFAULT_ERR_MESSAGE = "Can't find what you looking for...";

    /**
     * Default constructor, displays default error message
     *@since 1.0
     */
    public ENotFound()
    {
        super(DEFAULT_ERR_MESSAGE);
    }

    /**
     * Display custom error message
     *@since 1.0
     *@param strMessage - error message to display
     */
    public ENotFound(String strMessage)
    {
        super(strMessage);
    }

}
