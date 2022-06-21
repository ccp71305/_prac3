package com.inttra.mercury.booking.outbound.model;


import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class MultiVersionAttributesTest {
    
    private static List<PartyRole> headerPartyRoles = new ArrayList<>(Arrays.asList(
            PartyRole.Booker,
            PartyRole.Shipper,
            PartyRole.Forwarder,
            PartyRole.Carrier,
            PartyRole.Consignee,
            PartyRole.ContractParty,
            PartyRole.FreightPayer,
            PartyRole.MessageRecipient,
            PartyRole.MainNotifyParty,
            PartyRole.FirstAdditionalNotifyParty,
            PartyRole.SecondAdditionalNotifyParty));
    
    @Test
    public void testHasCodedParties() {
        MultiVersionAttributes multiVersionAttributes = new MultiVersionAttributes();
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
        multiVersionAttributes = buildCodedParties(PartyRole.Booker);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
    }
    
    @Test
    public void testGetAllParties() {
        MultiVersionAttributes multiVersionAttributes = new MultiVersionAttributes();
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
        
        multiVersionAttributes = buildWithAllHeaderPartyRoles();
        
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertThat(multiVersionAttributes.getAllParties().count()).isEqualTo(headerPartyRoles.size());
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.Booker.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.Shipper.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.Forwarder.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.Carrier.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.Consignee.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.ContractParty.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.FreightPayer.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.MessageRecipient.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.MainNotifyParty.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.FirstAdditionalNotifyParty.toString())).isNotEmpty();
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.SecondAdditionalNotifyParty.toString())).isNotEmpty();
        
        // Below will assert false and empty since the requested party was not added and also is not a header party
        assertThat(multiVersionAttributes.getAllParties()).filteredOn(party-> party.getPartyRole().equals(PartyRole.EmptyPickUp.toString())).isEmpty();
    }
    
    @Test
    public void testGetBooker() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.Booker);        
        assertTransactionPartyFound(multiVersionAttributes::getBooker, PartyRole.Booker);
        
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();  
        
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getBooker);
    }
    
    @Test
    public void testGetShipper() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.Shipper);
        assertTransactionPartyFound(multiVersionAttributes::getShipper, PartyRole.Shipper);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getShipper);
    }
    
    @Test
    public void testGetForwarder() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.Forwarder);
        assertTransactionPartyFound(multiVersionAttributes::getForwarder, PartyRole.Forwarder);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getForwarder);
    }
    
    @Test
    public void testGetCarrier() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.Carrier);
        assertTransactionPartyFound(multiVersionAttributes::getCarrier, PartyRole.Carrier);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getCarrier);
    }
    
    @Test
    public void testGetConsignee() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.Consignee);
        assertTransactionPartyFound(multiVersionAttributes::getConsignee, PartyRole.Consignee);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getConsignee);
    }
    
    @Test
    public void testGetContractParty() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.ContractParty);
        assertTransactionPartyFound(multiVersionAttributes::getContractParty, PartyRole.ContractParty);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getContractParty);        
    }
    
    @Test
    public void testGetFreightPayer() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.FreightPayer);
        assertTransactionPartyFound(multiVersionAttributes::getFreightPayer, PartyRole.FreightPayer);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getFreightPayer);
    }
    
    @Test
    public void testGetMessageRecipient() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.MessageRecipient);
        assertTransactionPartyFound(multiVersionAttributes::getMessageRecipient, PartyRole.MessageRecipient);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getMessageRecipient);
    }
    
    @Test
    public void testGetMainNotifyParty() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.MainNotifyParty);
        assertTransactionPartyFound(multiVersionAttributes::getMainNotifyParty, PartyRole.MainNotifyParty);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getMainNotifyParty);
    }
    
    @Test
    public void testGetFirstAdditionalNotifyParty() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.FirstAdditionalNotifyParty);
        assertTransactionPartyFound(multiVersionAttributes::getFirstAdditionalNotifyParty, PartyRole.FirstAdditionalNotifyParty);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getFirstAdditionalNotifyParty);
    }
    
    @Test
    public void testGetSecondAdditionalNotifyParty() {
        MultiVersionAttributes multiVersionAttributes = buildCodedParties(PartyRole.SecondAdditionalNotifyParty);
        assertTransactionPartyFound(multiVersionAttributes::getSecondAdditionalNotifyParty, PartyRole.SecondAdditionalNotifyParty);
    
        multiVersionAttributes = new MultiVersionAttributes(); // reset 
        assertThat(multiVersionAttributes.hasCodedParties()).isFalse();
    
        // now add some other party role   
        multiVersionAttributes = buildCodedParties(PartyRole.EmptyPickUp);
        assertThat(multiVersionAttributes.hasCodedParties()).isTrue();
        assertTransactionPartyNotFound(multiVersionAttributes::getSecondAdditionalNotifyParty);
    }
    
    private void assertTransactionPartyFound(TransactionPartyFunction function, PartyRole expected){
        TransactionParty party = function.accept().findAny().orElse(null);
        assertThat(party).isNotNull();
        assertThat(party.getPartyRole()).isSameAs(expected.toString());
    }
    
    private void assertTransactionPartyNotFound(TransactionPartyFunction function){
        TransactionParty party = function.accept().findAny().orElse(null);
        assertThat(party).isNull();
    }
    
    private MultiVersionAttributes buildCodedParties(PartyRole partyRole){
        MultiVersionAttributes multiVersionAttributes = new MultiVersionAttributes();
        multiVersionAttributes.addCodedParty(partyRole, getTransactionParty(partyRole));
        return multiVersionAttributes;
    }
    
    private TransactionParty getTransactionParty(PartyRole role){
        TransactionParty party = TestSupport.getTransactionParty(role);
        return party;
    }
    
    
    private MultiVersionAttributes buildWithAllHeaderPartyRoles(){
        MultiVersionAttributes multiVersionAttributes = new MultiVersionAttributes();
        List<TransactionParty> allHeaderParties = getAllHeaderTransactionParties();
        assertThat(allHeaderParties).isNotNull().isNotEmpty();
        
        allHeaderParties.stream()
            .forEach(party -> {
                multiVersionAttributes.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party);
            });
        return multiVersionAttributes;
    }
    
    private List<TransactionParty> getAllHeaderTransactionParties(){
        List<TransactionParty> allHeaderParties = new ArrayList<>();
        assertThat(headerPartyRoles.size()).isEqualTo(11);
        
        headerPartyRoles.stream()
            .forEach(roles -> {
                TransactionParty party = TestSupport.getTestTransactionParty();
                party.setPartyRole(roles.toString());
                allHeaderParties.add(party);
            });
        
        assertThat(allHeaderParties.size()).isEqualTo(headerPartyRoles.size());
        return allHeaderParties;
    }
    
    
    @After
    public void cleanup(){
        
    }
    
    @FunctionalInterface
    interface TransactionPartyFunction{
        Stream<TransactionParty> accept();
    }
}