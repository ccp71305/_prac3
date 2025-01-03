package com.inttra.mercury.booking.networkservices.alias;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Optional;

public class ParticipantAliasServiceTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetAlias() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        Optional<NetworkParticipant> aliasOwner = client.getByInttraCompanyId("1000");

        Assert.assertTrue(aliasOwner.isPresent());

        ParticipantsAliasService participantsAliasService = getInstance(ParticipantsAliasService.class);

        Optional<List<Alias>> alias = participantsAliasService.getByAliasName("CA20", aliasOwner.get().getId());

        Assert.assertTrue(alias.isPresent());
    }

}
