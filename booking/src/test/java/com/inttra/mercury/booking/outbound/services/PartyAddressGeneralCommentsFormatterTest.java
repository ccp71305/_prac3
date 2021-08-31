package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.inttra.mercury.booking.outbound.services.PartyNameAddressFormatter.UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH;
import static org.assertj.core.api.Assertions.assertThat;

public class PartyAddressGeneralCommentsFormatterTest {
    
    public static final String LONG_1024_CHARS_COMMENT = "General InformationGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information General Information " +
        "TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral Information " +
        "TextGeneral Information TextGeneral Information TextGeneral Information T1024"; // 1024 characters
    
    public static final String EXPECTED_LONG_1024_CHARS_COMMENT = "General InformationGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information General Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral" +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral Information TextGeneral " +
        "Information TextGeneral";
    
    // Without formatting this party name would show up in outbound as 
    // NAD+CZ+909080:160:192+Sunshine Enterprise of Malibu Islan:ds, Emerald and Diamond Enterprise:Malibu Islands 72+++Malibu+++US' 
    // Note how the word islands is broken into 'Islan' and 'ds' for the party name data elements 
    public static final String LONG_PARTY_NAME = "Sunshine Enterprise of Malibu Islands, Emerald and Diamond Enterprise"; 
    
    public static final String EXPECTED_PARTY_NAME1 = "Sunshine Enterprise of Malibu"; // partyName1 cannot accomodate 'Islands' for 35 char limit
    public static final String EXPECTED_PARTY_NAME2 = "Islands, Emerald and Diamond"; // partyName2 now has 'Islands' so it cannot accommodate the last word 'Enterprise' for 35 char limit
    
    public static final String FULL_PARTY_NAME_1_2 = "Surfing Enterprise of Hawaii Island";
    
    @Test
    public void testAddressFormattingLines1to4FullAndWordsBroken(){
        Address address = Address.builder()
            .unstructuredAddress01("100G PASIR PANJANG ROAD,#08-19, LOB")
            .unstructuredAddress02("BY 2 @ INTERLOCAL CENTRE,  SINGAPOR")
            .unstructuredAddress03("E 118523Tel: (65) 6471-7588  Fax: (")
            .unstructuredAddress04("65) 6473-8991  Business Reg. No. 19")
            .street01("9603700R")
            .build();
        
        printAddressLines(address);
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("100G PASIR PANJANG ROAD,#08-19,");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("LOBBY 2 @ INTERLOCAL CENTRE, ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("SINGAPORE 118523Tel: (65) 6471-7588");
        assertThat(address.getUnstructuredAddress04()).isEqualTo(" Fax: (65) 6473-8991  Business Reg.");
        assertThat(address.getStreet01()).isEqualTo("No. 199603700R");
        
    }
    
    @Test
    public void testPartyAddressFormattingMultipleLinesFullAndWordsBroken(){
        Address address = Address.builder()
            .unstructuredAddress01("WARD,  HAI DUONG CITY, HAI DUONG PR") // max length, word PROVINCE broken
            .unstructuredAddress02("OVINCE,  VIET NAM  TAX ID: 08010950") // max length, tax id broken 0801095028
            .unstructuredAddress03("28  2ND NOTIFY PARTY:  OPEC PLASTIC") // max length, word PLASTICS broken
            .unstructuredAddress04("S JOINT STOCKCOMPANY  LOT 16, ROAD") // < max length, next field first word is its own word
            .street01("206-ZONE A,  PHO NOI A INDUSTRIALZO") // max length, word INDUSTRIALZONE broken
            .street02("NE,  DINH DU, VAN LAM, HUNG YEN, VI") // max length, remainder address part which did not fit is dropped off
            .build();
          
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(address.getStreet01()).isEqualTo("16, ROAD206-ZONE A,  PHO NOI A");
        assertThat(address.getStreet02()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");        
    }
    
    @Test
    public void testPartyAddressFormattingLine1FullAndWordBroken(){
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
    public void testPartyAddressFormattingLine1FullAndWordBrokenVariation2(){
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
    public void testPartyAddressFormattingMultipleLinesFullWithWordsBroken() {
        Address address = Address.builder()
            .unstructuredAddress01("WARD,  HAI DUONG CITY, HAI DUONG PR") //max length, the last word will be combined with the first word of next field
            .unstructuredAddress02("OVINCE,  VIET NAM  TAX ID: 08010950")
            .unstructuredAddress03("28  2ND NOTIFY PARTY:  OPEC PLASTIC")
            .unstructuredAddress04("S JOINT STOCKCOMPANY  LOT 16, ROAD")
            .street01("206-ZONE A,  PHO NOI A INDUSTRIALZO")
            .street02("NE,  DINH DU, VAN LAM, HUNG YEN, VI")
            .build();
            
        printAddressLines(address);
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(address.getStreet01()).isEqualTo("16, ROAD206-ZONE A,  PHO NOI A");
        assertThat(address.getStreet02()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");
    
    }
    
    @Test
    public void testAddrFormattingWithLine1FullAndBrokenWordAndUsingUnusedAddressLines(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("New York City Name New York 30")           
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Name New York 30");
    }
    
    @Test
    public void testAddrFormattingWithLine1FullAndBrokenWordAndUsingUnusedAddressLinesVariation2(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("New York City Name New York 30")
            .unstructuredAddress03("New York City New York 30")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Name New York 30 New York City New");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("York 30");        
    }
    
    @Test
    public void testAddrFormattingWithLine1FullAndBrokenWordAndUsingUnusedAddressLinesVariation3(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("New York City Name New York 30")
            .unstructuredAddress03("New York City New York 30")
            .unstructuredAddress04("New York City Name New York 30")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Name New York 30 New York City New");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("York 30 New York City Name New York");
        assertThat(address.getStreet01()).isEqualTo("30");
    }    
    
    @Test
    public void testAddrFormattingWithLine1FullAndWordNotBrokenWithLine2(){
        Address address = Address.builder()
            .unstructuredAddress01("EPIC For import and export - Hisham")
            .unstructuredAddress02(" fawzy and his partners  7 BANY TA")
            .unstructuredAddress03("Y ST, HAMMAMAT AL QUBBA -  ZAYTUN -")
            .unstructuredAddress04(" CAIRO - EGYPT Hisham Fawzi +20100")
            .street01("0473541     hisham@epic-egy. com Mo")
            .street02("hamed Ibrahim +201067539797")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("EPIC For import and export - Hisham");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("fawzy and his partners  7 BANY TAY");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("ST, HAMMAMAT AL QUBBA -  ZAYTUN -");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("CAIRO - EGYPT Hisham Fawzi");
        assertThat(address.getStreet01()).isEqualTo("+201000473541     hisham@epic-egy.");
        assertThat(address.getStreet02()).isEqualTo("com Mohamed Ibrahim +201067539797");
    }
    
    @Test
    public void testAddrFormattingWithLine1FullAndWordNotBrokenWithLine2ButOtherLineWordsBroken(){
        Address address = Address.builder()
            .unstructuredAddress01("EPIC For import and export - Hisham")
            .unstructuredAddress02(" fawzy and his partners 7 BANY TAY ")
            .unstructuredAddress03("ST, HAMMAMAT AL QUBBA - ZAYTUN - CA")
            .unstructuredAddress04("IRO - EGYPT Hisham Fawzi +201000473")
            .street01("541 hisham@epic-egy. com Mohamed Ib")
            .street02("rahim +201067539797")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("EPIC For import and export - Hisham");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("fawzy and his partners 7 BANY TAY");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("ST, HAMMAMAT AL QUBBA - ZAYTUN -");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("CAIRO - EGYPT Hisham Fawzi");
        assertThat(address.getStreet01()).isEqualTo("+201000473541 hisham@epic-egy. com");
        assertThat(address.getStreet02()).isEqualTo("Mohamed Ibrahim +201067539797");
    }
    
    @Test
    public void testPartyAddrFormattingWithSomeLinesFullButStartingWithSpace(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02(" Test Addressssss 35Charrrrr111Line2")
            .unstructuredAddress03(" Test Addressssss 35Charrrrr111Line3")
            .unstructuredAddress04(" Test Addressssss 35Charrrrr111Line4")
            .street01(" Test Addressssss 35Charrrrr111Line5")
            .street02(" 6th Line Address 35Charrrrr210")
            .build();
    
        printAddressLines(address);
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        printAddressLines(address);
    
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
        assertThat(address.getStreet01()).isEqualTo("Test Addressssss 35Charrrrr111Line5");
        assertThat(address.getStreet02()).isEqualTo("6th Line Address 35Charrrrr210");
        
    }
    
    @Test
    public void testPartyAddressFormattingWithProperAddressFields1(){
        Address address = Address.builder()
            .unstructuredAddress01("25 ANZAC STREET")
            .unstructuredAddress02(" TAKAPUNA")
            .build();
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        assertThat(address.getUnstructuredAddress01()).isEqualTo("25 ANZAC STREET  TAKAPUNA");
    }
    
    @Test
    public void testPartyAddressFormattingWithProperAddressFields2(){
        Address address = Address.builder()
            .unstructuredAddress01("21 OAK ROADWIRI,  AUCKLAND")
            .unstructuredAddress02(" AUCKLAND")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("21 OAK ROADWIRI,  AUCKLAND  ");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("AUCKLAND");
    }
    
    
    
    @Test
    public void testPartyAddressFormattingWithProperAddressFields3(){
        Address address = Address.builder()
            .unstructuredAddress01("THE ANGLIA CENTRE, BLACKWATER")
            .unstructuredAddress02("CLOSEFAIRVIEW INDUSTRIAL ESTATE")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("THE ANGLIA CENTRE, BLACKWATER");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("CLOSEFAIRVIEW INDUSTRIAL ESTATE");
    }
    
    @Test
    public void testPartyAddressFormattingWithProperAddressFields4(){
        Address address = Address.builder()
            .unstructuredAddress01("HORSLEY ROAD 4")            
            .unstructuredAddress02("SUITE 3, BAKER HOUSE")            
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("HORSLEY ROAD 4 SUITE 3, BAKER HOUSE");
    }
    
    @Test
    public void testAllAddressLinesComplete(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1") 
            .unstructuredAddress02("Test Addressssss 35Charrrrr111Line2")
            .unstructuredAddress03("Test Addressssss 35Charrrrr111Line3")
            .unstructuredAddress04("Test Addressssss 35Charrrrr111Line4")
            .street01("Test Addressssss 35Charrrrr111Line5")
            .street02("Test Addressssss 35Charrrrr111Line6")
            .build();
    
        printAddressLines(address);
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        printAddressLines(address);
    
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
        assertThat(address.getStreet01()).isEqualTo("Test Addressssss 35Charrrrr111Line5");
        assertThat(address.getStreet02()).isEqualTo("Test Addressssss 35Charrrrr111Line6");
    }
    
    @Test
    public void testAddressLine1To5Complete(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("Test Addressssss 35Charrrrr111Line2")
            .unstructuredAddress03("Test Addressssss 35Charrrrr111Line3")
            .unstructuredAddress04("Test Addressssss 35Charrrrr111Line4")
            .street01("Test Addressssss 35Charrrrr111Line5")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
        assertThat(address.getStreet01()).isEqualTo("Test Addressssss 35Charrrrr111Line5");
    }
    
    @Test
    public void testAddressLine1To4Complete(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("Test Addressssss 35Charrrrr111Line2")
            .unstructuredAddress03("Test Addressssss 35Charrrrr111Line3")
            .unstructuredAddress04("Test Addressssss 35Charrrrr111Line4")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
    }
    
    @Test
    public void testAddressLine1To3Complete(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("Test Addressssss 35Charrrrr111Line2")
            .unstructuredAddress03("Test Addressssss 35Charrrrr111Line3")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
    }
    
    @Test
    public void testAddressLine1To2Complete(){
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("Test Addressssss 35Charrrrr111Line2")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
    }
    
    @Test
    public void testMultiLineGeneralComments(){
        Contract requestContract = new BookingRequestContract();
        List<String> commentsList = Arrays.asList("PLS BOOK15/02 SPLIT FROM CNB0167378", 
            "WE DON'T PREFER ODD DEPOT",
            "TRANSIT TIME AS PER NESTLE CONTRACT 11");
        requestContract.setGeneralComments(commentsList);
        
        printComments(commentsList);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        List<String> formattedCommentsList = requestContract.getGeneralComments();
        
        // In outbound the lines should not join with previous lines
        assertThat(formattedCommentsList)
            .isNotEmpty()
            .hasSize(3)
            .containsExactly("PLS BOOK15/02 SPLIT FROM CNB0167378 ", 
                "WE DON'T PREFER ODD DEPOT ",
                "TRANSIT TIME AS PER NESTLE CONTRACT 11");
        
        printComments(formattedCommentsList);
        
    }
    
    @Test
    public void test1024charsGeneralComments(){
        Contract requestContract = new BookingRequestContract();
        List<String> commentsList = Arrays.asList(LONG_1024_CHARS_COMMENT);
        requestContract.setGeneralComments(commentsList);
        
        assertThat(LONG_1024_CHARS_COMMENT.length()).isEqualTo(1024);
        
        
        printComments(commentsList);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        commentsList = requestContract.getGeneralComments();
        printComments(commentsList);
        assertThat(commentsList.get(0)).isEqualTo(EXPECTED_LONG_1024_CHARS_COMMENT);
    }
    
    @Test
    public void testLongPartyNames(){
        Contract requestContract = new BookingRequestContract();
        
        String partyName = LONG_PARTY_NAME;
        assertThat(partyName.length()).isGreaterThan(35);
        
        String partyName1 = LONG_PARTY_NAME.substring(0,35);        
        assertThat(partyName1.length()).isEqualTo(35);
        
        String partyName2 = LONG_PARTY_NAME.substring(35);
        assertThat(partyName2.length()).isLessThanOrEqualTo(35);    
    
        TransactionParty party1 = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(partyName1)
            .partyName2(partyName2)
            .build();
        
        requestContract.getTransactionParties().add(party1);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        assertThat(party1.getPartyName1()).isEqualTo(EXPECTED_PARTY_NAME1);
        assertThat(party1.getPartyName2()).isEqualTo(EXPECTED_PARTY_NAME2);
        
        // the party names for this party is now updated in the contract during outbound processing. 
        // if this party comes up in another subscription, we need not format again
        formatter.formatPartyAddressGeneralComments(requestContract);        
    
        assertThat(party1.getPartyName1()).isEqualTo(EXPECTED_PARTY_NAME1);
        assertThat(party1.getPartyName2()).isEqualTo(EXPECTED_PARTY_NAME2);
    }
    
    @Test
    public void testLongPartyNamesWithFullPartyName1AndPartyName2(){
        Contract requestContract = new BookingRequestContract();
        
        String partyName1 = FULL_PARTY_NAME_1_2;
        String partyName2 = FULL_PARTY_NAME_1_2;
        assertThat(partyName1.length()).isEqualTo(UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH);
        assertThat(partyName2.length()).isEqualTo(UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH);
        
        TransactionParty party1 = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(partyName1)
            .partyName2(partyName2)
            .build();
        
        requestContract.getTransactionParties().add(party1);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        assertThat(party1.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(party1.getPartyName2()).isEqualTo(FULL_PARTY_NAME_1_2);
        
        // the party names for this party is now updated in the contract during outbound processing. 
        // if this party comes up in another subscription, we need not format again
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(party1.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(party1.getPartyName2()).isEqualTo(FULL_PARTY_NAME_1_2);
    }
    
    @Test
    public void testEquipmentMultiLineComments(){
        BookingRequestContract requestContract = new BookingRequestContract();
        
        List<String> equipmentCommentList1 = Arrays.asList(
            "PLS BOOK15/02 SPLIT FROM CNB0167378",
            "WE DON'T PREFER ODD DEPOT",
            "TRANSIT TIME AS PER NESTLE CONTRACT 11");
    
        List<String> equipmentCommentList2 = Arrays.asList(
            "This is for Haulage Equipment Comment test",
            "All Lines but last should have a whitespace at the end",
            "So that in outbound, they do not get joined and are readable");
        
        Equipment one = new Equipment();
        one.setComments(equipmentCommentList1);
        
        Equipment two = new Equipment();
        two.setComments(equipmentCommentList2);
        
        List<Equipment> equipmentList = new ArrayList<>();
        equipmentList.add(one);
        equipmentList.add(two);
    
        requestContract.setEquipments(equipmentList);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(requestContract.getEquipments()).hasSize(2);
    
        List<String> equipmentOneComments = requestContract.getEquipments().get(0).getComments();
        // In outbound the lines should not join with previous lines
        assertThat(equipmentOneComments)
            .isNotEmpty()
            .hasSize(3)
            .containsExactly("PLS BOOK15/02 SPLIT FROM CNB0167378 ",
                "WE DON'T PREFER ODD DEPOT ",
                "TRANSIT TIME AS PER NESTLE CONTRACT 11");
        
        List<String> equipmentTwoComments = requestContract.getEquipments().get(1).getComments();
        assertThat(equipmentTwoComments)
            .isNotEmpty()
            .hasSize(3)
            .containsExactly("This is for Haulage Equipment Comment test ",
                "All Lines but last should have a whitespace at the end ",
                "So that in outbound, they do not get joined and are readable");
    }
    
    @Test
    public void testHaulagePartyNameAddressAndEquipmentComments(){
        BookingRequestContract requestContract = new BookingRequestContract();
        
        //Create Equipment comments
        List<String> eqComments = Arrays.asList(
            "This is for Haulage Equipment Comment test",
            "All Lines but last should have a whitespace at the end",
            "So that in outbound, they do not get joined and are readable");
        
        // Create Address fields
        Address hpShipFromAddress = Address.builder()
            .unstructuredAddress01("100G PASIR PANJANG ROAD,#08-19, LOB")
            .unstructuredAddress02("BY 2 @ INTERLOCAL CENTRE,  SINGAPOR")
            .unstructuredAddress03("E 118523Tel: (65) 6471-7588  Fax: (")
            .unstructuredAddress04("65) 6473-8991  Business Reg. No. 19")
            .street01("9603700R")
            .build();
    
        Address hpShipToAddress = Address.builder()
            .unstructuredAddress01("WARD,  HAI DUONG CITY, HAI DUONG PR") // max length, word PROVINCE broken
            .unstructuredAddress02("OVINCE,  VIET NAM  TAX ID: 08010950") // max length, tax id broken 0801095028
            .unstructuredAddress03("28  2ND NOTIFY PARTY:  OPEC PLASTIC") // max length, word PLASTICS broken
            .unstructuredAddress04("S JOINT STOCKCOMPANY  LOT 16, ROAD") // < max length, next field first word is its own word
            .street01("206-ZONE A,  PHO NOI A INDUSTRIALZO") // max length, word INDUSTRIALZONE broken
            .street02("NE,  DINH DU, VAN LAM, HUNG YEN, VI") // max length, remainder address part which did not fit is dropped off
            .build();
    
        // Create Haulage Party Names
        String partyName1 = LONG_PARTY_NAME.substring(0,35);
        assertThat(partyName1.length()).isEqualTo(35);
    
        String partyName2 = LONG_PARTY_NAME.substring(35);
        assertThat(partyName2.length()).isLessThanOrEqualTo(35);
        
        //Create Haulage TransaactionParty
        TransactionParty hpShipFrom = TransactionParty.builder()
            .partyRole(PartyRole.ShipFrom.toString())
            .partyName1(partyName1)
            .partyName2(partyName2)
            .address(hpShipFromAddress).build();
    
        TransactionParty hpShipTo = TransactionParty.builder()
            .partyRole(PartyRole.ShipTo.toString())
            .partyName1(partyName1)
            .partyName2(partyName2)
            .address(hpShipToAddress).build();
    
        // Create Haulage Points
        HaulagePoint hp1 = HaulagePoint.builder()
            .haulageParty(hpShipFrom)
            .build();
            
        HaulagePoint hp2 = HaulagePoint.builder()
            .haulageParty(hpShipTo)
            .build();
        
        // Create Equipment Haulage
        EquipmentHaulage eqHaulage = EquipmentHaulage.builder()
            .arrangement("Test")
            .points(Arrays.asList(hp1, hp2))
            .build();
        
        // Finally add it all to Equipment 
        Equipment equipment = Equipment.builder()
            .comments(eqComments)
            .haulage(eqHaulage)
            .build();
    
        requestContract.setEquipments(Arrays.asList(equipment));
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        // Assert for formatted comment 
        List<String> formattedComments = requestContract.getEquipments().get(0).getComments();
        assertThat(formattedComments)
            .isNotEmpty()
            .hasSize(3)
            .containsExactly("This is for Haulage Equipment Comment test ",
                "All Lines but last should have a whitespace at the end ",
                "So that in outbound, they do not get joined and are readable");
        
        // Assert for formatted party names
        assertThat(hpShipFrom.getPartyName1()).isEqualTo(EXPECTED_PARTY_NAME1);
        assertThat(hpShipFrom.getPartyName2()).isEqualTo(EXPECTED_PARTY_NAME2);
    
        assertThat(hpShipTo.getPartyName1()).isEqualTo(EXPECTED_PARTY_NAME1);
        assertThat(hpShipTo.getPartyName2()).isEqualTo(EXPECTED_PARTY_NAME2);
        
        // Assert for formatted haulage party Address
        assertThat(hpShipFrom.getAddress().getUnstructuredAddress01()).isEqualTo("100G PASIR PANJANG ROAD,#08-19,");
        assertThat(hpShipFrom.getAddress().getUnstructuredAddress02()).isEqualTo("LOBBY 2 @ INTERLOCAL CENTRE, ");
        assertThat(hpShipFrom.getAddress().getUnstructuredAddress03()).isEqualTo("SINGAPORE 118523Tel: (65) 6471-7588");
        assertThat(hpShipFrom.getAddress().getUnstructuredAddress04()).isEqualTo(" Fax: (65) 6473-8991  Business Reg.");
        assertThat(hpShipFrom.getAddress().getStreet01()).isEqualTo("No. 199603700R");
    
        assertThat(hpShipTo.getAddress().getUnstructuredAddress01()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(hpShipTo.getAddress().getUnstructuredAddress02()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(hpShipTo.getAddress().getUnstructuredAddress03()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(hpShipTo.getAddress().getUnstructuredAddress04()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(hpShipTo.getAddress().getStreet01()).isEqualTo("16, ROAD206-ZONE A,  PHO NOI A");
        assertThat(hpShipTo.getAddress().getStreet02()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");
    }
    
    private void printAddressLines(Address address) {
        System.out.println("--------------------");
        if(address.getUnstructuredAddress01() != null)
            System.out.printf("%s\n", address.getUnstructuredAddress01());
        if(address.getUnstructuredAddress02() != null)
            System.out.printf("%s\n", address.getUnstructuredAddress02());
        if(address.getUnstructuredAddress03() != null)
            System.out.printf("%s\n", address.getUnstructuredAddress03());
        if(address.getUnstructuredAddress04() != null)
            System.out.printf("%s\n", address.getUnstructuredAddress04());
        if(address.getStreet01() != null)
            System.out.printf("%s\n", address.getStreet01());
        if(address.getStreet02() != null)
            System.out.printf("%s\n", address.getStreet02());
        System.out.println("--------------------");
    }
    
    private void printComments(List<String> comments){
        System.out.println(comments);
    }
    
    
}
