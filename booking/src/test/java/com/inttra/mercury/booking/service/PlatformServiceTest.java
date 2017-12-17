package com.inttra.mercury.booking.service;

import java.util.List;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.model.NetworkParticipant;

public class PlatformServiceTest extends AbstractIntegrationTest {

	@Test(groups={"integration"})
	public void testGetOrganizationPathNotFound() {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(-1239123193);
		
		PlatformService platformService = getInstance(PlatformService.class);
		
		List<NetworkParticipant> org = platformService.getOrganizationPath(actor);

		Assert.assertNotNull(org);
		Assert.assertTrue(org.isEmpty());
	}
	
	@Test(groups={"integration"})
	public void testGetOrganizationPathNoParent() {
		
		InttraPrincipal parentActor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(parentActor.getCompanyId()).thenReturn(834286);
		
		PlatformService platformService = getInstance(PlatformService.class);
		
		List<NetworkParticipant> parent = platformService.getOrganizationPath(parentActor);
		
		Assert.assertNotNull(parent);
		Assert.assertEquals(parent.size(), 1);
		Assert.assertEquals(parent.get(0).getInttraCompanyId(), "834286");
		
	}
	
	@Test(groups={"integration"})
	public void testGetOrganizationPathParent() {
		
		InttraPrincipal childActor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(childActor.getCompanyId()).thenReturn(806707);
		
		PlatformService platformService = getInstance(PlatformService.class);

		List<NetworkParticipant> child = platformService.getOrganizationPath(childActor);
		
		Assert.assertNotNull(child);
		Assert.assertEquals(child.size(), 2);
		Assert.assertEquals(child.get(0).getInttraCompanyId(), "806707");
		Assert.assertEquals(child.get(1).getInttraCompanyId(), "834286");
	}
	
	@Test(groups={"integration"})
	public void testGetOrganizations() {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(834286);
		
		PlatformService platformService = getInstance(PlatformService.class);

		List<NetworkParticipant> children = platformService.getOrganizations(actor);
		
		Assert.assertNotNull(children);
		Assert.assertEquals(children.size(), 4);
		Assert.assertEquals(children.get(0).getId(), 190);
		Assert.assertTrue(children.stream().filter(x -> x.getId() == 191).findFirst().isPresent());
		Assert.assertTrue(children.stream().filter(x -> x.getId() == 192).findFirst().isPresent());
		Assert.assertTrue(children.stream().filter(x -> x.getId() == 193).findFirst().isPresent());

	}
	
	@Test(groups={"integration"})
	public void testGetOrganizationsNotFound() {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(-1239123193);

		PlatformService platformService = getInstance(PlatformService.class);

		List<NetworkParticipant> children = platformService.getOrganizations(actor);
		
		Assert.assertNotNull(children);
		Assert.assertTrue(children.isEmpty());

	}
	
	@Test(groups={"integration"})
	public void testGetOrganizationsNoChildren() {
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(806707);

		PlatformService platformService = getInstance(PlatformService.class);

		List<NetworkParticipant> children = platformService.getOrganizations(actor);
		
		Assert.assertNotNull(children);
		Assert.assertTrue(children.size() == 1);
		Assert.assertEquals(children.get(0).getInttraCompanyId(), "806707");

	}

}
