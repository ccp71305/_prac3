package com.inttra.mercury.shared.visibility.exception;

import com.inttra.mercury.common.EException;

/**
 * Exception class for errors while parsing PartnerConfigurations.xml
 * @author srh002
 *
 */
public class EPartnerConfigurationException extends EException
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String				message;
	private static final String	DEFAULT_MESSAGE		= "Parnter configuration loading failed";

	public EPartnerConfigurationException()
	{
		super();
		message = DEFAULT_MESSAGE;
	}

	public EPartnerConfigurationException(final String message)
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
