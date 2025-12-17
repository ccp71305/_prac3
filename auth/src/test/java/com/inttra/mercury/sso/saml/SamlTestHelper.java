package com.inttra.mercury.sso.saml;

import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.auth.common.AuthKeyStore;
import com.inttra.mercury.auth.config.ConsumerServiceConfig;
import com.inttra.mercury.auth.config.IdpConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.config.SpConfig;
import com.inttra.mercury.auth.config.assertion.AssertionAttributeKey;
import com.inttra.mercury.auth.config.assertion.AssertionCustomization;
import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationParameter;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder;
import com.inttra.mercury.sso.saml.services.metadata.ResourceMetadataProvider;
import com.inttra.mercury.util.ResourceHelper;
import jakarta.servlet.http.Cookie;
import org.bouncycastle.asn1.ASN1EncodableVector;
import org.bouncycastle.asn1.ASN1Encoding;
import org.bouncycastle.asn1.ASN1Integer;
import org.bouncycastle.asn1.DERBitString;
import org.bouncycastle.asn1.DERNull;
import org.bouncycastle.asn1.DERSequence;
import org.bouncycastle.asn1.pkcs.PKCSObjectIdentifiers;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.asn1.x509.TBSCertificate;
import org.bouncycastle.asn1.x509.Time;
import org.bouncycastle.asn1.x509.V1TBSCertificateGenerator;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.bouncycastle.openssl.jcajce.JcaPKCS8Generator;
import org.bouncycastle.util.io.pem.PemObject;
import org.joda.time.DateTime;
import org.junit.Assert;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.LogoutRequest;
import org.opensaml.saml2.core.NameID;
import org.opensaml.saml2.core.NameIDType;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.Subject;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.xml.Configuration;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.Unmarshaller;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.opensaml.xml.parse.XMLParserException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.Security;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SamlTestHelper {

    public static final String PASS_PHRASE = "testKeyStorePhase";
    public static final String TEST_SERVICE_NAME = "testServiceName";
    public static final String TEST_IDP_KSPASSWORD = "IDPKeyStorePassword";
    public static final String TEST_SP_KSPASSWORD = "SPKeyStorePassword";
    public static final String TEST_BASE_URL = "https://localhost:8080/auth";
    public static final String INTTRA_IDP_METADATA_FILE = "Inttra.Idp.Metadata.xml";
    public static final String E2OPEN_IDP_METADATA_FILE = "E2open.Idp.Metadata.xml";
    public static final String INTTRA_SP_METADATA_FILE = "Inttra.Sp.Metadata.xml";
    public static final String E2OPEN_SP_METADATA_FILE = "E2open.Sp.Metadata.xml";
    public static final String E2OPEN_IDP_ENTITY_ID = "staging-idp.staging.e2open.com";
    public static final String INTTRA_IDP_ENTITY_ID = "https://api-alpha.inttra.com/saml/idp";
    public static final String INTTRA_SP_ENTITY_ID = "https://api-alpha.inttra.com/saml/sp";
    public static final String E2OPEN_SP_ENTITY_ID = "https://logisticssolution.staging.e2open.com";

    private static DocumentBuilder documentBuilder;

    static {
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        dbFactory.setNamespaceAware(true);
        try {
            documentBuilder = dbFactory.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        }
    }

    public static SamlConfig getSamlConfig() throws Exception {
        return SamlConfig.builder()
                .keyStorePassPhrase(PASS_PHRASE)
                .consumerServiceConfigs(Arrays.asList(getConsumerServiceConfig()))
                .idp(getIdpConfig())
                .sp(getSpConfig())
                .referEntityIds(Arrays.asList("staging.e2open.com|staging-idp.staging.e2open.com","e2open.com|staging-idp.staging.e2open.com"))
                .build();
    }

    public static SamlConfig getSamlConfig(IdpConfig idpConfig, SpConfig spConfig) throws Exception {
        return SamlConfig.builder()
                .keyStorePassPhrase(PASS_PHRASE)
                .consumerServiceConfigs(Arrays.asList(getConsumerServiceConfig()))
                .idp(idpConfig)
                .sp(spConfig)
                .referEntityIds(Arrays.asList("staging.e2open.com|staging-idp.staging.e2open.com","e2open.com|staging-idp.staging.e2open.com"))
                .build();
    }

    public static ConsumerServiceConfig getConsumerServiceConfig() {
        return ConsumerServiceConfig.builder()
                .entityId(E2OPEN_SP_ENTITY_ID)
                .serviceName(TEST_SERVICE_NAME)
                .serviceUrl("http://testserviceurl.com")
                .build();
    }

    public static IdpConfig getIdpConfig() throws Exception {
        KeyPair keyPair = getKeyPair();
        return IdpConfig.builder()
                .privateKey(getEncodedPrivateKey(keyPair))
                .certificate(getEncodedCertificate(keyPair, -5))
                .privateKey2(getEncodedPrivateKey(keyPair))
                .certificate2(getEncodedCertificate(keyPair, 100))
                .clockSkew(300)
                .expiresAfter(300)
                .entityId(INTTRA_IDP_ENTITY_ID)
                .baseUrl(TEST_BASE_URL)
                .keyStorePassword(TEST_SP_KSPASSWORD)
                .build();
    }

    public static IdpConfig getIdpConfigWithCustomization() throws Exception {
        KeyPair keyPair = getKeyPair();
        return IdpConfig.builder()
                .privateKey(getEncodedPrivateKey(keyPair))
                .certificate(getEncodedCertificate(keyPair, 100))
                .clockSkew(300)
                .expiresAfter(300)
                .entityId(INTTRA_IDP_ENTITY_ID)
                .baseUrl(TEST_BASE_URL)
                .keyStorePassword(TEST_SP_KSPASSWORD)
                .assertionCustomizations(Collections.singletonList(getTestAssertionCustom()))
                .build();
    }

    public static IdpConfig getIdpConfigWithMultipleCustomHandlers() throws Exception {
        KeyPair keyPair = getKeyPair();
        return IdpConfig.builder()
                .privateKey(getEncodedPrivateKey(keyPair))
                .certificate(getEncodedCertificate(keyPair, 100))
                .clockSkew(300)
                .expiresAfter(300)
                .entityId(INTTRA_IDP_ENTITY_ID)
                .baseUrl(TEST_BASE_URL)
                .keyStorePassword(TEST_SP_KSPASSWORD)
                .assertionCustomizations(Collections.singletonList(getTestAssertionCustomWithMultipleHandlers()))
                .build();
    }

    private static AssertionCustomization getTestAssertionCustom() {
        return AssertionCustomization.builder()
            .spEntityId(E2OPEN_SP_ENTITY_ID)
            .customizations(Collections.singletonList(Customization.builder()
                    .customizationType(CustomizationType.AppendIDPNameAsSuffix)
                    .parameters(Collections.singletonList(CustomizationParameter.builder().name("suffix").value("inttra-dev").build()))
                    .build()
            ))
            .build();
    }

    private static AssertionCustomization getTestAssertionCustomWithMultipleHandlers() {
        List<Customization> customizations = new ArrayList<>();
        
        // NameID customization
        customizations.add(Customization.builder()
                .customizationType(CustomizationType.AppendIDPNameAsSuffix)
                .parameters(Collections.singletonList(
                    CustomizationParameter.builder().name("suffix").value("inttra-dev").build()
                ))
                .build());

                // Configure attribute key name mappings
        Map<AssertionAttributeKey, String> attributeMapping = new HashMap<>();
        attributeMapping.put(AssertionAttributeKey.FIRST_NAME, "firstName");
        attributeMapping.put(AssertionAttributeKey.LAST_NAME, "lastName");
        attributeMapping.put(AssertionAttributeKey.EMAIL, "emailAddress");
        attributeMapping.put(AssertionAttributeKey.COMPANY_NAME, "companyName");
        
        // ExtendedAttributes customization
        customizations.add(Customization.builder()
                .customizationType(CustomizationType.ExtendedAttributes)
                .parameters(Arrays.asList(
                    CustomizationParameter.builder().name("attribute1").value("value1").build(),
                    CustomizationParameter.builder().name("attribute2").value("value2").build()
                ))
                .assertionAttributesKeyNameMapping(attributeMapping)
                .build());

        
        return AssertionCustomization.builder()
            .spEntityId(E2OPEN_SP_ENTITY_ID)
            .customizations(customizations)
            .build();
    }

    public static SpConfig getSpConfig() throws Exception {
        KeyPair keyPair = getKeyPair();
        return SpConfig.builder()
                .privateKey(getEncodedPrivateKey(keyPair))
                .certificate(getEncodedCertificate(keyPair, 100))
                .clockSkew(300)
                .expiresAfter(300)
                .entityId(INTTRA_SP_ENTITY_ID)
                .baseUrl(TEST_BASE_URL)
                .keyStorePassword(TEST_IDP_KSPASSWORD)
                .build();
    }

    public static KeyPair getKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator kpGen = KeyPairGenerator.getInstance("RSA");
        kpGen.initialize(2048, new SecureRandom());  ;
        return kpGen.generateKeyPair();
    }

    public static String getEncodedPrivateKey(KeyPair keyPair) throws IOException {
        JcaPKCS8Generator gen1 = new JcaPKCS8Generator(keyPair.getPrivate(), null);
        PemObject obj1 = gen1.generate();
        StringWriter sw1 = new StringWriter();
        try (JcaPEMWriter pw = new JcaPEMWriter(sw1)) {
            pw.writeObject(obj1);
        }
        return sw1.toString().replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "").replaceAll(System.lineSeparator(), "");
    }

    private static String getEncodedCertificate(KeyPair keyPair, int expiresInDays) throws Exception {

        Certificate certificate = createSelfSignedCert(keyPair, expiresInDays);
        return new String(Base64.getEncoder().encode(certificate.getEncoded()));
    }

    public static X509Certificate createSelfSignedCert(KeyPair keyPair, int expiresInDays)
            throws Exception
    {
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        X500Name dn = new X500Name("CN=Test CA Certificate");
        String sigName = "SHA256withRSA";
        AlgorithmIdentifier algorithmIdentifier = new AlgorithmIdentifier(PKCSObjectIdentifiers.sha256WithRSAEncryption, DERNull.INSTANCE);
        V1TBSCertificateGenerator certGen = new V1TBSCertificateGenerator();

        long time = System.currentTimeMillis();
        Date startDate = new Date(time - 5000);
        Date endDate = new Date(startDate.getTime() + expiresInDays * 86400000l);

        certGen.setSerialNumber(new ASN1Integer(BigInteger.valueOf(System.currentTimeMillis())));
        certGen.setIssuer(dn);
        certGen.setSubject(dn);
        certGen.setStartDate(new Time(startDate));
        certGen.setEndDate(new Time(endDate));
        certGen.setSignature(algorithmIdentifier);
        certGen.setSubjectPublicKeyInfo(SubjectPublicKeyInfo.getInstance(keyPair.getPublic().getEncoded()));

        Signature sig = Signature.getInstance(sigName, BouncyCastleProvider.PROVIDER_NAME);
        sig.initSign(keyPair.getPrivate());
        sig.update(certGen.generateTBSCertificate().getEncoded(ASN1Encoding.DER));
        TBSCertificate tbsCert = certGen.generateTBSCertificate();
        ASN1EncodableVector v = new ASN1EncodableVector();
        v.add(tbsCert);
        v.add(algorithmIdentifier);
        v.add(new DERBitString(sig.sign()));

        return (X509Certificate) CertificateFactory.getInstance("X.509", BouncyCastleProvider.PROVIDER_NAME)
                .generateCertificate(new ByteArrayInputStream(new DERSequence(v).getEncoded(ASN1Encoding.DER)));
    }

    public static EntityDescriptor getIdpMetadata(String fileName) throws IOException, XMLParserException, MetadataProviderException {
        StaticBasicParserPool parserPool =  new StaticBasicParserPool();
        parserPool.initialize();
        return new ResourceMetadataProvider("sso/saml/idp/" + fileName, parserPool).getEntityDescriptor();
    }

    public static EntityDescriptor getSpMetadata(String fileName) throws IOException, XMLParserException, MetadataProviderException {
        StaticBasicParserPool parserPool =  new StaticBasicParserPool();
        parserPool.initialize();
        return new ResourceMetadataProvider("sso/saml/sp/" + fileName, parserPool).getEntityDescriptor();
    }

    public static AuthKeyManager getNewKeyManager(SamlConfig samlConfig) {
        try {
            AuthKeyStore keyStore = new AuthKeyStore(samlConfig);
            return new AuthKeyManager(keyStore.getKeyStore(), keyStore.getEntityIdPasswordMap(), null);
        } catch (Exception e) {
            throw new RuntimeException("Error while creating a new KeyManager", e);
        }
    }

    public static XMLObject unmarshallMessage(String inputMessage, QName qName) {
        try {

            Document messageDocument = documentBuilder.parse(new InputSource(new StringReader(inputMessage)));
            Element messageElem = messageDocument.getDocumentElement();
            Unmarshaller unmarshaller = Configuration.getUnmarshallerFactory().getUnmarshaller(qName);
            return unmarshaller.unmarshall(messageElem);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static LogoutRequest getTestLogoutRequest() {
        LogoutRequest logoutRequest = SAMLMessageBuilder.buildSAMLObject(LogoutRequest.class, LogoutRequest.DEFAULT_ELEMENT_NAME);
        logoutRequest.setIssuer(SAMLMessageBuilder.buildIssuer(E2OPEN_SP_ENTITY_ID));
        logoutRequest.setID(UUID.randomUUID().toString());
        logoutRequest.setIssueInstant(DateTime.now());
        logoutRequest.setDestination("testDestination");
        NameID nameID = SAMLMessageBuilder.buildSAMLObject(NameID.class, NameID.DEFAULT_ELEMENT_NAME);
        nameID.setValue("testuser@inttra.com");
        nameID.setFormat(NameIDType.UNSPECIFIED);
        logoutRequest.setNameID(nameID);
        return logoutRequest;
    }

    public static Response getTestResponseMessage(String userEmailAddress) {
        Response response = SAMLMessageBuilder.buildSAMLObject(Response.class, Response.DEFAULT_ELEMENT_NAME);
        response.setIssuer(SAMLMessageBuilder.buildIssuer(E2OPEN_SP_ENTITY_ID));
        response.setID(UUID.randomUUID().toString());
        response.setIssueInstant(DateTime.now());
        response.setDestination("testDestination");

        response.setStatus(SAMLMessageBuilder.buildStatus("Success"));

        Subject subject = SAMLMessageBuilder.buildSAMLObject(Subject.class, Subject.DEFAULT_ELEMENT_NAME);
        NameID nameID = SAMLMessageBuilder.buildSAMLObject(NameID.class, NameID.DEFAULT_ELEMENT_NAME);
        nameID.setValue(userEmailAddress);
        nameID.setFormat(NameIDType.UNSPECIFIED);
        subject.setNameID(nameID);
        Assertion assertion = SAMLMessageBuilder.buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        assertion.setSubject(subject);
        assertion.setIssuer(SAMLMessageBuilder.buildIssuer(E2OPEN_SP_ENTITY_ID));
        assertion.setID(UUID.randomUUID().toString());
        assertion.setIssueInstant(DateTime.now());
        response.getAssertions().add(assertion);
        return response;
    }

    public static Cookie getAuthCookie() {
        return new Cookie("TOKEN", UUID.randomUUID().toString());
    }

    public static void validateSamlRedirect(String url) throws MalformedURLException {
        URL urlObj = new URL(url);
        Map<String, String> samlMap = new HashMap<>();
        for (String query : urlObj.getQuery().split("&")) {
            String[] samlParam = query.split("=");
            samlMap.put(samlParam[0], samlParam[1]);
        }
        if (samlMap.containsKey("SAMLRequest")) {
            Assert.assertNotNull(samlMap.getOrDefault("SAMLRequest", null));
        } else {
            Assert.assertNotNull(samlMap.getOrDefault("SAMLResponse", null));
        }
        Assert.assertNotNull(samlMap.getOrDefault("Signature", null));
        Assert.assertNotNull(samlMap.getOrDefault("SigAlg", null));
        Assert.assertNotNull(samlMap.getOrDefault("RelayState", null));
    }


    public static XMLObject getXmlObjectFromResource(String resource, QName qName) throws IOException {
        String samlPayload = ResourceHelper.getResourceAsString(resource);
        return unmarshallMessage(samlPayload, qName);
    }
}
