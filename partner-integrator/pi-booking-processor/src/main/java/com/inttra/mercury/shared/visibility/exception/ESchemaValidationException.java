package com.inttra.mercury.shared.visibility.exception;

import com.inttra.mercury.common.EException;

/**
 * @author sja002
 *
 */
public class ESchemaValidationException extends EException
{
	private static final long	serialVersionUID	= -5911794121260090671L;
	private String				message;
	private static final String	DEFAULT_MESSAGE		= "The message is invalid or message generation failed";

	public ESchemaValidationException()
	{
		super();
		message = DEFAULT_MESSAGE;
	}

	public ESchemaValidationException(final String message)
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
