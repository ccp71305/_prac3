package com.inttra.mercury.providers.ebl.wavebl.registration.client;

import com.amazonaws.util.Base64;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.TrustedIssuerDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.LegalEntityFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.OrganizationFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.UserFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.client.JerseyClientBuilder;
import org.junit.Assert;

import javax.ws.rs.client.Client;
import java.security.interfaces.RSAPrivateKey;
import java.util.Optional;

@Slf4j
public class WaveBLClientTest {

    //@Test
    public void registerConsignee() throws Exception {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("https://inttra-sandbox.stage.wavebl.com/register/registerOrganizationByJWT");
        RSA rsa = new RSA();
        RSAPrivateKey privateKey = rsa.getPrivateKey();
        serviceDefinition.setClientSecret(new String(Base64.encode(privateKey.getEncoded())));
        Client jerseyClient = JerseyClientBuilder.newBuilder().build();
        WaveBlClient waveBlClient = new WaveBlClient(jerseyClient, serviceDefinition);

        WaveBLRegistrationFormRequestDto waveBlRegistrationFormRequestDto = new WaveBLRegistrationFormRequestDto();
        waveBlRegistrationFormRequestDto.setThirdPartyId("802443");
        waveBlRegistrationFormRequestDto.setThirdParty("INTTRA");
        waveBlRegistrationFormRequestDto.setRequestToken("123");
        waveBlRegistrationFormRequestDto.setCampaign("Generic Wave Form");

        OrganizationFormAdto organizationFormAdto = new OrganizationFormAdto();
        organizationFormAdto.setMainIndustry("exporter");
        organizationFormAdto.setName("TESTqaCONSIGNEE EDIF");
        organizationFormAdto.setCountry("US");
        waveBlRegistrationFormRequestDto.setOrganization(organizationFormAdto);

        LegalEntityFormAdto legalEntityFormAdto = new LegalEntityFormAdto();
        legalEntityFormAdto.setName("TESTqaCONSIGNEE EDIF");
        legalEntityFormAdto.setEmail("xin.wang@e2open.com");
        legalEntityFormAdto.setAddressLine1("Upperpond Road");
        legalEntityFormAdto.setAddressLine2("Test Line 2");
        legalEntityFormAdto.setCity("Parsippany");
        legalEntityFormAdto.setRegion("New Jersey");
        legalEntityFormAdto.setCountry("US");
        legalEntityFormAdto.setZipCode("07054");
        legalEntityFormAdto.setPhone("22222222222");
        waveBlRegistrationFormRequestDto.setLegalEntity(legalEntityFormAdto);

        UserFormAdto userFormAdto = new UserFormAdto();
        userFormAdto.setFirstName("Vinita");
        userFormAdto.setLastName("Shrivastava");
        userFormAdto.setEmail("xin.wang@e2open.com");
        userFormAdto.setPhone("22222222222");
        waveBlRegistrationFormRequestDto.setUser(userFormAdto);

        TrustedIssuerDto trustedIssuerDto = new TrustedIssuerDto();
        trustedIssuerDto.setTrustedIssuer("MSCU");
        waveBlRegistrationFormRequestDto.setTrustedIssuers(new TrustedIssuerDto[]{trustedIssuerDto});

        String invitationCode = "wave25854";
        Optional<WaveBLResponse> response = waveBlClient.registerWaveBlBusinessUnit(waveBlRegistrationFormRequestDto, invitationCode);
        Assert.assertEquals(response.get().getErrorMessage(), "The third party id is already registered on Wave BL");
        Assert.assertEquals(response.get().getErrorCode(), 10);
        log.info("response {}", response);
    }

    //@Test
    public void registerShipper1() throws Exception {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("https://inttra-sandbox.stage.wavebl.com/register/registerOrganizationByJWT");
        RSA rsa = new RSA();
        RSAPrivateKey privateKey = rsa.getPrivateKey();
        serviceDefinition.setClientSecret(new String(Base64.encode(privateKey.getEncoded())));
        Client jerseyClient = JerseyClientBuilder.newBuilder().build();
        WaveBlClient waveBlClient = new WaveBlClient(jerseyClient, serviceDefinition);

        WaveBLRegistrationFormRequestDto waveBlRegistrationFormRequestDto = new WaveBLRegistrationFormRequestDto();
        waveBlRegistrationFormRequestDto.setThirdPartyId("802441");
        waveBlRegistrationFormRequestDto.setThirdParty("INTTRA");
        waveBlRegistrationFormRequestDto.setRequestToken("123");
        waveBlRegistrationFormRequestDto.setCampaign("Generic Wave Form");

        OrganizationFormAdto organizationFormAdto = new OrganizationFormAdto();
        organizationFormAdto.setMainIndustry("exporter");
        organizationFormAdto.setName("TESTqaSHIPPER EDIF");
        organizationFormAdto.setCountry("US");
        waveBlRegistrationFormRequestDto.setOrganization(organizationFormAdto);

        LegalEntityFormAdto legalEntityFormAdto = new LegalEntityFormAdto();
        legalEntityFormAdto.setName("TESTqaSHIPPER EDIF");
        legalEntityFormAdto.setEmail("Inttra-qatest1@e2open.com");
        legalEntityFormAdto.setAddressLine1("1 Upper Pond Rd");
        legalEntityFormAdto.setAddressLine2("Morris Corporate Center II Building New");
        legalEntityFormAdto.setCity("Parsippany");
        legalEntityFormAdto.setRegion("New Jersey");
        legalEntityFormAdto.setCountry("US");
        legalEntityFormAdto.setZipCode("2556");
        legalEntityFormAdto.setPhone("22222222222");
        waveBlRegistrationFormRequestDto.setLegalEntity(legalEntityFormAdto);

        UserFormAdto userFormAdto = new UserFormAdto();
        userFormAdto.setFirstName("Testqa");
        userFormAdto.setLastName("Shipper");
        userFormAdto.setEmail("Inttra-qatest1@e2open.com");
        userFormAdto.setPhone("22222222222");
        waveBlRegistrationFormRequestDto.setUser(userFormAdto);

        TrustedIssuerDto trustedIssuerDto = new TrustedIssuerDto();
        trustedIssuerDto.setTrustedIssuer("MSCU");
        waveBlRegistrationFormRequestDto.setTrustedIssuers(new TrustedIssuerDto[]{trustedIssuerDto});

        String invitationCode = "wave25858";
        Optional<WaveBLResponse> response = waveBlClient.registerWaveBlBusinessUnit(waveBlRegistrationFormRequestDto, invitationCode);
        log.info("response {}", response);
    }

    //@Test
    public void registerShipper2() throws Exception {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("https://inttra-sandbox.stage.wavebl.com/register/registerOrganizationByJWT");
        RSA rsa = new RSA();
        RSAPrivateKey privateKey = rsa.getPrivateKey();
        serviceDefinition.setClientSecret(new String(Base64.encode(privateKey.getEncoded())));

        Client jerseyClient = JerseyClientBuilder.newBuilder().build();
        WaveBlClient waveBlClient = new WaveBlClient(jerseyClient, serviceDefinition);

        WaveBLRegistrationFormRequestDto waveBlRegistrationFormRequestDto = new WaveBLRegistrationFormRequestDto();
        waveBlRegistrationFormRequestDto.setThirdPartyId("1002660");
        waveBlRegistrationFormRequestDto.setThirdParty("INTTRA");
        waveBlRegistrationFormRequestDto.setRequestToken("123");
        waveBlRegistrationFormRequestDto.setCampaign("Generic Wave Form");

        OrganizationFormAdto organizationFormAdto = new OrganizationFormAdto();
        organizationFormAdto.setMainIndustry("exporter");
        organizationFormAdto.setName("AutoCustomer1");
        organizationFormAdto.setCountry("US");
        waveBlRegistrationFormRequestDto.setOrganization(organizationFormAdto);

        LegalEntityFormAdto legalEntityFormAdto = new LegalEntityFormAdto();
        legalEntityFormAdto.setName("AutoCustomer1");
        legalEntityFormAdto.setEmail("Inttra-qatest2@e2open.com");
        legalEntityFormAdto.setAddressLine1("9190002 Eastern Pkwy");
        legalEntityFormAdto.setAddressLine2("");
        legalEntityFormAdto.setCity("BROOKLYN");
        legalEntityFormAdto.setRegion("New York");
        legalEntityFormAdto.setCountry("US");
        legalEntityFormAdto.setZipCode("11213");
        legalEntityFormAdto.setPhone("22222222222");
        waveBlRegistrationFormRequestDto.setLegalEntity(legalEntityFormAdto);

        UserFormAdto userFormAdto = new UserFormAdto();
        userFormAdto.setFirstName("Auto");
        userFormAdto.setLastName("customer1");
        userFormAdto.setEmail("Inttra-qatest2@e2open.com");
        userFormAdto.setPhone("22222222222");
        waveBlRegistrationFormRequestDto.setUser(userFormAdto);

        TrustedIssuerDto trustedIssuerDto = new TrustedIssuerDto();
        trustedIssuerDto.setTrustedIssuer("MSCU");
        waveBlRegistrationFormRequestDto.setTrustedIssuers(new TrustedIssuerDto[]{trustedIssuerDto});

        String invitationCode = "wave25859";
        Optional<WaveBLResponse> response = waveBlClient.registerWaveBlBusinessUnit(waveBlRegistrationFormRequestDto, invitationCode);
        log.info("response {}", response);
    }

}
