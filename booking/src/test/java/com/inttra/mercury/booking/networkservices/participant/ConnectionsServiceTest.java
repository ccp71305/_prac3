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

        Assert.assertTrue(connectionsService.verify("999999", ConnectionType.CARRIER, "888999"));
    }

    @Test(groups = {"integration"})
    public void testBookingRelationshipDoesNotExistForChildWhenEstablishedAtParent() {

        ConnectionsService connectionsService = getInstance(ConnectionsService.class);

        Assert.assertFalse(connectionsService.verify("999996", ConnectionType.CARRIER, "888999"));
        Assert.assertFalse(connectionsService.verify("999995", ConnectionType.CARRIER,"888999"));
        Assert.assertFalse(connectionsService.verify("999994", ConnectionType.CARRIER, "888999"));
    }

    @Test(groups = {"integration"})
    public void testBookingRelationshipDoesNotExistForSiblingOrParentWhenEstablishedAtChild() {

        ConnectionsService connectionsService = getInstance(ConnectionsService.class);

        // child
        Assert.assertTrue(connectionsService.verify("999996", ConnectionType.CARRIER, "888996"));

        // siblings
        Assert.assertFalse(connectionsService.verify("999995", ConnectionType.CARRIER, "888996"));
        Assert.assertFalse(connectionsService.verify("999994", ConnectionType.CARRIER, "888996"));

        // parent
        Assert.assertFalse(connectionsService.verify("999997", ConnectionType.CARRIER, "888996"));
    }
}
