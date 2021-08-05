package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PartyAddressGeneralCommentsFormatterTest {
    
    @Test
    public void testPartyAddressFormattingBrokenAddressFields1(){
        Address address = Address.builder()
            .unstructuredAddress01("100G PASIR PANJANG ROAD,#08-19, LOB")
            .unstructuredAddress02("BY 2 @ INTERLOCAL CENTRE,  SINGAPOR")
            .unstructuredAddress03("E 118523Tel: (65) 6471-7588  Fax: (")
            .unstructuredAddress04("65) 6473-8991  Business Reg. No. 19")
            .street01("9603700R")
            .build();
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("100G PASIR PANJANG ROAD,#08-19,");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("LOBBY 2 @ INTERLOCAL CENTRE, ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("SINGAPORE 118523Tel: (65) 6471-7588");
        assertThat(address.getUnstructuredAddress04()).isEqualTo(" Fax: (65) 6473-8991  Business Reg.");
        assertThat(address.getStreet01()).isEqualTo("No. 199603700R");
        
    }
    
    @Test
    public void testPartyAddressFormattingBrokenAddressFields2(){
        Address address = Address.builder()
            .unstructuredAddress01("WARD,  HAI DUONG CITY, HAI DUONG PR") // max length, word PROVINCE broken
            .unstructuredAddress02("OVINCE,  VIET NAM  TAX ID: 08010950") // max length, tax id broken 0801095028
            .unstructuredAddress03("28  2ND NOTIFY PARTY:  OPEC PLASTIC") // max length, word PLASTICS broken
            .unstructuredAddress04("S JOINT STOCKCOMPANY  LOT 16, ROAD") // < max length, next field first word is its own word
            .street01("206-ZONE A,  PHO NOI A INDUSTRIALZO") // max length, word INDUSTRIALZONE broken
            .street02("NE,  DINH DU, VAN LAM, HUNG YEN, VI") // max length, remainder address part which did not fit is dropped off
            .build();
            
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(address.getStreet01()).isEqualTo("16, ROAD 206-ZONE A,  PHO NOI A");
        assertThat(address.getStreet02()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");        
    }
    
    @Test
    public void testPartyAddressFormattingWithBrokenAddressFields3(){
        Address address = Address.builder()
            .unstructuredAddress01("SALISBURY AVENUE MOUNT MAUNGANUI PO") //max length, the last word will be combined with the first word of next field
            .unstructuredAddress02("TAURANGA").build();
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        assertThat(address.getUnstructuredAddress01()).isEqualTo("SALISBURY AVENUE MOUNT MAUNGANUI");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("POTAURANGA");
        
    }
    
    @Test
    public void testPartyAddressFormattingWithBrokenAddressFields4(){
        Address address = Address.builder()
            .unstructuredAddress01("THE ANGLIA CENTRE, BLACKWATER CLOSE") //max length, the last word will be combined with the first word of next field
            .unstructuredAddress02("FAIRVIEW INDUSTRIAL ESTATE").build();
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("THE ANGLIA CENTRE, BLACKWATER");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("CLOSEFAIRVIEW INDUSTRIAL ESTATE");
        
    }
    
    @Test
    public void testPartyAddressFormattingWithProperAddressFields1(){
        Address address = Address.builder()
            .unstructuredAddress01("25 ANZAC STREET")
            .unstructuredAddress02("TAKAPUNA")
            .build();
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        assertThat(address.getUnstructuredAddress01()).isEqualTo("25 ANZAC STREET");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("TAKAPUNA");
    }
    
    @Test
    public void testPartyAddressFormattingWithProperAddressFields2(){
        Address address = Address.builder()
            .unstructuredAddress01("21 OAK ROADWIRI,  AUCKLAND")
            .unstructuredAddress02("AUCKLAND")
            .build();
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("21 OAK ROADWIRI,  AUCKLAND");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("AUCKLAND");
    }
}
