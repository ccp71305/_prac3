package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.networkservices.connections.ConnectionsService;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 *
 */
public class ConnectionsServiceTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testBookingRelationshipExistsDirect() {

        ConnectionsService connectionsService = getInstance(ConnectionsService.class);

        Assert.assertTrue(connectionsService.verify("888999", ConnectionType.CARRIER, "999999"));
    }

    @Test(groups = {"integration"})
    public void testBookingRelationshipDoesNotExistForChildWhenEstablishedAtParent() {

        ConnectionsService connectionsService = getInstance(ConnectionsService.class);

        Assert.assertFalse(connectionsService.verify("888999", ConnectionType.CARRIER, "999996"));
        Assert.assertFalse(connectionsService.verify("888999", ConnectionType.CARRIER,"999995"));
        Assert.assertFalse(connectionsService.verify("888999", ConnectionType.CARRIER, "999994"));
    }

    @Test(groups = {"integration"})
    public void testBookingRelationshipDoesNotExistForSiblingOrParentWhenEstablishedAtChild() {

        ConnectionsService connectionsService = getInstance(ConnectionsService.class);

        // child
        Assert.assertTrue(connectionsService.verify("888996", ConnectionType.CARRIER, "999996"));

        // siblings
        Assert.assertFalse(connectionsService.verify("888996", ConnectionType.CARRIER, "999995"));
        Assert.assertFalse(connectionsService.verify("888996", ConnectionType.CARRIER, "999994"));

        // parent
        Assert.assertFalse(connectionsService.verify("888996", ConnectionType.CARRIER, "999997"));
    }
}
