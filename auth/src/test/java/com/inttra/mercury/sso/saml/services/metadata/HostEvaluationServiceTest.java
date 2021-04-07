package com.inttra.mercury.sso.saml.services.metadata;

import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.saml.model.EntityReferrer;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class HostEvaluationServiceTest {

  private ServiceCache<String, Set<EntityReferrer>> referrerHostCache;
  private HostEvaluationService hostEvaluationService;

  @Before
  public void setUp() throws Exception {
    referrerHostCache = mock(ServiceCache.class);
    hostEvaluationService = new HostEvaluationService(referrerHostCache);
    EntityReferrer entityReferrer = EntityReferrer.builder().referrerHosts(new HashSet<>(Arrays.asList("e2open.com"))).entityId("test.entity.com").build();
    when(referrerHostCache.getValue("REFERRER_HOST_KEY")).thenReturn(Optional.of(Collections.singleton(entityReferrer)));
  }

  @Test
  public void isSAMLHost() {
    Assert.assertTrue(hostEvaluationService.isSAMLHost("test.e2open.com"));
    Assert.assertTrue(hostEvaluationService.isSAMLHost("e2open.com"));
    Assert.assertFalse(hostEvaluationService.isSAMLHost("teste2open.com"));
    Assert.assertFalse(hostEvaluationService.isSAMLHost("test-e2open.com"));
  }

  @Test
  public void getEntityIdForHost() {
    String entityId = "test.entity.com";
    Assert.assertEquals(entityId, hostEvaluationService.getEntityIdForHost("test.e2open.com"));
    Assert.assertEquals(entityId, hostEvaluationService.getEntityIdForHost("staging.e2open.com"));
    Assert.assertEquals(entityId, hostEvaluationService.getEntityIdForHost("e2open.com"));
    Assert.assertNull(hostEvaluationService.getEntityIdForHost("NotFound.com"));
  }
}
