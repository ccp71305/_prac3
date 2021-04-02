package com.inttra.mercury.sso.saml.services.metadata;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.KeyDescriptor;
import org.opensaml.xml.Configuration;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.Marshaller;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.io.Unmarshaller;
import org.opensaml.xml.io.UnmarshallingException;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.parse.XMLParserException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.credential.UsageType;
import org.opensaml.xml.security.keyinfo.KeyInfoGenerator;
import org.opensaml.xml.security.x509.X509KeyInfoGeneratorFactory;
import org.opensaml.xml.util.XMLHelper;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.nio.charset.Charset;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;

@Slf4j
public class MetadataHelper {

    private static Unmarshaller unmarshaller;
    private static Marshaller marshaller;
    private static final Charset UTF_CHARSET = Charset.forName("UTF-8");
    private static StaticBasicParserPool parserPool;

    static {
        unmarshaller = Configuration.getUnmarshallerFactory().getUnmarshaller(EntityDescriptor.DEFAULT_ELEMENT_NAME);
        marshaller = Configuration.getMarshallerFactory().getMarshaller(EntityDescriptor.DEFAULT_ELEMENT_NAME);

        if(unmarshaller == null || marshaller == null) {
            throw new IllegalStateException("SAML Configuration not set. Please execute DefaultBootstrap.bootstrap()");
        }
        parserPool = new StaticBasicParserPool();
        try {
            parserPool.initialize();
            log.info("Parser pool initialized");
        }
        catch (XMLParserException xe) {
            throw new RuntimeException(xe);
        }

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
            Document document = parserPool.parse(IOUtils.toInputStream(metadataXml, UTF_CHARSET));
            return (EntityDescriptor) unmarshaller.unmarshall(document.getDocumentElement());
        }catch (Exception ex) {
            throw new UnmarshallingException("Error while converting string to Metadata : ", ex);
        }
    }

    public static String marshallMetadata(XMLObject entityDescriptor) throws MarshallingException {
        try{
            Element element = marshaller.marshall(entityDescriptor);
            return XMLHelper.nodeToString(element);
        }
        catch (Exception ex) {
            throw new MarshallingException("Error while converting metadata to string: ", ex);
        }
    }
}
