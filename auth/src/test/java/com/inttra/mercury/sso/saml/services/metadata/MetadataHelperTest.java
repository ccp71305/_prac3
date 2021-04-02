package com.inttra.mercury.sso.saml.services.metadata;

import com.google.common.base.Strings;
import com.inttra.mercury.utils.misc.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.opensaml.DefaultBootstrap;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.io.UnmarshallingException;

import java.io.IOException;

import static org.junit.Assert.*;

public class MetadataHelperTest {

  @Before
  public void setUp() throws Exception {
    DefaultBootstrap.bootstrap();
  }

  @Test
  public void unmarshallMetdata() throws IOException, UnmarshallingException {
    String metadataXml = ResourceHelper.getResourceAsString("sso/saml/idp/Inttra.Idp.Metadata.xml");
    EntityDescriptor entityDescriptor =  MetadataHelper.unmarshallMetdata(metadataXml);
    Assert.assertNotNull(entityDescriptor);
  }

  @Test(expected = UnmarshallingException.class)
  public void unmarshallMetdataEx() throws UnmarshallingException {
    String metadataXml = "<Invalid></Invalid>";
    MetadataHelper.unmarshallMetdata(metadataXml);
  }

  @Test
  public void marshallMetadata() throws UnmarshallingException, IOException, MarshallingException {
    String metadataXml = ResourceHelper.getResourceAsString("sso/saml/idp/Inttra.Idp.Metadata.xml");
    EntityDescriptor entityDescriptor =  MetadataHelper.unmarshallMetdata(metadataXml);
    Assert.assertNotNull(entityDescriptor);
    String marshalledMetadata = MetadataHelper.marshallMetadata(entityDescriptor);
    Assert.assertFalse(Strings.isNullOrEmpty(marshalledMetadata));
  }

  @Test(expected = MarshallingException.class)
  public void marshallMetadataEx() throws MarshallingException {
    MetadataHelper.marshallMetadata(null);
  }
}
