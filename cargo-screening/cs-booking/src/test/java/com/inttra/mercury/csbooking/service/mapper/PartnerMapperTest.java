package com.inttra.mercury.csbooking.service.mapper;

import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;

import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class PartnerMapperTest {
    @Test
    public void shouldMatchBlankWhenNoValue() {
        PartnerMapper partnerMapper = new PartnerMapper();
        TransactionParty party = new TransactionParty();
        String str = partnerMapper.buildPartyFreeText(party);

        assertTrue("".equalsIgnoreCase(str));
    }

    @Test
    public void shouldMatchWithOnlyPartyName() {
        PartnerMapper partnerMapper = new PartnerMapper();
        TransactionParty party = new TransactionParty();
        party.setPartyName("Party Name 1");
        String str = partnerMapper.buildPartyFreeText(party);

        assertTrue("Party Name 1".equalsIgnoreCase(str));
    }

    @Test
    public void shouldMatchWithOnlyUnstructuredAddress01() {
        PartnerMapper partnerMapper = new PartnerMapper();
        TransactionParty party = new TransactionParty();
        Address address = new Address();
        address.setUnstructuredAddress01("UnstructuredAddress01");
        party.setAddress(address);
        String str = partnerMapper.buildPartyFreeText(party);

        assertTrue("UnstructuredAddress01".equalsIgnoreCase(str));
    }

    @Test
    public void shouldMatchWithUnstructuredAddress() {
        PartnerMapper partnerMapper = new PartnerMapper();
        TransactionParty party = new TransactionParty();
        Address address = new Address();
        address.setUnstructuredAddress01("UnstructuredAddress01");
        address.setUnstructuredAddress02("UnstructuredAddress02");
        address.setUnstructuredAddress03("UnstructuredAddress03");
        address.setUnstructuredAddress04("UnstructuredAddress04");
        party.setAddress(address);
        String str = partnerMapper.buildPartyFreeText(party);

        assertTrue("UnstructuredAddress01, UnstructuredAddress02, UnstructuredAddress03, UnstructuredAddress04".equalsIgnoreCase(str));
    }

    @Test
    public void shouldMatchWithFullAddress() {
        PartnerMapper partnerMapper = new PartnerMapper();
        TransactionParty party = new TransactionParty();
        Address address = new Address();
        address.setUnstructuredAddress01("UnstructuredAddress01");
        address.setUnstructuredAddress02("UnstructuredAddress02");
        address.setUnstructuredAddress03("UnstructuredAddress03");
        address.setUnstructuredAddress04("UnstructuredAddress04");
        address.setStreet01("Street01");
        address.setStreet02("Street02");
        address.setCity("City1");
        Country country = new Country();
        country.setCountryCodeType(CountryCodeType.ISO);
        country.setCountryCodeValue("US");
        country.setCountryName("United States");
        address.setCountry(country);
        address.setPostalCode("PostalCode");
        address.setState("State");
        party.setAddress(address);
        String str = partnerMapper.buildPartyFreeText(party);

        assertTrue("UnstructuredAddress01, UnstructuredAddress02, UnstructuredAddress03, UnstructuredAddress04, Street01, Street02, City1, State, PostalCode, United States, US".equalsIgnoreCase(str));
    }

    @Test
    public void shouldMatchWithOnlyContact() {
        PartnerMapper partnerMapper = new PartnerMapper();
        TransactionParty party = new TransactionParty();
        Contact contact = new Contact();
        contact.setName("Contact Name 1");
        party.setContacts(Arrays.asList(contact));
        String str = partnerMapper.buildPartyFreeText(party);

        assertTrue("Contact Name 1".equalsIgnoreCase(str));
    }

    @Test
    public void shouldMatchNameAddressContact() {
        PartnerMapper partnerMapper = new PartnerMapper();
        TransactionParty party = new TransactionParty();
        party.setPartyName("Party Name 1");
        Address address = new Address();
        address.setUnstructuredAddress01("Unstructured Address 01");
        party.setAddress(address);
        Contact contact = new Contact();
        contact.setName("Contact Name 1");
        party.setContacts(Arrays.asList(contact));
        String str = partnerMapper.buildPartyFreeText(party);

        assertTrue("Party Name 1; Unstructured Address 01; Contact Name 1".equalsIgnoreCase(str));
    }
}

