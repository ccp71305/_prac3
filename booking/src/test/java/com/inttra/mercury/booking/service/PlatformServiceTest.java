package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import java.util.List;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class PlatformServiceTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetOrganizationPathNotFound() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(-1239123193);

        PlatformService platformService = getInstance(PlatformService.class);

        List<NetworkParticipant> org = platformService.getOrganizationPath(actor);

        Assert.assertNotNull(org);
        Assert.assertTrue(org.isEmpty());
    }

    @Test(groups = {"integration"})
    public void testGetOrganizationPathNoParent() {

        InttraPrincipal parentActor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(parentActor.getCompanyId()).thenReturn(999999);

        PlatformService platformService = getInstance(PlatformService.class);

        List<NetworkParticipant> parent = platformService.getOrganizationPath(parentActor);

        Assert.assertNotNull(parent);
        Assert.assertEquals(parent.size(), 1);
        Assert.assertEquals(parent.get(0).getInttraCompanyId(), "999999");
    }

    @Test(groups = {"integration"})
    public void testGetOrganizationPathParent() {

        InttraPrincipal childActor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(childActor.getCompanyId()).thenReturn(999996);

        PlatformService platformService = getInstance(PlatformService.class);

        List<NetworkParticipant> child = platformService.getOrganizationPath(childActor);

        Assert.assertNotNull(child);
        Assert.assertEquals(child.size(), 2);
        Assert.assertEquals(child.get(0).getInttraCompanyId(), "999996");
        Assert.assertEquals(child.get(1).getInttraCompanyId(), "999997");
    }

    @Test(groups = {"integration"})
    public void testGetOrganizations() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999997);

        PlatformService platformService = getInstance(PlatformService.class);

        List<NetworkParticipant> children = platformService.getOrganizations(actor);

        Assert.assertNotNull(children);
        Assert.assertEquals(children.size(), 4);
        Assert.assertEquals(children.get(0).getInttraCompanyId(), "999997");
        Assert.assertTrue(
            children
                .stream()
                .filter(x -> x.getInttraCompanyId().equals("999996"))
                .findFirst()
                .isPresent());
        Assert.assertTrue(
            children
                .stream()
                .filter(x -> x.getInttraCompanyId().equals("999995"))
                .findFirst()
                .isPresent());
        Assert.assertTrue(
            children
                .stream()
                .filter(x -> x.getInttraCompanyId().equals("999994"))
                .findFirst()
                .isPresent());
    }

    @Test(groups = {"integration"})
    public void testGetOrganizationsNotFound() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(-1239123193);

        PlatformService platformService = getInstance(PlatformService.class);

        List<NetworkParticipant> children = platformService.getOrganizations(actor);

        Assert.assertNotNull(children);
        Assert.assertTrue(children.isEmpty());
    }

    @Test(groups = {"integration"})
    public void testGetOrganizationsNoChildren() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999999);

        PlatformService platformService = getInstance(PlatformService.class);

        List<NetworkParticipant> children = platformService.getOrganizations(actor);

        Assert.assertNotNull(children);
        Assert.assertTrue(children.size() == 1);
        Assert.assertEquals(children.get(0).getInttraCompanyId(), "999999");
    }

    @Test(groups = {"integration"})
    public void testBookingRelationshipExistsDirect() {

        PlatformService platformService = getInstance(PlatformService.class);

        Assert.assertTrue(platformService.bookingRelationshipExists("888999", "999999"));
    }

    @Test(groups = {"integration"})
    public void testBookingRelationshipExistsForChildWhenEstablishedAtParent() {

        PlatformService platformService = getInstance(PlatformService.class);

        Assert.assertTrue(platformService.bookingRelationshipExists("888999", "999996"));
        Assert.assertTrue(platformService.bookingRelationshipExists("888999", "999995"));
        Assert.assertTrue(platformService.bookingRelationshipExists("888999", "999994"));
    }

    @Test(groups = {"integration"})
    public void testBookingRelationshipDoesNotExistForSiblingOrParentWhenEstablishedAtChild() {

        PlatformService platformService = getInstance(PlatformService.class);

        // child
        Assert.assertTrue(platformService.bookingRelationshipExists("888996", "999996"));

        // siblings
        Assert.assertFalse(platformService.bookingRelationshipExists("888996", "999995"));
        Assert.assertFalse(platformService.bookingRelationshipExists("888996", "999994"));

        // parent
        Assert.assertFalse(platformService.bookingRelationshipExists("888996", "999997"));
    }
}
