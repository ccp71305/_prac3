package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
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
            .unstructuredAddress01("TEST LENGTH 35 TEXT TEST LENGTH 35T")
            .unstructuredAddress02("EXTTEST LENGTH 35 TEXTTEST LENGTH 3")
            .unstructuredAddress03("5 TEXTTEST LENGTH 35 TEXTTEST LENGT")
            .unstructuredAddress04("H 35 TEXT TEST LENGTH 35TEXTTEST LE")
            .street01("NGTH 35 TEXTTEST LENGTH 35 TEXTTEST")
            .street02(" LENGTH 35 TEXT")
            .build();
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("TEST LENGTH 35 TEXT TEST LENGTH");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("35TEXTTEST LENGTH 35 TEXTTEST ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("LENGTH 35 TEXTTEST LENGTH 35");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("TEXTTEST LENGTH 35 TEXT TEST LENGTH");
        assertThat(address.getStreet01()).isEqualTo("35TEXTTEST LENGTH 35 TEXTTEST ");
        assertThat(address.getStreet02()).isEqualTo("LENGTH 35 TEXTTEST LENGTH 35 TEXT");        
    }
}
