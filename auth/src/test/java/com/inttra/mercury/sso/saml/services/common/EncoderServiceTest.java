package com.inttra.mercury.sso.saml.services.common;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.opensaml.common.binding.encoding.SAMLMessageEncoder;
import org.opensaml.common.xml.SAMLConstants;
import org.opensaml.saml2.binding.encoding.HTTPPostSimpleSignEncoder;
import org.opensaml.saml2.binding.encoding.HTTPRedirectDeflateEncoder;

/**
 * Test class for EncoderService with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class EncoderServiceTest {

    private EncoderService encoderService;

    @Before
    public void setUp() {
        encoderService = new EncoderService();
    }

    // ========== getEncoder Tests ==========

    /**
     * Test getEncoder returns HTTPPostSimpleSignEncoder for POST binding.
     */
    @Test
    public void testGetEncoder_PostBinding() {
        // Act
        SAMLMessageEncoder encoder = encoderService.getEncoder(SAMLConstants.SAML2_POST_BINDING_URI);

        // Assert
        Assert.assertNotNull(encoder);
        Assert.assertTrue(encoder instanceof HTTPPostSimpleSignEncoder);
    }

    /**
     * Test getEncoder returns HTTPRedirectDeflateEncoder for REDIRECT binding.
     */
    @Test
    public void testGetEncoder_RedirectBinding() {
        // Act
        SAMLMessageEncoder encoder = encoderService.getEncoder(SAMLConstants.SAML2_REDIRECT_BINDING_URI);

        // Assert
        Assert.assertNotNull(encoder);
        Assert.assertTrue(encoder instanceof HTTPRedirectDeflateEncoder);
    }

    /**
     * Test getEncoder throws exception for invalid binding.
     */
    @Test(expected = RuntimeException.class)
    public void testGetEncoder_InvalidBinding() {
        // Act
        encoderService.getEncoder("invalid-binding-type");

        // Assert - exception should be thrown
    }

    /**
     * Test getEncoder exception message for invalid binding.
     */
    @Test
    public void testGetEncoder_InvalidBindingExceptionMessage() {
        // Arrange
        String invalidBinding = "custom-invalid-binding";

        try {
            // Act
            encoderService.getEncoder(invalidBinding);
            Assert.fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // Assert
            Assert.assertTrue(e.getMessage().contains("Invalid or not supported binding type"));
            Assert.assertTrue(e.getMessage().contains(invalidBinding));
        }
    }

    /**
     * Test getEncoder throws exception for null binding.
     */
    @Test(expected = RuntimeException.class)
    public void testGetEncoder_NullBinding() {
        // Act
        encoderService.getEncoder(null);

        // Assert - exception should be thrown
    }

    /**
     * Test getEncoder throws exception for empty binding.
     */
    @Test(expected = RuntimeException.class)
    public void testGetEncoder_EmptyBinding() {
        // Act
        encoderService.getEncoder("");

        // Assert - exception should be thrown
    }

    /**
     * Test getEncoder with POST binding constant.
     */
    @Test
    public void testGetEncoder_PostBindingConstant() {
        // Arrange
        String postBinding = "urn:oasis:names:tc:SAML:2.0:bindings:HTTP-POST";

        // Act
        SAMLMessageEncoder encoder = encoderService.getEncoder(postBinding);

        // Assert
        Assert.assertNotNull(encoder);
        Assert.assertTrue(encoder instanceof HTTPPostSimpleSignEncoder);
    }

    /**
     * Test getEncoder with REDIRECT binding constant.
     */
    @Test
    public void testGetEncoder_RedirectBindingConstant() {
        // Arrange
        String redirectBinding = "urn:oasis:names:tc:SAML:2.0:bindings:HTTP-Redirect";

        // Act
        SAMLMessageEncoder encoder = encoderService.getEncoder(redirectBinding);

        // Assert
        Assert.assertNotNull(encoder);
        Assert.assertTrue(encoder instanceof HTTPRedirectDeflateEncoder);
    }

    /**
     * Test getEncoder returns different instances for multiple calls.
     */
    @Test
    public void testGetEncoder_MultipleCallsReturnNewInstances() {
        // Act
        SAMLMessageEncoder encoder1 = encoderService.getEncoder(SAMLConstants.SAML2_POST_BINDING_URI);
        SAMLMessageEncoder encoder2 = encoderService.getEncoder(SAMLConstants.SAML2_POST_BINDING_URI);

        // Assert
        Assert.assertNotNull(encoder1);
        Assert.assertNotNull(encoder2);
        Assert.assertNotSame(encoder1, encoder2);
    }

    /**
     * Test getEncoder for POST and REDIRECT bindings return different types.
     */
    @Test
    public void testGetEncoder_DifferentBindingTypes() {
        // Act
        SAMLMessageEncoder postEncoder = encoderService.getEncoder(SAMLConstants.SAML2_POST_BINDING_URI);
        SAMLMessageEncoder redirectEncoder = encoderService.getEncoder(SAMLConstants.SAML2_REDIRECT_BINDING_URI);

        // Assert
        Assert.assertNotNull(postEncoder);
        Assert.assertNotNull(redirectEncoder);
        Assert.assertNotEquals(postEncoder.getClass(), redirectEncoder.getClass());
    }

    /**
     * Test getEncoder with unsupported SAML binding.
     */
    @Test(expected = RuntimeException.class)
    public void testGetEncoder_UnsupportedSAMLBinding() {
        // Act
        encoderService.getEncoder("urn:oasis:names:tc:SAML:2.0:bindings:HTTP-Artifact");

        // Assert - exception should be thrown
    }

    /**
     * Test getEncoder with SOAP binding throws exception.
     */
    @Test(expected = RuntimeException.class)
    public void testGetEncoder_SOAPBinding() {
        // Act
        encoderService.getEncoder("urn:oasis:names:tc:SAML:2.0:bindings:SOAP");

        // Assert - exception should be thrown
    }

    /**
     * Test getEncoder case sensitivity.
     */
    @Test(expected = RuntimeException.class)
    public void testGetEncoder_CaseSensitive() {
        // Arrange
        String uppercaseBinding = SAMLConstants.SAML2_POST_BINDING_URI.toUpperCase();

        // Act
        encoderService.getEncoder(uppercaseBinding);

        // Assert - exception should be thrown (case matters)
    }

    // ========== Constructor Tests ==========

    /**
     * Test constructor initializes correctly.
     */
    @Test
    public void testConstructor_Initialization() {
        // Act
        EncoderService service = new EncoderService();

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor creates usable service.
     */
    @Test
    public void testConstructor_CreatesUsableService() {
        // Act
        EncoderService service = new EncoderService();
        SAMLMessageEncoder encoder = service.getEncoder(SAMLConstants.SAML2_POST_BINDING_URI);

        // Assert
        Assert.assertNotNull(encoder);
    }

    /**
     * Test getEncoder with whitespace in binding.
     */
    @Test(expected = RuntimeException.class)
    public void testGetEncoder_BindingWithWhitespace() {
        // Act
        encoderService.getEncoder("  " + SAMLConstants.SAML2_POST_BINDING_URI + "  ");

        // Assert - exception should be thrown
    }

    /**
     * Test getEncoder multiple times with same binding.
     */
    @Test
    public void testGetEncoder_SameBindingMultipleTimes() {
        // Act
        SAMLMessageEncoder encoder1 = encoderService.getEncoder(SAMLConstants.SAML2_REDIRECT_BINDING_URI);
        SAMLMessageEncoder encoder2 = encoderService.getEncoder(SAMLConstants.SAML2_REDIRECT_BINDING_URI);
        SAMLMessageEncoder encoder3 = encoderService.getEncoder(SAMLConstants.SAML2_REDIRECT_BINDING_URI);

        // Assert
        Assert.assertNotNull(encoder1);
        Assert.assertNotNull(encoder2);
        Assert.assertNotNull(encoder3);
        Assert.assertTrue(encoder1 instanceof HTTPRedirectDeflateEncoder);
        Assert.assertTrue(encoder2 instanceof HTTPRedirectDeflateEncoder);
        Assert.assertTrue(encoder3 instanceof HTTPRedirectDeflateEncoder);
    }
}
