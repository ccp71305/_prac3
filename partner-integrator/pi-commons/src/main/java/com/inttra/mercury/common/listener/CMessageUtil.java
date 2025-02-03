/*
 * @author rvk002
 */
package com.inttra.mercury.common.listener;

import com.inttra.mercury.common.exception.EInvalidMessageException;
import lombok.extern.slf4j.Slf4j;
import org.jdom.DefaultJDOMFactory;
import org.jdom.Document;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;

import java.io.IOException;
import java.io.StringReader;


// TODO: Auto-generated Javadoc

/**
 * The Class CMessageUtil.
 */
@Slf4j
public class CMessageUtil {
    /**
     * The log.
     */

    public static Document buildMessage(String message) throws EInvalidMessageException {
        log.debug("[Method Entry] [buildMessage]");
        Document doc = null;
        SAXBuilder builder = new SAXBuilder(false);

        try {
            builder.setFactory(new DefaultJDOMFactory());
            doc = builder.build(new StringReader(message));

        } catch (JDOMException exception) {
            log.error("JDOM Exception while building Document in parsing wrapper: ",  exception);
            EInvalidMessageException invalidMessageException = new EInvalidMessageException("JDOM Exception while building Document in parsing wrapper");
            invalidMessageException.setStackTrace(exception.getStackTrace());

            throw invalidMessageException;
        } catch (IOException exception) {
            log.error("Exception while building Document: " , exception);
            EInvalidMessageException invalidMessageException = new EInvalidMessageException(message);
            invalidMessageException.setStackTrace(exception.getStackTrace());
            throw invalidMessageException;
        }
        log.debug("[Method Exit] [buildMessage]");
        return doc;
    }
}
