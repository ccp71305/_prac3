package com.inttra.mercury.shared.visibility.util;

import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Set;
import java.util.Map.Entry;

import lombok.extern.slf4j.Slf4j;
import org.jdom.CDATA;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.output.XMLOutputter;

import com.inttra.mercury.common.EException;
import com.inttra.mercury.shared.visibility.exception.EInvalidMessageException;

import javax.validation.constraints.Size;

// TODO: Auto-generated Javadoc
/**
 * The Class CIntegratorUtil.
 */
@Slf4j
public class CIntegratorUtil
{

    private static final String				EMPTY_STRING				= "";
	/**
	 * Printable form of the stack trace
	 * @param e Throwable instance
	 * @return StackTrace of the throwable as String
	 */
	public static String getStackTrace(Throwable e){

		String stackTrace = EMPTY_STRING;
		try{
			if (e != null) {
				StringWriter writer = new StringWriter();
				e.printStackTrace(new PrintWriter(writer));
				stackTrace = writer.toString();
			}
		} catch (Throwable t) {
			log.error("Exception in getting stacktrace"+ t.getMessage());
		}
		return stackTrace;
	}

}
