package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;


@Category(IntegrationTest.class)
public class ParticipantAliasRepositoryTest {

    private static ParticipantAliasRepository participantAliasRepository;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(ParticipantAliasMapper.class, ParticipantAliasReadOnlyMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void before() {
        participantAliasRepository = databaseRule.getInstance(ParticipantAliasRepository.class);
    }

    @Test
    public void searchAliasByOwner() {
        List<Alias> aliasList = participantAliasRepository.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 120, "Bel", false);
        Assert.assertNotNull(aliasList);
        Assert.assertEquals(1, aliasList.size());
        Assert.assertEquals("Beluga", aliasList.get(0).getAlias());

        aliasList = participantAliasRepository.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 120, "Hump", false);
        Assert.assertNotNull(aliasList);
        Assert.assertEquals(0, aliasList.size());

        aliasList = participantAliasRepository.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 120, "Hump", true);
        Assert.assertNotNull(aliasList);
        Assert.assertEquals(3, aliasList.size());
    }
}