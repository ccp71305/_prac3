package com.inttra.mercury.sso.saml.services.common;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.joda.time.DateTime;
import org.opensaml.Configuration;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.Attribute;
import org.opensaml.saml2.core.AttributeStatement;
import org.opensaml.saml2.core.AttributeValue;
import org.opensaml.saml2.core.Audience;
import org.opensaml.saml2.core.AudienceRestriction;
import org.opensaml.saml2.core.AuthenticatingAuthority;
import org.opensaml.saml2.core.AuthnContext;
import org.opensaml.saml2.core.AuthnContextClassRef;
import org.opensaml.saml2.core.AuthnStatement;
import org.opensaml.saml2.core.Conditions;
import org.opensaml.saml2.core.Issuer;
import org.opensaml.saml2.core.NameID;
import org.opensaml.saml2.core.NameIDType;
import org.opensaml.saml2.core.Status;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.saml2.core.Subject;
import org.opensaml.saml2.core.SubjectConfirmation;
import org.opensaml.saml2.core.SubjectConfirmationData;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.XMLObjectBuilderFactory;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.io.UnmarshallingException;
import org.opensaml.xml.parse.ParserPool;
import org.opensaml.xml.parse.XMLParserException;
import org.opensaml.xml.schema.XSString;
import org.opensaml.xml.schema.impl.XSStringBuilder;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.SecurityHelper;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.signature.SignableXMLObject;
import org.opensaml.xml.signature.Signature;
import org.opensaml.xml.signature.SignatureConstants;
import org.opensaml.xml.signature.SignatureException;
import org.opensaml.xml.signature.Signer;
import org.opensaml.xml.util.XMLHelper;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.namespace.QName;
import java.io.IOException;
import java.io.StringReader;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class SAMLMessageBuilder {


    public static final int NOT_BEFORE_IN_SECONDS = 180;
    public static final int NOT_ON_OR_AFTER_IN_SECONDS = 180;

    private static final String ATTRIBUTE_NAME_STR = "Name";
    private static final String ATTRIBUTE_COMPANY_NAME_STR = "CompanyName";

    private static final XMLObjectBuilderFactory builderFactory = Configuration.getBuilderFactory();

    public static <T> T buildSAMLObject(final Class<T> objectClass, QName qName) {
        return (T) builderFactory.getBuilder(qName).buildObject(qName);
    }

    public static Status buildStatus(String value) {
        StatusCode statusCode = buildSAMLObject(StatusCode.class, StatusCode.DEFAULT_ELEMENT_NAME);
        statusCode.setValue(value);
        Status status = buildSAMLObject(Status.class, Status.DEFAULT_ELEMENT_NAME);
        status.setStatusCode(statusCode);
        return status;
    }

    public static Issuer buildIssuer(String issuingEntityName) {
        Issuer issuer = buildSAMLObject(Issuer.class, Issuer.DEFAULT_ELEMENT_NAME);
        issuer.setValue(issuingEntityName);
        issuer.setFormat(NameIDType.ENTITY);
        return issuer;
    }

    public static String randomSAMLId() {
        return "_" + UUID.randomUUID().toString();
    }

    public static String getSamlId(String messageId) {
        return Strings.isNullOrEmpty(messageId) ? randomSAMLId() : "_" + messageId.trim();
    }

    public static String randomId() {
        return UUID.randomUUID().toString();
    }


    public static Assertion buildAssertion(InttraPrincipal principal, Status status, String issuerEntityId, String recipientEntityId,
                                           String assertionConsumerUrl, String inResponseTo) {

        // audiencerestriction
        AudienceRestriction audienceRestriction = getAudienceRestriction(Collections.singletonList(recipientEntityId));
        Conditions conditions = getConditions(audienceRestriction);
        AuthnStatement authnStatement = buildAuthnStatement(new DateTime(), issuerEntityId);

        // build assertion
        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);

        if (status.getStatusCode().getValue().equals(StatusCode.SUCCESS_URI)) {
            // NameId is lowered specifically to support TA SP providers. E2proxy is case in-sensituve
            Subject subject = buildSubject(principal.getName().toLowerCase(), NameIDType.UNSPECIFIED, assertionConsumerUrl, inResponseTo, NOT_ON_OR_AFTER_IN_SECONDS);
            assertion.setSubject(subject);
        }
        assertion.setConditions(conditions);
        assertion.setIssuer(buildIssuer(issuerEntityId));
        assertion.getAuthnStatements().add(authnStatement);
        assertion.getAttributeStatements().add(buildAttributeStatement(principal));
        assertion.setID(randomSAMLId());
        assertion.setIssueInstant(new DateTime());

        return assertion;
    }

    private static Conditions getConditions(AudienceRestriction audienceRestriction) {
        Conditions conditions = buildSAMLObject(Conditions.class, Conditions.DEFAULT_ELEMENT_NAME);
        conditions.setNotBefore(new DateTime().minusSeconds(NOT_BEFORE_IN_SECONDS));
        conditions.setNotOnOrAfter(new DateTime().plusSeconds(NOT_ON_OR_AFTER_IN_SECONDS));
        conditions.getAudienceRestrictions().add(audienceRestriction);
        return conditions;
    }

    private static AudienceRestriction getAudienceRestriction(List<String> recipientEntityIdList) {
        AudienceRestriction audienceRestriction = buildSAMLObject(AudienceRestriction.class, AudienceRestriction.DEFAULT_ELEMENT_NAME);
        for (String recipientEnitityId : recipientEntityIdList) {
            Audience audience = buildSAMLObject(Audience.class, Audience.DEFAULT_ELEMENT_NAME);
            audience.setAudienceURI(recipientEnitityId);
            audienceRestriction.getAudiences().add(audience);
        }
        return audienceRestriction;
    }


    private static AttributeStatement buildAttributeStatement(InttraPrincipal inttraPrincipal) {
        Attribute nameAtt = buildAttribute(ATTRIBUTE_NAME_STR, Attribute.BASIC, Collections.singletonList(inttraPrincipal.getName()));
        Attribute companyNameAtt = buildAttribute(ATTRIBUTE_COMPANY_NAME_STR, Attribute.BASIC, Collections.singletonList(inttraPrincipal.getCompanyName()));
        AttributeStatement attributeStatement = buildSAMLObject(AttributeStatement.class, AttributeStatement.DEFAULT_ELEMENT_NAME);
        attributeStatement.getAttributes().add(nameAtt);
        attributeStatement.getAttributes().add(companyNameAtt);
        return attributeStatement;
    }

    private static Attribute buildAttribute(String name, String nameFormat ,List<String> values) {
        XSStringBuilder xsStringBuilder = (XSStringBuilder) Configuration.getBuilderFactory().getBuilder(XSString.TYPE_NAME);
        Attribute attribute = buildSAMLObject(Attribute.class, Attribute.DEFAULT_ELEMENT_NAME);
        attribute.setName(name);
        attribute.setNameFormat(nameFormat);
        for (String value : values) {
            XSString xsString = xsStringBuilder.buildObject(AttributeValue.DEFAULT_ELEMENT_NAME, XSString.TYPE_NAME);
            xsString.setValue(value);
            attribute.getAttributeValues().add(xsString);
        }
        return attribute;
    }

    private static Subject buildSubject(String nameIdValue, String nameIdType, String recipient, String inResponseTo, Integer notOnOrAfterInSeconds) {
        NameID nameID = buildSAMLObject(NameID.class, NameID.DEFAULT_ELEMENT_NAME);
        nameID.setValue(nameIdValue);
        nameID.setFormat(nameIdType);

        SubjectConfirmation subjectConfirmation = buildSAMLObject(SubjectConfirmation.class, SubjectConfirmation.DEFAULT_ELEMENT_NAME);
        subjectConfirmation.setMethod(SubjectConfirmation.METHOD_BEARER);
        SubjectConfirmationData subjectConfirmationData = buildSAMLObject(SubjectConfirmationData.class, SubjectConfirmationData.DEFAULT_ELEMENT_NAME);
        subjectConfirmationData.setRecipient(recipient);
        subjectConfirmationData.setInResponseTo(inResponseTo);
        subjectConfirmationData.setNotOnOrAfter(new DateTime().plusSeconds(notOnOrAfterInSeconds));
        subjectConfirmation.setSubjectConfirmationData(subjectConfirmationData);

        Subject subject = buildSAMLObject(Subject.class, Subject.DEFAULT_ELEMENT_NAME);
        subject.setNameID(nameID);
        subject.getSubjectConfirmations().add(subjectConfirmation);
        return subject;
    }

    private static AuthnStatement buildAuthnStatement(DateTime authnInstant, String entityID) {

        AuthnContextClassRef authnContextClassRef = buildSAMLObject(AuthnContextClassRef.class, AuthnContextClassRef.DEFAULT_ELEMENT_NAME);
        authnContextClassRef.setAuthnContextClassRef(AuthnContext.PASSWORD_AUTHN_CTX);

        AuthenticatingAuthority authenticatingAuthority = buildSAMLObject(AuthenticatingAuthority.class, AuthenticatingAuthority.DEFAULT_ELEMENT_NAME);
        authenticatingAuthority.setURI(entityID);

        AuthnContext authnContext = buildSAMLObject(AuthnContext.class, AuthnContext.DEFAULT_ELEMENT_NAME);
        authnContext.setAuthnContextClassRef(authnContextClassRef);
        authnContext.getAuthenticatingAuthorities().add(authenticatingAuthority);

        AuthnStatement authnStatement = buildSAMLObject(AuthnStatement.class, AuthnStatement.DEFAULT_ELEMENT_NAME);
        authnStatement.setAuthnContext(authnContext);
        authnStatement.setAuthnInstant(authnInstant);

        return authnStatement;
    }

    public static void signXmlObject(SignableXMLObject signableXMLObject, Credential signingCredential) throws MarshallingException,
            SignatureException, SecurityException {
        if(signableXMLObject == null) {
            throw new RuntimeException("Cannot sign null objects");
        }

        Signature signature = getSignature(signingCredential, SignatureConstants.ALGO_ID_C14N_EXCL_OMIT_COMMENTS);
        signableXMLObject.setSignature(signature);
        marshallToElement(signableXMLObject);
        Signer.signObject(signature);
    }

    public static String encodeSAMLMessage(SignableXMLObject signableXMLObject) throws MarshallingException, IOException {
        String encodedMessage = Base64.getEncoder().encodeToString(marshallToString(signableXMLObject).getBytes());
        return encodedMessage;
    }

    public static String marshallToString(SignableXMLObject signableXMLObject) throws MarshallingException {
        if(signableXMLObject != null) {
            return XMLHelper.nodeToString(marshallToElement(signableXMLObject));
        }
        throw new RuntimeException("Cannot marshall null objects");
    }

    public static XMLObject unmarshallToXmlObject(ParserPool parserPool, String xmlMessage) throws XMLParserException, UnmarshallingException {
        Document messageDoc = parserPool.parse(new StringReader(xmlMessage));
        Element element = messageDoc.getDocumentElement();
        return Configuration.getUnmarshallerFactory().getUnmarshaller(element).unmarshall(element);
    }

    public static Element marshallToElement(SignableXMLObject signableXMLObject) throws MarshallingException {
        return Configuration.getMarshallerFactory()
                .getMarshaller(signableXMLObject).marshall(signableXMLObject);
    }

    public static Signature getSignature(Credential credential, String canonicalizationAlgorithm) throws SecurityException {
        Signature signature = buildSAMLObject(Signature.class, Signature.DEFAULT_ELEMENT_NAME);
        signature.setSigningCredential(credential);
        signature.setSignatureAlgorithm(Configuration.getGlobalSecurityConfiguration().getSignatureAlgorithmURI(credential));
        signature.setCanonicalizationAlgorithm(canonicalizationAlgorithm);
        signature.setKeyInfo(SecurityHelper.getKeyInfoGenerator(credential, null, null).generate(credential));
        return signature;
    }
}
