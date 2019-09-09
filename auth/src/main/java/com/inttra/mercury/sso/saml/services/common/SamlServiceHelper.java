package com.inttra.mercury.sso.saml.services.common;

import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.KeyDescriptor;
import org.opensaml.saml2.metadata.impl.KeyDescriptorImpl;
import org.opensaml.ws.transport.http.HttpServletRequestAdapter;
import org.opensaml.ws.transport.http.HttpServletResponseAdapter;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.credential.UsageType;
import org.opensaml.xml.security.keyinfo.KeyInfoGenerator;
import org.opensaml.xml.security.keyinfo.KeyInfoHelper;
import org.opensaml.xml.security.x509.X509KeyInfoGeneratorFactory;
import org.springframework.security.saml.context.SAMLMessageContext;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;

public class SamlServiceHelper {

    public static KeyDescriptor getKeyDescriptorForSigning(Credential credential) throws SecurityException {
        X509KeyInfoGeneratorFactory keyInfoGeneratorFactory = new X509KeyInfoGeneratorFactory();
        keyInfoGeneratorFactory.setEmitEntityCertificate(true);
        KeyInfoGenerator keyInfoGenerator = keyInfoGeneratorFactory.newInstance();

        KeyDescriptor encKeyDescriptor = buildSAMLObject(KeyDescriptor.class, KeyDescriptor.DEFAULT_ELEMENT_NAME);
        encKeyDescriptor.setUse(UsageType.SIGNING);
        encKeyDescriptor.setKeyInfo(keyInfoGenerator.generate(credential));
        return encKeyDescriptor;
    }


    public static void populateGenericContext(HttpServletRequest request, HttpServletResponse response, SAMLMessageContext context) {
        HttpServletRequestAdapter inTransport = new HttpServletRequestAdapter(request);
        HttpServletResponseAdapter outTransport = new HttpServletResponseAdapter(response, request.isSecure());
        request.setAttribute("localContextPath", request.getContextPath());
        //context.setMetadataProvider(this.metadata);
        context.setInboundMessageTransport(inTransport);
        context.setOutboundMessageTransport(outTransport);
        //context.setMessageStorage(this.storageFactory.getMessageStorage(request));
    }

    public static List<X509Certificate> getCerificatesFromEntityDescriptor(EntityDescriptor entityDescriptor) {
        List<X509Certificate> x509CertificateList = new ArrayList<>();
        if(entityDescriptor != null) {

             entityDescriptor.getRoleDescriptors().stream().filter(Objects::nonNull)
                    .map(roleDescriptor -> roleDescriptor.getKeyDescriptors()).flatMap(List::stream)
                    .filter(Objects::nonNull).map(keyDescriptor -> (KeyDescriptorImpl) keyDescriptor)
                    .map(KeyDescriptorImpl::getKeyInfo).filter(Objects::nonNull).forEach(keyInfo -> {
                         try {
                             x509CertificateList.addAll(KeyInfoHelper.getCertificates(keyInfo));
                         } catch (CertificateException e) {
                            throw new RuntimeException("Error while loading certificates... ", e);
                         }
             });
        }
        return x509CertificateList;
    }
}
