package com.inttra.mercury.rps.service;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.Contact;
import com.inttra.mercury.rps.model.ContactType;
import com.inttra.mercury.rps.model.EndUserDesignationType;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.Partner;
import com.inttra.mercury.rps.model.PartnerInbound;
import com.inttra.mercury.rps.model.PartnerType;
import com.inttra.mercury.rps.model.PartnerTypeType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class RestrictedPartyScreeningServiceTest {

  private RestrictedPartyScreeningService restrictedPartyScreeningService;
  private ServiceDefinition rpsSeriviceDefinition;
  @Before
  public void setUp() throws Exception {

      rpsSeriviceDefinition = mock(ServiceDefinition.class);
      restrictedPartyScreeningService = new RestrictedPartyScreeningService(rpsSeriviceDefinition);
  }

  @Test
  public void buildInboundXml() throws IOException {
    IntegrationMessageControl integrationMessageControl = IntegrationMessageControl.builder()
            .action(Action.FULL_UPDATE)
            .businessKey(BusinessKey.builder().partnerId("12345").build())
            .build();
    Partner partner = Partner.builder()
            .addressLine1("12A")
            .addressLine2("Victory Ave")
            .city("Parsippany")
            .countryCode("US")
            .active("Y")
            .name("ABC International")
            .postalCode("07054")
            .partnerId("12345")
            .endUserDesignation(EndUserDesignationType.CIVIL)
            .contacts(Collections.singletonList(Contact.builder().contactName("test").contactType(ContactType.IC).email("sandeep.gonthkar@inttra.com").build()))
            .partnerTypes(Collections.singletonList(PartnerType.builder().partnerType(PartnerTypeType.SHIP_TO).build()))
            .build();

    PartnerInbound inbound = PartnerInbound.builder()
            .integrationMessageControl(integrationMessageControl)
            .partner(partner)
            .build();

    String xmlValue = restrictedPartyScreeningService.buildInboundXml(inbound);
    Assert.assertNotNull(xmlValue);

    String expectedXmlValue = ResourceHelper.getResourceAsString("testfiles/inbound.xml");
    Assert.assertNotNull(expectedXmlValue);
    Assert.assertEquals(expectedXmlValue, xmlValue);

  }
}
