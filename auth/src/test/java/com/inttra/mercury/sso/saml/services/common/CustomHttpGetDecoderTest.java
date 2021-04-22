package com.inttra.mercury.sso.saml.services.common;

import com.google.common.base.Strings;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.opensaml.common.binding.SAMLMessageContext;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.transport.http.HttpServletRequestAdapter;
import org.opensaml.xml.parse.ParserPool;

import javax.servlet.http.HttpServletRequest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CustomHttpGetDecoderTest {

  private CustomHttpGetDecoder decoder;
  private ParserPool parserPool;

  @Before
  public void setUp() throws Exception {
    parserPool = mock(ParserPool.class);
    decoder = new CustomHttpGetDecoder(parserPool);
  }

  @Test
  public void getActualReceiverEndpointURI() throws MessageDecodingException {
    SAMLMessageContext samlMessageContext = mock(SAMLMessageContext.class);
    HttpServletRequest servletRequest = mock(HttpServletRequest.class);
    when(servletRequest.getRequestURL()).thenReturn(new StringBuffer("http://test.url.com"));
    HttpServletRequestAdapter httpServletRequestAdapter = mock(HttpServletRequestAdapter.class);
    when(httpServletRequestAdapter.getWrappedRequest()).thenReturn(servletRequest);
    when(samlMessageContext.getInboundMessageTransport()).thenReturn(httpServletRequestAdapter);

    String actualUrl = decoder.getActualReceiverEndpointURI(samlMessageContext);
    Assert.assertFalse(Strings.isNullOrEmpty(actualUrl));
    Assert.assertEquals("https://test.url.com", actualUrl);
  }
}
