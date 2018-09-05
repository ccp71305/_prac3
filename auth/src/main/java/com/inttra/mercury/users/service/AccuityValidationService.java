package com.inttra.mercury.users.service;

import com.accuity.facfilter.webservice.FilterServiceSoap11BindingStub;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.AuthServiceConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.axis.AxisFault;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.MalformedURLException;
import java.net.URL;
import java.rmi.RemoteException;

@Slf4j
public class AccuityValidationService {

    private final String accuityUrl;
    private final String accuityClientId;

    @Inject
    public AccuityValidationService(AuthServiceConfig authServiceConfig) {
        accuityUrl = authServiceConfig.getAccuityConfig().getAccuityURL();
        accuityClientId = authServiceConfig.getAccuityConfig().getAccuityClientId();
    }

    public boolean checkOFACHit(String firstName, String middleName, String lastName, Integer stagingUserId) throws MalformedURLException, RemoteException {
        try {
            String requestXml = createAccuityRequestXml(firstName, middleName, lastName, stagingUserId);
            FilterServiceSoap11BindingStub wsStub = new FilterServiceSoap11BindingStub(new URL(accuityUrl), null);
            return checkAccuityResponseForHit(wsStub.filterDoc(requestXml));
        } catch (MalformedURLException | RemoteException ex) {
            log.error("Accuity Check Failure: ", ex);
            throw ex;
        }
    }

    private String createAccuityRequestXml(String firstName, String middleName, String lastName, Integer stagingUserId) {
        try {
            DocumentBuilder docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

            Document doc = docBuilder.newDocument();
            Element rootElement = doc.createElement("Request");
            rootElement.setAttribute("ClientID", accuityClientId);
            rootElement.setAttribute("Id", stagingUserId.toString());
            doc.appendChild(rootElement);

            Element id = doc.createElement("Field");
            id.setAttribute("Name", "Id");
            id.setAttribute("UniqueField", "Y");
            id.setAttribute("Category", "ID");
            id.appendChild(doc.createTextNode(stagingUserId.toString()));

            rootElement.appendChild(id);

            Element firstNameElement = doc.createElement("Field");
            firstNameElement.setAttribute("Name", "FirstName");
            firstNameElement.setAttribute("NameField", "Y");
            firstNameElement.setAttribute("Category", "NAME");
            firstNameElement.appendChild(doc.createTextNode(firstName));
            rootElement.appendChild(firstNameElement);

            if (!Strings.isNullOrEmpty(middleName)) {
                Element middleNameElement = doc.createElement("Field");
                middleNameElement.setAttribute("Name", "MiddleName");
                middleNameElement.setAttribute("NameField", "Y");
                middleNameElement.setAttribute("Category", "NAME");
                middleNameElement.appendChild(doc.createTextNode(middleName));
                rootElement.appendChild(middleNameElement);
            }

            if (!Strings.isNullOrEmpty(lastName)) {
                Element lastNameElement = doc.createElement("Field");
                lastNameElement.setAttribute("Name", "LastName");
                lastNameElement.setAttribute("NameField", "Y");
                lastNameElement.setAttribute("Category", "NAME");
                lastNameElement.appendChild(doc.createTextNode(lastName));
                rootElement.appendChild(lastNameElement);
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));
            String output = writer.getBuffer().toString();
            return output;
        } catch (ParserConfigurationException | TransformerException e) {
            log.error("Accuity Request Processing Error: ", e);
            throw new IllegalStateException(e);
        }
    }

    private boolean checkAccuityResponseForHit(String xmlStr) {
        try {
            final DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document responseDocument = builder.parse(new InputSource(new StringReader(xmlStr)));
            if (responseDocument != null) {
                NodeList list = responseDocument.getElementsByTagName("Results");
                Element rootElement = null;
                for (int i = 0; i < list.getLength(); i++) {
                    if (list.item(i) instanceof Element) {
                        rootElement = (Element) list.item(i);
                        break;
                    }
                }
                if (rootElement != null && rootElement.hasAttribute("IsHit")) {
                    String isHit = rootElement.getAttribute("IsHit");
                    if ("N".equals(isHit)) {
                        return false;
                    }
                }
            }
        } catch (Exception e) {
            log.error("Accuity Response Processing Error: ", e);
            throw new IllegalStateException(e);
        }
        return true;
    }

}
