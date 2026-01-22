package com.inttra.mercury.sso.saml.services.common;

import jakarta.servlet.ServletRequest;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.opensaml.xml.security.credential.UsageType;

import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.Collection;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Test class for CustomeServletRequestX509CredentialAdapter with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class CustomeServletRequestX509CredentialAdapterTest {

    @Mock
    private ServletRequest servletRequest;

    @Mock
    private X509Certificate certificate1;

    @Mock
    private X509Certificate certificate2;

    @Mock
    private X509Certificate certificate3;

    @Mock
    private PublicKey publicKey1;

    @Mock
    private PublicKey publicKey2;

    @Mock
    private PublicKey publicKey3;

    @Before
    public void setUp() {
        // Mock the getPublicKey() method for all certificates
        // This is required because BasicX509Credential.setEntityCertificate() 
        // internally accesses the certificate's public key
        when(certificate1.getPublicKey()).thenReturn(publicKey1);
        when(certificate2.getPublicKey()).thenReturn(publicKey2);
        when(certificate3.getPublicKey()).thenReturn(publicKey3);
    }

    // ========== Constructor Tests - Success Cases ==========

    @Test
    public void testConstructor_WithSingleCertificate_Success() {
        // Arrange
        X509Certificate[] certs = {certificate1};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        assertNotNull(adapter);
        assertEquals(certificate1, adapter.getEntityCertificate());
        assertEquals(UsageType.SIGNING, adapter.getUsageType());
        verify(servletRequest).getAttribute("jakarta.servlet.request.X509Certificate");
    }

    @Test
    public void testConstructor_WithMultipleCertificates_UsesFirstAsEntity() {
        // Arrange
        X509Certificate[] certs = {certificate1, certificate2, certificate3};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        assertNotNull(adapter);
        assertEquals(certificate1, adapter.getEntityCertificate());
        Collection<X509Certificate> chain = adapter.getEntityCertificateChain();
        assertNotNull(chain);
        assertEquals(3, chain.size());
        verify(servletRequest).getAttribute("jakarta.servlet.request.X509Certificate");
    }

    @Test
    public void testConstructor_WithCertificateChain_StoresAllCertificates() {
        // Arrange
        X509Certificate[] certs = {certificate1, certificate2};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        Collection<X509Certificate> chain = adapter.getEntityCertificateChain();
        assertNotNull(chain);
        assertEquals(2, chain.size());
        assertTrue(chain.contains(certificate1));
        assertTrue(chain.contains(certificate2));
    }

    @Test
    public void testConstructor_SetsUsageTypeToSigning() {
        // Arrange
        X509Certificate[] certs = {certificate1};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        assertEquals(UsageType.SIGNING, adapter.getUsageType());
    }

    // ========== Constructor Tests - Failure Cases ==========

    @Test
    public void testConstructor_WithNullCertificateAttribute_ThrowsException() {
        // Arrange
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new CustomeServletRequestX509CredentialAdapter(servletRequest);
        });

        assertTrue(exception.getMessage().contains("Servlet request does not contain X.509 certificates"));
        assertTrue(exception.getMessage().contains("jakarta.servlet.request.X509Certificate"));
    }

    @Test
    public void testConstructor_WithEmptyCertificateArray_ThrowsException() {
        // Arrange
        X509Certificate[] certs = {};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new CustomeServletRequestX509CredentialAdapter(servletRequest);
        });

        assertTrue(exception.getMessage().contains("Servlet request does not contain X.509 certificates"));
    }

    @Test
    public void testConstructor_WithNonCertificateAttribute_ThrowsException() {
        // Arrange
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate"))
            .thenReturn("not-a-certificate");

        // Act & Assert
        try {
            new CustomeServletRequestX509CredentialAdapter(servletRequest);
            fail("Should have thrown ClassCastException");
        } catch (ClassCastException e) {
            // Expected exception
        }
    }

    // ========== getAttribute Method Tests ==========

    @Test
    public void testConstructor_UsesCorrectAttributeName() {
        // Arrange
        X509Certificate[] certs = {certificate1};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        verify(servletRequest).getAttribute("jakarta.servlet.request.X509Certificate");
        verify(servletRequest, never()).getAttribute("javax.servlet.request.X509Certificate"); // old attribute name
    }

    // ========== Integration Tests ==========

    @Test
    public void testConstructor_WithRealScenario_WorksCorrectly() {
        // Arrange
        X509Certificate[] certs = {certificate1, certificate2, certificate3};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        // Verify entity certificate (first in chain)
        assertEquals(certificate1, adapter.getEntityCertificate());
        
        // Verify usage type
        assertEquals(UsageType.SIGNING, adapter.getUsageType());
        
        // Verify certificate chain
        Collection<X509Certificate> chain = adapter.getEntityCertificateChain();
        assertEquals(3, chain.size());
        
        // Verify all certificates are in chain
        assertTrue(chain.contains(certificate1));
        assertTrue(chain.contains(certificate2));
        assertTrue(chain.contains(certificate3));
    }

    @Test
    public void testConstructor_VerifyConstantValue() {
        // Assert
        assertEquals("jakarta.servlet.request.X509Certificate", 
                    CustomeServletRequestX509CredentialAdapter.X509_CERT_REQUEST_ATTRIBUTE);
    }

    @Test
    public void testConstructor_SingleCertificateInChain_EntityAndChainConsistent() {
        // Arrange
        X509Certificate[] certs = {certificate1};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        assertEquals(certificate1, adapter.getEntityCertificate());
        Collection<X509Certificate> chain = adapter.getEntityCertificateChain();
        assertEquals(1, chain.size());
        assertTrue(chain.contains(certificate1));
    }

    @Test
    public void testConstructor_MultipleCalls_WithDifferentRequests() {
        // Arrange
        ServletRequest request1 = mock(ServletRequest.class);
        ServletRequest request2 = mock(ServletRequest.class);
        X509Certificate[] certs1 = {certificate1};
        X509Certificate[] certs2 = {certificate2, certificate3};
        
        when(request1.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs1);
        when(request2.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs2);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter1 = 
            new CustomeServletRequestX509CredentialAdapter(request1);
        CustomeServletRequestX509CredentialAdapter adapter2 = 
            new CustomeServletRequestX509CredentialAdapter(request2);

        // Assert
        assertEquals(certificate1, adapter1.getEntityCertificate());
        assertEquals(1, adapter1.getEntityCertificateChain().size());
        
        assertEquals(certificate2, adapter2.getEntityCertificate());
        assertEquals(2, adapter2.getEntityCertificateChain().size());
    }

    // ========== Edge Cases ==========

    @Test
    public void testConstructor_WithNullElementInCertificateArray_HandlesGracefully() {
        // Arrange
        X509Certificate[] certs = {certificate1, null, certificate2};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        assertNotNull(adapter);
        assertEquals(certificate1, adapter.getEntityCertificate());
        // Chain should contain all elements including null
        assertEquals(3, adapter.getEntityCertificateChain().size());
    }

    @Test
    public void testConstructor_VerifyInheritance() {
        // Arrange
        X509Certificate[] certs = {certificate1};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        // Verify it's an instance of the parent class
        assertTrue(adapter instanceof org.opensaml.xml.security.x509.BasicX509Credential);
        assertTrue(adapter instanceof org.opensaml.xml.security.x509.X509Credential);
    }

    @Test
    public void testConstructor_OnlyFirstCertificateSetAsEntity() {
        // Arrange
        X509Certificate[] certs = {certificate1, certificate2, certificate3};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        // Only first certificate should be set as entity certificate
        assertEquals(certificate1, adapter.getEntityCertificate());
        assertNotEquals(certificate2, adapter.getEntityCertificate());
        assertNotEquals(certificate3, adapter.getEntityCertificate());
    }

    @Test
    public void testConstructor_CertificateChainPreservesOrder() {
        // Arrange
        X509Certificate[] certs = {certificate1, certificate2, certificate3};
        when(servletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        CustomeServletRequestX509CredentialAdapter adapter = 
            new CustomeServletRequestX509CredentialAdapter(servletRequest);

        // Assert
        Collection<X509Certificate> chain = adapter.getEntityCertificateChain();
        assertNotNull(chain);
        assertEquals(3, chain.size());
        
        // Convert to array to check order (assuming ArrayList is used internally)
        X509Certificate[] chainArray = chain.toArray(new X509Certificate[0]);
        assertEquals(certificate1, chainArray[0]);
        assertEquals(certificate2, chainArray[1]);
        assertEquals(certificate3, chainArray[2]);
    }

    // ========== Constant Field Tests ==========

    @Test
    public void testConstant_X509CertRequestAttribute_HasCorrectValue() {
        // Assert
        assertEquals("jakarta.servlet.request.X509Certificate",
                    CustomeServletRequestX509CredentialAdapter.X509_CERT_REQUEST_ATTRIBUTE);
    }

    @Test
    public void testConstant_X509CertRequestAttribute_IsPublicStatic() throws NoSuchFieldException {
        // Assert
        assertTrue(java.lang.reflect.Modifier.isPublic(
            CustomeServletRequestX509CredentialAdapter.class
                .getField("X509_CERT_REQUEST_ATTRIBUTE").getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isStatic(
            CustomeServletRequestX509CredentialAdapter.class
                .getField("X509_CERT_REQUEST_ATTRIBUTE").getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isFinal(
            CustomeServletRequestX509CredentialAdapter.class
                .getField("X509_CERT_REQUEST_ATTRIBUTE").getModifiers()));
    }
}
