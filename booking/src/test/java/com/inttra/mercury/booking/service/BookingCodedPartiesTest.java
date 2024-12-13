package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class BookingCodedPartiesTest {
    
    @Test
    public void calcAllHeaderParties_fromEnrichedAttributes_request(){
        List<TransactionParty> parties = buildTransactionParties(PartyRole.Booker, PartyRole.Carrier, PartyRole.Forwarder,PartyRole.CustomsBroker);
        Map<String, List<TransactionParty>> partyMap = getPartyMapFromPartyList(parties);
            
        BookingDetail detail = new BookingDetail();
        detail.setState(BookingState.REQUEST);
        detail.setEnrichedAttributes(EnrichedAttributes.builder().transactionPartyList(parties).build());
        detail.setEnrichedAttributes(EnrichedAttributes.builder().multiVersionAttributes(MultiVersionAttributes.builder().partyMap(partyMap).build()).build());
        
        Booking booking = new Booking(detail);
        
        List<TransactionParty> headerParties = booking.calcAllHeaderPartiesFromEnrichedAttributes();
        assertThat(headerParties).isNotNull().isNotEmpty();
        assertThat(headerParties.size()).isSameAs(parties.size());
        assertThat(headerParties).containsExactlyInAnyOrderElementsOf(parties);
    }
    
    @Test
    public void calcAllHeaderParties_fromEnrichedAttributes_request_confirm() {
        // booking REQUEST        
        TransactionParty booker = buildSingleParty(PartyRole.Booker);
        TransactionParty carrier = buildSingleParty(PartyRole.Carrier);
        TransactionParty forwarder = buildSingleParty(PartyRole.Forwarder);
        List<TransactionParty> requestHeaderParties = Arrays.asList(booker, carrier, forwarder);
        BookingDetail requestDetails = getBookingDetail(BookingState.REQUEST, requestHeaderParties);
    
        // booking CONFIRM with same carrier party and a new party of role = shipper
        TransactionParty shipper = buildSingleParty(PartyRole.Shipper); // NEW coded party in confirm 
        List<TransactionParty> confirmHeaderParties = Arrays.asList(carrier, shipper);
        
        // MultiVersionAttribute in request version had 3 coded parties - Booker, Carrier and Forwarder
        MultiVersionAttributes multiVersionAttributesRequestVersion = requestDetails.getEnrichedAttributes().getMultiVersionAttributes();
        assertMultiVersionAttributes(multiVersionAttributesRequestVersion, requestHeaderParties);
    
        // create a new version of MultiVersionAttribute for confirm and copy all coded parties from the request version 
        MultiVersionAttributes multiVersionAttributesConfirmVersion = new MultiVersionAttributes();
        updateMultiVersionAttributes(
            requestHeaderParties, multiVersionAttributesConfirmVersion,
            (parties, attribs) -> 
            parties.forEach(party-> attribs.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party)));
        
        // add the coded parties in confirm to the MultiVersionAttributes
        updateMultiVersionAttributes(
            confirmHeaderParties, multiVersionAttributesConfirmVersion,
            (parties, attribs) ->
                parties.forEach(party-> attribs.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party)));
        
        // request version had 3 coded parties
        assertThat(multiVersionAttributesRequestVersion.getAllParties()).hasSize(3);
        // confirm version should have 4 coded parties (new one is the Shipper) 
        assertThat(multiVersionAttributesConfirmVersion.getAllParties()).hasSize(4);
        assertMultiVersionAttributes(multiVersionAttributesConfirmVersion, CollectionSupport.set(booker,carrier,forwarder,shipper));
    
        BookingDetail confirmDetails = getBookingDetail(BookingState.CONFIRM, confirmHeaderParties);
    
        // set this version of MultiVersionAttribute to the EnrichedAttributes of the confirm BookingDetail
        confirmDetails.setEnrichedAttributes(EnrichedAttributes.builder().
            multiVersionAttributes(MultiVersionAttributes.builder()
                .partyMap(getPartyMapFromPartyList(multiVersionAttributesConfirmVersion.getAllParties().collect(Collectors.toList()))).build())
            .build());
    
        // Create a booking details list with these 2 versions and a booking with this booking detail list 
        List<BookingDetail> bookingDetails = Arrays.asList(requestDetails, confirmDetails);
        Booking booking = new Booking(bookingDetails);
    
    
        List<TransactionParty> expectedHeaderParties = new ArrayList<>();
        expectedHeaderParties.addAll(requestHeaderParties); // all the coded parties in request 
        expectedHeaderParties.add(shipper); // the new party in the confirm
    
        List<String> expectedHeaderPartyCompanyIds = multiVersionAttributesConfirmVersion.getAllPartyCompanyIds().collect(Collectors.toList());
    
        // assert actual vs expected header parties 
        List<TransactionParty> allHeaderParties = booking.calcAllHeaderPartiesFromEnrichedAttributes();
        assertThat(allHeaderParties).isNotNull().isNotEmpty();
        assertThat(allHeaderParties.size()).isSameAs(expectedHeaderParties.size());
        assertThat(allHeaderParties).containsExactlyInAnyOrderElementsOf(expectedHeaderParties);
        assertThat(allHeaderParties.stream().map(party -> party.getPartyINTTRACompanyId()).collect(Collectors.toList()))
            .containsExactlyInAnyOrderElementsOf(expectedHeaderPartyCompanyIds);
    }
    
    @Test
    public void testRequestWithContacts() {
        // booking REQUEST        
        List<TransactionParty> allHeaderPartiesWithContacts = buildAndGetWithAllHeaderPartiesAndContact();
        BookingDetail requestDetails = getBookingDetail(BookingState.REQUEST, allHeaderPartiesWithContacts);
        
        MultiVersionAttributes requestMVA = requestDetails.getEnrichedAttributes().getMultiVersionAttributes();
        assertMultiVersionAttributes(requestMVA, allHeaderPartiesWithContacts);        
    }
    
    @Test
    public void testRequest_Confirm_With_IC_Contacts() {
        // booking REQUEST        
        List<TransactionParty> allHeaderPartiesWithContacts = buildAndGetWithAllHeaderPartiesAndContact();
        BookingDetail requestDetails = getBookingDetail(BookingState.REQUEST, allHeaderPartiesWithContacts);
    
        MultiVersionAttributes requestMVA = requestDetails.getEnrichedAttributes().getMultiVersionAttributes();
        assertMultiVersionAttributes(requestMVA, allHeaderPartiesWithContacts);
        
        // as per ION-363, carrier confirm updates IC email 
        
        TransactionParty carrierParty = allHeaderPartiesWithContacts.stream()
            .filter(p-> p.getPartyRole().equalsIgnoreCase(PartyRole.Carrier.name()))
            .collect(Collectors.toList()).get(0);
        
        Contact carrierContact = buildContact(carrierParty.getPartyRole()+"_Confirm1", ContactType.InformationContact); // will update IC email        
        carrierParty.setContacts(Arrays.asList(carrierContact));
                
        // create a new version of MultiVersionAttribute for confirm and copy all coded parties from the request version 
        MultiVersionAttributes multiVersionAttributesConfirmVersion = new MultiVersionAttributes();
        updateMultiVersionAttributes(
            allHeaderPartiesWithContacts, multiVersionAttributesConfirmVersion,
            (parties, attribs) ->
                parties.forEach(party-> attribs.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party)));
    
        // add the coded party in confirm to the MultiVersionAttributes
        updateMultiVersionAttributes(
            Arrays.asList(carrierParty), multiVersionAttributesConfirmVersion,
            (parties, attribs) ->
                parties.forEach(party-> attribs.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party)));
    
        BookingDetail confirmDetails = getBookingDetail(BookingState.CONFIRM, Arrays.asList(carrierParty));
    
        // set this version of MultiVersionAttribute to the EnrichedAttributes of the confirm BookingDetail
        confirmDetails.setEnrichedAttributes(EnrichedAttributes.builder().
            multiVersionAttributes(MultiVersionAttributes.builder()
                .partyMap(getPartyMapFromPartyList(multiVersionAttributesConfirmVersion.getAllParties().collect(Collectors.toList()))).build())
            .build());
    
        // Create a booking details list with these 2 versions and a booking with this booking detail list 
        List<BookingDetail> bookingDetails = Arrays.asList(requestDetails, confirmDetails);
        Booking booking = new Booking(bookingDetails);
    
        List<TransactionParty> expectedHeaderParties = new ArrayList<>();
        expectedHeaderParties.addAll(allHeaderPartiesWithContacts); // all the coded parties in request        
    
        List<String> expectedHeaderPartyCompanyIds = multiVersionAttributesConfirmVersion.getAllPartyCompanyIds().collect(Collectors.toList());
    
        // assert actual vs expected header parties 
        List<TransactionParty> allHeaderParties = booking.calcAllHeaderPartiesFromEnrichedAttributes();
        assertThat(allHeaderParties).isNotNull().isNotEmpty();
        assertThat(allHeaderParties.size()).isSameAs(expectedHeaderParties.size());
        assertThat(allHeaderParties).containsExactlyInAnyOrderElementsOf(expectedHeaderParties);
        assertThat(allHeaderParties.stream().map(party -> party.getPartyINTTRACompanyId()).collect(Collectors.toList()))
            .containsExactlyInAnyOrderElementsOf(expectedHeaderPartyCompanyIds);
    
        MultiVersionAttributes confirmMVA = confirmDetails.getEnrichedAttributes().getMultiVersionAttributes();
        assertMultiVersionAttributes(confirmMVA, allHeaderPartiesWithContacts);
    }
    
    @Test
    public void testRequest_Confirm_With_NT_Contacts() {
        // booking REQUEST        
        List<TransactionParty> allHeaderPartiesWithContacts = buildAndGetWithAllHeaderPartiesAndContact();
        BookingDetail requestDetails = getBookingDetail(BookingState.REQUEST, allHeaderPartiesWithContacts);
        
        MultiVersionAttributes requestMVA = requestDetails.getEnrichedAttributes().getMultiVersionAttributes();
        assertMultiVersionAttributes(requestMVA, allHeaderPartiesWithContacts);
        
        // carrier confirm updates NT email
        
        TransactionParty carrierParty = allHeaderPartiesWithContacts.stream()
            .filter(p-> p.getPartyRole().equalsIgnoreCase(PartyRole.Carrier.name()))
            .collect(Collectors.toList()).get(0);
        
        Contact carrierNTContact = buildContact(carrierParty.getPartyRole()+"_Confirm1", ContactType.NotificationContact); // will update NT email        
        carrierParty.setContacts(Arrays.asList(carrierNTContact));
        
        // create a new version of MultiVersionAttribute for confirm and copy all coded parties from the request version 
        MultiVersionAttributes multiVersionAttributesConfirmVersion = new MultiVersionAttributes();
        updateMultiVersionAttributes(
            allHeaderPartiesWithContacts, multiVersionAttributesConfirmVersion,
            (parties, attribs) ->
                parties.forEach(party-> attribs.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party)));
        
        // add the coded party in confirm to the MultiVersionAttributes
        updateMultiVersionAttributes(
            Arrays.asList(carrierParty), multiVersionAttributesConfirmVersion,
            (parties, attribs) ->
                parties.forEach(party-> attribs.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party)));
        
        BookingDetail confirmDetails = getBookingDetail(BookingState.CONFIRM, Arrays.asList(carrierParty));
        
        // set this version of MultiVersionAttribute to the EnrichedAttributes of the confirm BookingDetail
        confirmDetails.setEnrichedAttributes(EnrichedAttributes.builder().
            multiVersionAttributes(MultiVersionAttributes.builder()
                .partyMap(getPartyMapFromPartyList(multiVersionAttributesConfirmVersion.getAllParties().collect(Collectors.toList()))).build())
            .build());
        
        // Create a booking details list with these 2 versions and a booking with this booking detail list 
        List<BookingDetail> bookingDetails = Arrays.asList(requestDetails, confirmDetails);
        Booking booking = new Booking(bookingDetails);
        
        List<TransactionParty> expectedHeaderParties = new ArrayList<>();
        expectedHeaderParties.addAll(allHeaderPartiesWithContacts); // all the coded parties in request        
        
        List<String> expectedHeaderPartyCompanyIds = multiVersionAttributesConfirmVersion.getAllPartyCompanyIds().collect(Collectors.toList());
        
        // assert actual vs expected header parties 
        List<TransactionParty> allHeaderParties = booking.calcAllHeaderPartiesFromEnrichedAttributes();
        assertThat(allHeaderParties).isNotNull().isNotEmpty();
        assertThat(allHeaderParties.size()).isSameAs(expectedHeaderParties.size());
        assertThat(allHeaderParties).containsExactlyInAnyOrderElementsOf(expectedHeaderParties);
        assertThat(allHeaderParties.stream().map(party -> party.getPartyINTTRACompanyId()).collect(Collectors.toList()))
            .containsExactlyInAnyOrderElementsOf(expectedHeaderPartyCompanyIds);
        
        MultiVersionAttributes confirmMVA = confirmDetails.getEnrichedAttributes().getMultiVersionAttributes();
        assertMultiVersionAttributes(confirmMVA, allHeaderPartiesWithContacts);
    }
    
    private List<TransactionParty> buildTransactionParties(PartyRole... roles){
        List<TransactionParty> parties = new ArrayList<>();
        for(PartyRole role : roles) {
            TransactionParty party = TestSupport.getTransactionParty(role);
            parties.add(party);
        }
        return parties;
    }
    
    private Map<String, List<TransactionParty>> getPartyMapFromPartyList(List<TransactionParty> parties){
        return parties.stream()
            .collect(Collectors.groupingBy(TransactionParty::getPartyRole));        
    }
    
    private TransactionParty buildSingleParty(PartyRole role){
        return TestSupport.getTransactionParty(role);
    }
    
    private TransactionParty buildSinglePartywithContact(PartyRole role, ContactType... contactTypes) {
        TransactionParty party = TestSupport.getTransactionParty(role);
        for (ContactType type : contactTypes) {
            party.addContact(buildContact(String.join("_", role.name(), type.name()), type));            
        }
        return party;
    }
    
    private Contact buildContact(String name, ContactType type) {
        return Contact.builder()
            .name(name)
            .contactType(type)
            .emails(Arrays.asList(name+"@e2open.com"))
            .build();
    }
    
    private MultiVersionAttributes updateMultiVersionAttributes(List<TransactionParty> parties, MultiVersionAttributes multiVersionAttributes,
                                                                BiConsumer<List<TransactionParty>, MultiVersionAttributes> biConsumer){
        biConsumer.accept(parties, multiVersionAttributes);
        return multiVersionAttributes;
    }
    
    private BookingDetail getBookingDetail(BookingState state, List<TransactionParty> parties){
        BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setState(state);
        bookingDetail.setEnrichedAttributes(EnrichedAttributes.builder()
            .multiVersionAttributes(MultiVersionAttributes.builder()
                .partyMap(getPartyMapFromPartyList(parties))
                .build())
            .build());
        return bookingDetail;
    }
    
    private List<TransactionParty> buildAndGetWithAllHeaderPartiesAndContact() {
        TransactionParty booker = buildSinglePartywithContact(PartyRole.Booker, ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty carrier = buildSinglePartywithContact(PartyRole.Carrier, ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty forwarder = buildSinglePartywithContact(PartyRole.Forwarder, ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty shipper = buildSinglePartywithContact(PartyRole.Shipper, ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty fanf = buildSinglePartywithContact(PartyRole.FirstAdditionalNotifyParty, ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty mnf = buildSinglePartywithContact(PartyRole.MainNotifyParty, ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty sanf = buildSinglePartywithContact(PartyRole.SecondAdditionalNotifyParty, ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty freightPayer = buildSinglePartywithContact(PartyRole.FreightPayer, ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty contractParty = buildSinglePartywithContact(PartyRole.ContractParty, ContactType.InformationContact, ContactType.NotificationContact);
    
        List<TransactionParty> requestHeaderParties = Arrays.asList(booker, carrier, forwarder, shipper, fanf, mnf, sanf, freightPayer, contractParty);
        return requestHeaderParties;        
    }
    
    private void assertMultiVersionAttributes(MultiVersionAttributes multiVersionAttributes, Collection<TransactionParty> expected){
        assertThat(multiVersionAttributes).isNotNull();
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertThat(multiVersionAttributes.getAllParties().collect(Collectors.toList()).size()).isSameAs(expected.size());
        assertThat(multiVersionAttributes.getAllParties()).containsExactlyInAnyOrderElementsOf(expected);
        // assert Contacts 
        expected.stream()
            .forEach(party -> {
                TransactionParty actualParty = multiVersionAttributes.getParty(party.calcPartyRole()).findAny().orElse(null);
                assertThat(actualParty).isNotNull();
                List<Contact> actualInfoContact = actualParty.getInformationContacts();
                List<Contact> actualNotifyContact = actualParty.getNotificationContacts();
    
                List<Contact> expectedInfoContact = party.getInformationContacts();
                List<Contact> expectedNotifyContact = party.getNotificationContacts();
                assertContact(actualInfoContact, expectedInfoContact);
                assertContact(actualNotifyContact, expectedNotifyContact);
                List<String> actualPushNotifyEmails = actualParty.getPushNotificationEmailAddresses();
                List<String> expectedPushNotifyEmails = party.getPushNotificationEmailAddresses();
                assertPushNotificationEmails(actualPushNotifyEmails, expectedPushNotifyEmails);                
            });
        
    }
    
    private void assertContact(List<Contact> actual, List<Contact> expected) {
        assertThat(actual.size()).isSameAs(expected.size());
        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);         
    }
    
    private void assertPushNotificationEmails(List<String> actualPushEmails, List<String> expectedPushEmails) {
        assertThat(actualPushEmails.size()).isSameAs(expectedPushEmails.size());
        assertThat(actualPushEmails).containsExactlyInAnyOrderElementsOf(expectedPushEmails);
    }

}
