package com.inttra.mercury.sso.saml.services.metadata;

import com.inttra.mercury.auth.config.ServiceCache;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class HostEvaluationServiceTest {

  private ServiceCache<String, Set<String>> referrerHostCache;
  private HostEvaluationService hostEvaluationService;

  @Before
  public void setUp() throws Exception {
    referrerHostCache = mock(ServiceCache.class);
    hostEvaluationService = new HostEvaluationService(referrerHostCache);
  }

  @Test
  public void isSAMLHost() {

    when(referrerHostCache.getValue("REFERRER_HOST_KEY")).thenReturn(Optional.of(new HashSet<>(Arrays.asList("e2open.com"))));
    Assert.assertTrue(hostEvaluationService.isSAMLHost("test.e2open.com"));
    Assert.assertTrue(hostEvaluationService.isSAMLHost("e2open.com"));
    Assert.assertFalse(hostEvaluationService.isSAMLHost("teste2open.com"));
    Assert.assertFalse(hostEvaluationService.isSAMLHost("test-e2open.com"));

  }
}
