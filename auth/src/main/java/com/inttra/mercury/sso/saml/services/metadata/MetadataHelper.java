package com.inttra.mercury.sso.saml.services.metadata;

import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.KeyDescriptor;
import org.opensaml.xml.Configuration;
import org.opensaml.xml.io.MarshallerFactory;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.io.UnmarshallerFactory;
import org.opensaml.xml.io.UnmarshallingException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.credential.UsageType;
import org.opensaml.xml.security.keyinfo.KeyInfoGenerator;
import org.opensaml.xml.security.x509.X509KeyInfoGeneratorFactory;
import org.opensaml.xml.util.XMLHelper;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;

public class MetadataHelper {

    private static UnmarshallerFactory unmarshallerFactory;
    private static MarshallerFactory marshallerFactory;
    private static DocumentBuilderFactory factory;

    static {
        unmarshallerFactory = Configuration.getUnmarshallerFactory();
        marshallerFactory = Configuration.getMarshallerFactory();
        factory = DocumentBuilderFactory.newInstance();
    }

    public static KeyDescriptor getKeyDescriptorForSigning(Credential credential) throws SecurityException {
        X509KeyInfoGeneratorFactory keyInfoGeneratorFactory = new X509KeyInfoGeneratorFactory();
        keyInfoGeneratorFactory.setEmitEntityCertificate(true);
        KeyInfoGenerator keyInfoGenerator = keyInfoGeneratorFactory.newInstance();

        KeyDescriptor encKeyDescriptor = buildSAMLObject(KeyDescriptor.class, KeyDescriptor.DEFAULT_ELEMENT_NAME);
        encKeyDescriptor.setUse(UsageType.SIGNING);
        encKeyDescriptor.setKeyInfo(keyInfoGenerator.generate(credential));
        return encKeyDescriptor;
    }


    public static EntityDescriptor unmarshallMetdata(String metadataXml) throws UnmarshallingException {
        try {
            Document document = convertStringToDocument(metadataXml);
            return (EntityDescriptor) unmarshallerFactory.getUnmarshaller(document.getDocumentElement())
                    .unmarshall(document.getDocumentElement());
        }catch (Exception ex) {
            throw new UnmarshallingException("Error while converting string to Metadata : ", ex);
        }
    }

    public static String marshallMetadata(EntityDescriptor entityDescriptor) throws MarshallingException {
        try{
            Element element = marshallerFactory.getMarshaller(entityDescriptor).marshall(entityDescriptor);
            return convertElementToString(element);
        }
        catch (Exception ex) {
            throw new MarshallingException("Error while converting metadata to string: ", ex);
        }

    }

    public static Document convertStringToDocument(String xmlString) {
        try{
            InputSource inputSource = new InputSource(new StringReader(xmlString));
            return factory.newDocumentBuilder().parse(inputSource);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static String convertElementToString(Element element) {
        return XMLHelper.nodeToString(element);
    }
}
