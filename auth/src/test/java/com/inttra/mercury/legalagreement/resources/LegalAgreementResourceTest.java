package com.inttra.mercury.legalagreement.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class LegalAgreementResourceTest {

    private static LegalAgreementResource legalAgreementResource;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(LegalAgreementMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void before() {
        legalAgreementResource = databaseRule.getInstance(LegalAgreementResource.class);
    }

    @Test
    public void getLegalAgreement() {
        Assert.assertEquals("dummy", legalAgreementResource.getLegalAgreement(1).getVersion());
    }

    @Test
    public void getLatestLegalAgreement() {
        List<LegalAgreement> legalAgreements = legalAgreementResource.getAllLegalAgreements();
        LegalAgreement latestLegalAgreement = Collections.max(legalAgreements, Comparator.comparing(c -> c.getCreationDate()));
        Assert.assertEquals(latestLegalAgreement.getVersion(), legalAgreementResource.getLatestLegalAgreement().getVersion());
    }

    @Test
    public void getAllLegalAgreements() {
        Assert.assertTrue(legalAgreementResource.getAllLegalAgreements().size() >= 6);
    }

    @Test
    public void addLegalAgreement() {
        legalAgreementResource.addLegalAgreement(LegalAgreement.builder().id(8).version("8.0").creationDate(new Date()).build());
        Assert.assertEquals("8.0", legalAgreementResource.getLegalAgreement(8).getVersion());
    }

    @Test
    public void deleteLegalAgreement() {
        legalAgreementResource.addLegalAgreement(LegalAgreement.builder().id(9).version("9.0").creationDate(new Date()).build());
        legalAgreementResource.deleteLegalAgreement(9);
        Assert.assertEquals(null, legalAgreementResource.getLegalAgreement(9));
    }
}
