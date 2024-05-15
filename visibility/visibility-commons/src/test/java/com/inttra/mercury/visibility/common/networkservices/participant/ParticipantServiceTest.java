package com.inttra.mercury.visibility.common.networkservices.participant;

import com.inttra.mercury.visibility.common.networkservices.exception.NetworkServicesException;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ParticipantServiceTest {
    private NetworkParticipant inttra = NetworkParticipant.builder()
            .inttraCompanyId("1000")
            .id(1)
            .name("INTTRA")
            .build();
    @Mocked
    private ParticipantAliasService participantAliasService;

    @Mocked
    private NetworkParticipantService networkParticipantService;

    private ParticipantService participantService;

    @Before
    public void setup() {
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1000");
            result = Optional.of(inttra);
        }};
        participantService = new ParticipantService(participantAliasService, networkParticipantService);
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingInttra() {
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1000");
            result = Optional.empty();
        }};
        ParticipantService participantService = new ParticipantService(participantAliasService, networkParticipantService);

    }

    @Test
    public void resolveAliasByInttraCompanyId() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId = "800231";
        NetworkParticipant company = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId)
                .id(Integer.parseInt(inttraCompanyId))
                .build();
        Alias companyAlias = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company.getInttraCompanyId()))
                .refId(company.getId())
                .active(true)
                .build();

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId);
            result = Optional.of(ownerCompany);
            participantAliasService.getByAliasName(alias, ownerCompany.getId());
            result = List.of(companyAlias);
            networkParticipantService.getById(company.getId());
            result = Optional.of(company);
        }};
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertEquals(company, result.orElse(null));

    }

    @Test
    public void resolveAliasByInttraCompanyIdNonFound() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId);
            result = Optional.of(ownerCompany);
            participantAliasService.getByAliasName(alias, ownerCompany.getId());
            result = Collections.emptyList();
        }};
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertTrue(result.isEmpty());

    }

    @Test
    public void inactiveResolveAliasByInttraCompanyId() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId = "800231";
        NetworkParticipant company = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId)
                .id(Integer.parseInt(inttraCompanyId))
                .build();
        Alias companyAlias = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company.getInttraCompanyId()))
                .refId(company.getId())
                .active(false)
                .build();

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId);
            result = Optional.of(ownerCompany);
            participantAliasService.getByAliasName(alias, ownerCompany.getId());
            result = List.of(companyAlias);
        }};
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertNull(result.orElse(null));

    }

    @Test
    public void resolveMultipleAliasByInttraCompanyIdPrimeSetDefaultNotSet() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId1 = "800231";
        NetworkParticipant company1 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId1)
                .id(Integer.parseInt(inttraCompanyId1))
                .build();
        Alias companyAlias1 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company1.getInttraCompanyId()))
                .refId(company1.getId())
                .active(true)
                .build();

        String inttraCompanyId2 = "800233";
        NetworkParticipant company2 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId2)
                .id(Integer.parseInt(inttraCompanyId2))
                .build();
        Alias companyAlias2 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company2.getInttraCompanyId()))
                .refId(company2.getId())
                .active(true)
                .prime(true)
                .build();

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId);
            result = Optional.of(ownerCompany);
            participantAliasService.getByAliasName(alias, ownerCompany.getId());
            result = List.of(companyAlias2, companyAlias1);
            networkParticipantService.getById(company2.getId());
            result = Optional.of(company2);
        }};
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertEquals(company2, result.orElse(null));

    }

    @Test
    public void resolveMultipleAliasByInttraCompanyIdPrimeNotSetDefaultSet() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId1 = "800231";
        NetworkParticipant company1 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId1)
                .id(Integer.parseInt(inttraCompanyId1))
                .build();
        Alias companyAlias1 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company1.getInttraCompanyId()))
                .refId(company1.getId())
                .active(true)
                .build();

        String inttraCompanyId2 = "800233";
        NetworkParticipant company2 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId2)
                .id(Integer.parseInt(inttraCompanyId2))
                .build();
        Alias companyAlias2 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company2.getInttraCompanyId()))
                .refId(company2.getId())
                .active(true)
                .prime(false)
                .defaultCompany(true)
                .build();

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId);
            result = Optional.of(ownerCompany);
            participantAliasService.getByAliasName(alias, ownerCompany.getId());
            result = List.of(companyAlias1, companyAlias2);
            networkParticipantService.getById(company2.getId());
            result = Optional.of(company2);
        }};
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertEquals(company2, result.orElse(null));

    }

    @Test
    public void resolveMultipleAliasByInttraCompanyIdPrimeSetDefaultSet() {
        String ownerInttraCompanyId = "802441";
        NetworkParticipant ownerCompany = NetworkParticipant.builder()
                .inttraCompanyId(ownerInttraCompanyId)
                .id(Integer.parseInt(ownerInttraCompanyId))
                .build();

        String alias = "ALIAS";
        String inttraCompanyId1 = "800231";
        NetworkParticipant company1 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId1)
                .id(Integer.parseInt(inttraCompanyId1))
                .build();
        Alias companyAlias1 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company1.getInttraCompanyId()))
                .refId(company1.getId())
                .active(true)
                .prime(true)
                .defaultCompany(true)
                .build();

        String inttraCompanyId2 = "800233";
        NetworkParticipant company2 = NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId2)
                .id(Integer.parseInt(inttraCompanyId2))
                .build();
        Alias companyAlias2 = Alias.builder()
                .alias(alias)
                .id(101)
                .refInttraCompanyId(Integer.parseInt(company2.getInttraCompanyId()))
                .refId(company2.getId())
                .active(true)
                .prime(true)
                .defaultCompany(true)
                .build();

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId);
            result = Optional.of(ownerCompany);
            participantAliasService.getByAliasName(alias, ownerCompany.getId());
            result = List.of(companyAlias1, companyAlias2);
            networkParticipantService.getById(company1.getId());
            result = Optional.of(company1);
        }};
        Optional<NetworkParticipant> result = participantService.resolveAliasByInttraCompanyId(ownerInttraCompanyId, alias);
        assertEquals(company1, result.orElse(null));

    }

    @Test
    public void stringValueForInttraCompanyId() {
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId("A");
        assertTrue(result.isEmpty());
    }

    @Test
    public void invalidIntegerValueForInttraCompanyId() {
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId("8383838383838383");
        assertTrue(result.isEmpty());
    }

    @Test(expected = NetworkServicesException.class)
    public void thrwosNetworkServicesException() {
        String companyId = "808080";
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(companyId);
            result = new NetworkServicesException("mocked error");
        }};
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId(companyId);
    }

    @Test(expected = ProcessingException.class)
    public void thrwosProcessingException() {
        String companyId = "808080";
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(companyId);
            result = new ProcessingException("mocked error");
        }};
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId(companyId);
    }

    @Test
    public void throwsWebApplicationException(@Capturing Logger logger) {
        String companyId = "808080";
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(companyId);
            result = new WebApplicationException("mocked error");
        }};
        Optional<NetworkParticipant> result = participantService.getByInttraCompanyId(companyId);
        assertTrue(result.isEmpty());
    }
}
