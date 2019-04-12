package com.inttra.mercury.shared.visibility.exception;

import com.inttra.mercury.common.EException;

public class ETransformPayloadException extends EException
{
	private static final long	serialVersionUID	= 4632650347391151060L;

	private String				message;
	private static final String	DEFAULT_MESSAGE		= "The message is invalid or message generation failed";

	public ETransformPayloadException()
	{
		super();
		message = DEFAULT_MESSAGE;
	}

	public ETransformPayloadException(final String message)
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