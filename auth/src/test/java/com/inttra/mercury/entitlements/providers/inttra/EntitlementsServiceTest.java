package com.inttra.mercury.entitlements.providers.inttra;

import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.EntitlementsDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class EntitlementsServiceTest {

  private EntitlementsService entitlementsService;
  private EntitlementsDao entitlementsDao;


  @Before
  public void setUp() {
    entitlementsDao = mock(EntitlementsDao.class);
    entitlementsService = new EntitlementsService(entitlementsDao);
  }

  @Test
  public void getEntitlementsForCompanyId() {
    when(entitlementsDao.getEntitlements("1000"))
        .thenReturn(Arrays.asList(Entitlement.builder().module("Booking").build()));
    List<Entitlement> entitlementList = entitlementsService.getEntitlements("1000");
    Assert.assertNotNull(entitlementList);
    Assert.assertEquals(3, entitlementList.size());
  }

  @Test
  public void getEntitlementsForNetworkId() {
    when(entitlementsDao.getEntitlements(100)).thenReturn(Arrays.asList(Entitlement.builder().module("Booking").build()));
    List<Entitlement> entitlementList = entitlementsService.getEntitlements(100);
    Assert.assertNotNull(entitlementList);
    Assert.assertEquals(3, entitlementList.size());
  }

  @Test
  public void getEntitlementsForDefault() {
    List<Entitlement> entitlementList = entitlementsService.getEntitlements(100);
    Assert.assertNotNull(entitlementList);
    Assert.assertEquals(2, entitlementList.size());
  }


}
