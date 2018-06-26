package com.inttra.mercury.users.service;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.AccuityConfig;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AccuityValidationServiceTest {

    private static AuthServiceConfig applicationConfiguration;
    private static AccuityValidationService accuityValidationService;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getAccuityConfig()).thenReturn(AccuityConfig.builder().accuityURL("https://uat.compliance-link.com/ComplianceLinkWS/services/FilterService").accuityClientId("ba724a8c-f5f3-44e8-a8b9-d22099cd4e8a").build());

        accuityValidationService = new AccuityValidationService(applicationConfiguration);
    }

    @Test
    public void checkFAC() {
        Assert.assertEquals(false, accuityValidationService.checkFAC("Osama", "Bin", "Laden", 100100));
        Assert.assertEquals(false, accuityValidationService.checkFAC("Fidel", "Marvin", "Castro", 100101));
    }
}