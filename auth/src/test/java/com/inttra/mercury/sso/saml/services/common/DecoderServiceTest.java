package com.inttra.mercury.sso.saml.services.common;

import com.inttra.mercury.utils.saml.Constants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.xml.parse.ParserPool;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class DecoderServiceTest {

  private DecoderService decoderService;

  @Before
  public void setUp() throws Exception {
      decoderService = new DecoderService(mock(ParserPool.class));
  }

  @Test
  public void getDecoder() {
    SAMLMessageDecoder decoder = decoderService.getDecoder(Constants.HTTPMETHOD_GET);
    Assert.assertNotNull(decoder);
    Assert.assertTrue(decoder instanceof CustomHttpGetDecoder);

    decoder = decoderService.getDecoder(Constants.HTTPMETHOD_POST);
    Assert.assertNotNull(decoder);
    Assert.assertTrue(decoder instanceof CustomHttpPostDecoder);
  }

  @Test(expected = RuntimeException.class)
  public void getDecoderEx() {
    SAMLMessageDecoder decoder = decoderService.getDecoder("N/A");
  }
}
