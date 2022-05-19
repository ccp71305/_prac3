package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.Test;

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
        List<TransactionParty> parties = buildTransactionParties(PartyRole.Booker, PartyRole.Carrier, PartyRole.Forwarder);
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
        addCodedParties(
            requestHeaderParties, multiVersionAttributesConfirmVersion,
            (parties, attribs) -> 
            parties.forEach(party-> attribs.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party)));
        
        // add the coded parties in confirm to the MultiVersionAttributes
        addCodedParties(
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
    
    private MultiVersionAttributes addCodedParties(List<TransactionParty> parties, MultiVersionAttributes multiVersionAttributes, 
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
    
    private void assertMultiVersionAttributes(MultiVersionAttributes multiVersionAttributes, Collection<TransactionParty> expected){
        assertThat(multiVersionAttributes).isNotNull();
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertThat(multiVersionAttributes.getAllParties().collect(Collectors.toList()).size()).isSameAs(expected.size());
        assertThat(multiVersionAttributes.getAllParties()).containsExactlyInAnyOrderElementsOf(expected);
    }
    
}
