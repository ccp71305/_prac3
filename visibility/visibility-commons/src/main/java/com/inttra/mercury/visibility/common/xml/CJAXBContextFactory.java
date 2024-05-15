/*
 * 
 */
package com.inttra.mercury.visibility.common.xml;

import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.util.HashMap;

/**
 * A factory for creating CJAXBContext objects.
 *
 * @author rvk002
 */
public class CJAXBContextFactory {

    public static final String CONTEXT_PATH = "com.inttra.mercury.common.schema.visibility.export.v1";

    /**
     * The partner jaxb context.
     */
    private static JAXBContext partnerJaxbContext;

    /**
     * The jaxb context map.
     */
    private static HashMap<String, JAXBContext> jaxbContextMap = new HashMap<String, JAXBContext>();

    /**
     * Instantiates a new cJAXB context factory.
     */
    private CJAXBContextFactory() {

    }

    /**
     * Gets the single instance of JAXBContext FOR THE PASSED CONTEXT PATH.
     *
     * @param contextPath the context path
     * @return single instance of CJAXBContextFactory
     * @throws JAXBException the jAXB exception
     */
    public static final JAXBContext getJAXBContext(String contextPath) throws JAXBException {
        JAXBContext jaxbContext = jaxbContextMap.get(contextPath);
        if (jaxbContext == null) {
            jaxbContext = JAXBContext.newInstance(contextPath);
            jaxbContextMap.put(contextPath, jaxbContext);

        }
        return jaxbContext;
    }

    /**
     * Gets the partner int jaxb context.
     *
     * @return the partner int jaxb context
     * @throws JAXBException the jAXB exception
     */
    public static final JAXBContext getPartnerIntJAXBContext() throws JAXBException {
        if (partnerJaxbContext == null) {
            partnerJaxbContext = JAXBContext.newInstance(CONTEXT_PATH);

        }
        return partnerJaxbContext;
    }
}
