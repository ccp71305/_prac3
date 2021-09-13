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
    public void testAddressFormatting1WithPartyName(){
        // Address Lines 1 to 4 are Full 
        // Lines 1 to 4 all have Words Broken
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("100G PASIR PANJANG ROAD,#08-19,");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("LOBBY 2 @ INTERLOCAL CENTRE, ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("SINGAPORE 118523Tel: (65) 6471-7588");
        assertThat(address.getUnstructuredAddress04()).isEqualTo(" Fax: (65) 6473-8991  Business Reg.");
        assertThat(address.getStreet01()).isEqualTo("No. 199603700R");
    }
    
    @Test
    public void testAddressFormatting1WithMissingPartyName(){
        // Address Lines 1 to 4 are Full 
        // Lines 1 to 4 all have Words Broken
        // Party Name is missing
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("100G PASIR PANJANG ROAD,#08-19,");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("LOBBY 2 @ INTERLOCAL CENTRE, ");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("SINGAPORE 118523Tel: (65) 6471-7588");
        assertThat(address.getUnstructuredAddress03()).isEqualTo(" Fax: (65) 6473-8991  Business Reg.");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("No. 199603700R");
        assertThat(address.getStreet01()).isNullOrEmpty();        
    }
    
    @Test
    public void testPartyAddressFormatting2(){
        // Multiple address Lines are Full
        // Some lines have broken words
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(address.getStreet01()).isEqualTo("16, ROAD206-ZONE A,  PHO NOI A");
        assertThat(address.getStreet02()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");        
    }
    
    @Test
    public void testPartyAddressFormatting2WithMissingPartyName(){
        // Multiple address Lines are Full
        // Some lines have broken words
        // Party name is null
        Address address = Address.builder()
            .unstructuredAddress01("WARD,  HAI DUONG CITY, HAI DUONG PR") 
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("16, ROAD206-ZONE A,  PHO NOI A");
        assertThat(address.getStreet01()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");
        assertThat(address.getStreet02()).isEqualTo("HUNG YEN, VI");
    }
    
    @Test
    public void testPartyAddressFormatting3(){
        // Address line 1 is full and has a broken word at end
        Address address = Address.builder()
            .unstructuredAddress01("SALISBURY AVENUE MOUNT MAUNGANUI PO") //max length, the last word will be combined with the first word of next field
            .unstructuredAddress02("TAURANGA").build();
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("SALISBURY AVENUE MOUNT MAUNGANUI");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("POTAURANGA");
    }
    
    
    @Test
    public void testPartyAddressFormatting3WithMissingPartyName(){
        // Address line 1 is full and has a broken word at end
        // Party Name is null
        Address address = Address.builder()
            .unstructuredAddress01("SALISBURY AVENUE MOUNT MAUNGANUI PO") 
            .unstructuredAddress02("TAURANGA").build();
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("SALISBURY AVENUE MOUNT MAUNGANUI");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("POTAURANGA");
        assertThat(address.getUnstructuredAddress02()).isNullOrEmpty();
    }
    
    @Test
    public void testPartyAddressFormatting4(){
        // Address line1 is full Full and last word is broken
        Address address = Address.builder()
            .unstructuredAddress01("THE ANGLIA CENTRE, BLACKWATER CLOSE") //max length, the last word will be combined with the first word of next field
            .unstructuredAddress02("FAIRVIEW INDUSTRIAL ESTATE").build();
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("THE ANGLIA CENTRE, BLACKWATER");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("CLOSEFAIRVIEW INDUSTRIAL ESTATE");
    }
    
    @Test
    public void testPartyAddressFormatting4WithMissingPartyName(){
        // Address line1 is full Full and last word is broken
        // Party name is null
        Address address = Address.builder()
            .unstructuredAddress01("THE ANGLIA CENTRE, BLACKWATER CLOSE") 
            .unstructuredAddress02("FAIRVIEW INDUSTRIAL ESTATE").build();
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("THE ANGLIA CENTRE, BLACKWATER");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("CLOSEFAIRVIEW INDUSTRIAL ESTATE");
        assertThat(address.getUnstructuredAddress02()).isNullOrEmpty();
    }
    
    @Test
    public void testPartyAddressFormatting5() {
        // Multiple address lines are full with broken words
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(address.getStreet01()).isEqualTo("16, ROAD206-ZONE A,  PHO NOI A");
        assertThat(address.getStreet02()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");
    }
    
    @Test
    public void testPartyAddressFormatting5WithMissingPartyName() {
        // Multiple address lines are full with broken words
        Address address = Address.builder()
            .unstructuredAddress01("WARD,  HAI DUONG CITY, HAI DUONG PR") 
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("16, ROAD206-ZONE A,  PHO NOI A");
        assertThat(address.getStreet01()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");
        assertThat(address.getStreet02()).isEqualTo("HUNG YEN, VI");
    }
    
    @Test
    public void testPartyAddressFormatting6(){
        // Address line 1 is full with last word broken
        // formatting will use new address lines not present in input
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("New York City Name New York 30")           
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Name New York 30");
    }
    
    @Test
    public void testPartyAddressFormatting6WithMissingPartyName(){
        // Address line 1 is full with last word broken
        // Party name is null
        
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        assertThat(bookerParty.getPartyName1()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Name New York 30");
    }
    
    @Test
    public void testPartyAddressFormatting7(){
        // Address line 1 is full 
        // line 1 last word broken
        Address address = Address.builder()
            .unstructuredAddress01("Test Addressssss 35Charrrrr111Line1")
            .unstructuredAddress02("New York City Name New York 30")
            .unstructuredAddress03("New York City New York 30")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Name New York 30 New York City New");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("York 30");        
    }
    
    @Test
    public void testPartyAddressFormatting7WithMissingPartyName(){
        // Address line 1 is full 
        // line 1 last word broken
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Name New York 30 New York City New");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("York 30");
    }

    @Test
    public void testPartyAddressFormatting8(){
        // address line 1 is full with broken word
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Name New York 30 New York City New");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("York 30 New York City Name New York");
        assertThat(address.getStreet01()).isEqualTo("30");
    }
    
    @Test
    public void testPartyAddressFormatting8WithMissingPartyName(){
        // address line 1 is full with broken word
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("Test Addressssss");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("35Charrrrr111Line1New York City ");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Name New York 30 New York City New");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("York 30 New York City Name New York");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("30");
    }
    
    @Test
    public void testPartyAddressFormatting9(){
        // Address line 1 full but last word is not split with line 2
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("EPIC For import and export - Hisham");
        assertThat(address.getUnstructuredAddress02()).isEqualTo(" fawzy and his partners  7 BANY TAY");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("ST, HAMMAMAT AL QUBBA -  ZAYTUN - ");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("CAIRO - EGYPT Hisham Fawzi");
        assertThat(address.getStreet01()).isEqualTo("+201000473541     hisham@epic-egy.");
        assertThat(address.getStreet02()).isEqualTo("com Mohamed Ibrahim +201067539797");
    }
    
    @Test
    public void testPartyAddressFormatting9WithMissingPartyName(){
        // Address line 1 full but last word is not split with line 2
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("EPIC For import and export - Hisham");
        assertThat(address.getUnstructuredAddress01()).isEqualTo(" fawzy and his partners  7 BANY TAY");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("ST, HAMMAMAT AL QUBBA -  ZAYTUN - ");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("CAIRO - EGYPT Hisham Fawzi");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("+201000473541     hisham@epic-egy.");
        assertThat(address.getStreet01()).isEqualTo("com Mohamed Ibrahim +201067539797");
    }
    
    @Test
    public void testPartyAddressFormatting10(){
        // Address line 1 is full 
        // Line 1 last word not split 
        // Other lines last word broken 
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("EPIC For import and export - Hisham");
        assertThat(address.getUnstructuredAddress02()).isEqualTo(" fawzy and his partners 7 BANY TAY");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("ST, HAMMAMAT AL QUBBA - ZAYTUN -");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("CAIRO - EGYPT Hisham Fawzi");
        assertThat(address.getStreet01()).isEqualTo("+201000473541 hisham@epic-egy. com");
        assertThat(address.getStreet02()).isEqualTo("Mohamed Ibrahim +201067539797");
    }
    
    @Test
    public void testPartyAddressFormatting10WithPartyNameMissing(){
        // Address line 1 is full 
        // Line 1 last word not split 
        // Other lines last word broken 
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("EPIC For import and export - Hisham");
        assertThat(address.getUnstructuredAddress01()).isEqualTo(" fawzy and his partners 7 BANY TAY");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("ST, HAMMAMAT AL QUBBA - ZAYTUN -");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("CAIRO - EGYPT Hisham Fawzi");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("+201000473541 hisham@epic-egy. com");
        assertThat(address.getStreet01()).isEqualTo("Mohamed Ibrahim +201067539797");
        assertThat(address.getStreet02()).isNullOrEmpty();
    }
    
    @Test
    public void testPartyAddressFormatting11(){
        // address lines are not full 
        // no words are broken
        Address address = Address.builder()
            .unstructuredAddress01("25 ANZAC STREET")
            .unstructuredAddress02(" TAKAPUNA")
            .build();
    
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("25 ANZAC STREET  TAKAPUNA");
    }
    
    @Test
    public void testPartyAddressFormatting11WithMissingPartyName(){
        // address lines are not full 
        // no words are broken
        Address address = Address.builder()
            .unstructuredAddress01("25 ANZAC STREET")
            .unstructuredAddress02(" TAKAPUNA")
            .build();
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("25 ANZAC STREET  TAKAPUNA");
        assertThat(address.getUnstructuredAddress01()).isNullOrEmpty();
    }

    @Test
    public void testPartyAddressFormatting12(){
        // address lines are not full 
        // no words are broken
        Address address = Address.builder()
            .unstructuredAddress01("21 OAK ROADWIRI,  AUCKLAND")
            .unstructuredAddress02(" AUCKLAND")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("21 OAK ROADWIRI,  AUCKLAND  ");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("AUCKLAND");
    }
    
    @Test
    public void testPartyAddressFormatting12WithMissingPartyName(){
        // address lines are not full 
        // no words are broken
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("21 OAK ROADWIRI,  AUCKLAND  ");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("AUCKLAND");
        assertThat(address.getUnstructuredAddress02()).isNullOrEmpty();
    }    
    
    @Test
    public void testPartyAddressFormatting13(){
        // address lines are not full
        // words are not broken
        Address address = Address.builder()
            .unstructuredAddress01("THE ANGLIA CENTRE, BLACKWATER")
            .unstructuredAddress02("CLOSEFAIRVIEW INDUSTRIAL ESTATE")
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("THE ANGLIA CENTRE, BLACKWATER");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("CLOSEFAIRVIEW INDUSTRIAL ESTATE");
    }
    
    @Test
    public void testPartyAddressFormatting13WithPartyNameMissing(){
        // address lines are not full
        // words are not broken
        // party name is null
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("THE ANGLIA CENTRE, BLACKWATER");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("CLOSEFAIRVIEW INDUSTRIAL ESTATE");
        assertThat(address.getUnstructuredAddress02()).isNullOrEmpty();
    }

    @Test
    public void testPartyAddressFormatting14(){
        Address address = Address.builder()
            .unstructuredAddress01("HORSLEY ROAD 4")            
            .unstructuredAddress02("SUITE 3, BAKER HOUSE")            
            .build();
        
        printAddressLines(address);
        
        Contract requestContract = new BookingRequestContract();
        TransactionParty bookerParty = TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("HORSLEY ROAD 4 SUITE 3, BAKER HOUSE");
    }
    
    @Test
    public void testPartyAddressFormatting14WithPartyNameMissing(){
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("HORSLEY ROAD 4 SUITE 3, BAKER HOUSE");
        assertThat(address.getUnstructuredAddress01()).isNullOrEmpty();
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        printAddressLines(address);
    
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
        assertThat(address.getStreet01()).isEqualTo("Test Addressssss 35Charrrrr111Line5");
        assertThat(address.getStreet02()).isEqualTo("Test Addressssss 35Charrrrr111Line6");
    }
    
    @Test
    public void testAllAddressLinesCompleteWithPartyNameMissing(){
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line5");
        assertThat(address.getStreet01()).isEqualTo("Test Addressssss 35Charrrrr111Line6");
        assertThat(address.getStreet02()).isNullOrEmpty();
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
        assertThat(address.getStreet01()).isEqualTo("Test Addressssss 35Charrrrr111Line5");
    }
    
    @Test
    public void testAddressLine1To5CompleteWithPartyNameMissing(){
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line5");
        assertThat(address.getStreet01()).isNullOrEmpty();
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
    }
    
    @Test
    public void testAddressLine1To4CompleteWithPartyNameMissing(){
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line4");
        assertThat(address.getUnstructuredAddress04()).isNullOrEmpty();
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
    }
    
    @Test
    public void testAddressLine1To3CompleteWithPartyNameMissing(){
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line3");
        assertThat(address.getUnstructuredAddress03()).isNullOrEmpty();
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
            .partyName1(FULL_PARTY_NAME_1_2)
            .address(address).build();
        requestContract.getTransactionParties().add(bookerParty);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo(FULL_PARTY_NAME_1_2);
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
    }
    
    @Test
    public void testAddressLine1To2CompleteWithPartyNameMissing(){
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
        
        assertThat(bookerParty.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(bookerParty.getPartyName1()).isEqualTo("Test Addressssss 35Charrrrr111Line1");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("Test Addressssss 35Charrrrr111Line2");
        assertThat(address.getUnstructuredAddress02()).isNullOrEmpty();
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
    public void tesPartyAddressFormattingWithtMissingPartyNameKotahiScenario(){
        Contract requestContract = new BookingRequestContract();
    
        Address address = Address.builder()
            .unstructuredAddress01("2 GRAHAM STREET AUCKLAND CENTRAL")
            .build();
        
        TransactionParty party1 = TransactionParty.builder()
            .partyRole(PartyRole.Forwarder.toString())
            .partyINTTRACompanyId("880664")
            .address(address)
            .build();
    
        requestContract.getTransactionParties().add(party1);
        printAddressLines(address);
        
        assertThat(party1.getPartyName1()).isNullOrEmpty();
    
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        assertThat(party1.getPartyName1()).isEqualTo("2 GRAHAM STREET AUCKLAND CENTRAL");   
        assertThat(address.getUnstructuredAddress01()).isNullOrEmpty();
    }
    
    @Test
    public void testMissingPartyNameWithMultipleAddressLinesAndBrokenWords(){
        Contract requestContract = new BookingRequestContract();
    
        Address address = Address.builder()
            .unstructuredAddress01("100G PASIR PANJANG ROAD,#08-19, LOB")
            .unstructuredAddress02("BY 2 @ INTERLOCAL CENTRE,  SINGAPOR")
            .unstructuredAddress03("E 118523Tel: (65) 6471-7588  Fax: (")
            .unstructuredAddress04("65) 6473-8991  Business Reg. No. 19")
            .street01("9603700R")
            .build();
        
        TransactionParty party1 = TransactionParty.builder()
            .partyRole(PartyRole.Forwarder.toString())
            .partyINTTRACompanyId("880664")
            .address(address)
            .build();
        
        assertThat(party1.getPartyName1()).isNullOrEmpty();
        
        requestContract.getTransactionParties().add(party1);
        printAddressLines(address);
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
    
        printAddressLines(address);
        
        assertThat(party1.getPartyName1()).isEqualTo("100G PASIR PANJANG ROAD,#08-19,");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("LOBBY 2 @ INTERLOCAL CENTRE, ");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("SINGAPORE 118523Tel: (65) 6471-7588");
        assertThat(address.getUnstructuredAddress03()).isEqualTo(" Fax: (65) 6473-8991  Business Reg.");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("No. 199603700R");
    }
    
    @Test
    public void testMissingPartyNameWithMultipleFullAddressLinesAndBrokenWords(){
        Contract requestContract = new BookingRequestContract();
    
        Address address = Address.builder()
            .unstructuredAddress01("WARD,  HAI DUONG CITY, HAI DUONG PR") 
            .unstructuredAddress02("OVINCE,  VIET NAM  TAX ID: 08010950") 
            .unstructuredAddress03("28  2ND NOTIFY PARTY:  OPEC PLASTIC") 
            .unstructuredAddress04("S JOINT STOCKCOMPANY  LOT 16, ROAD") 
            .street01("206-ZONE A,  PHO NOI A INDUSTRIALZO") 
            .street02("NE,  DINH DU, VAN LAM, HUNG YEN, VI") 
            .build();
        
        TransactionParty party1 = TransactionParty.builder()
            .partyRole(PartyRole.Forwarder.toString())
            .partyINTTRACompanyId("880664")
            .address(address)
            .build();
        
        requestContract.getTransactionParties().add(party1);
        printAddressLines(address);
        
        assertThat(party1.getPartyName1()).isNullOrEmpty();
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(party1.getPartyName1()).isEqualTo("WARD,  HAI DUONG CITY, HAI DUONG");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("PROVINCE,  VIET NAM  TAX ID:");
        assertThat(address.getUnstructuredAddress02()).isEqualTo("0801095028  2ND NOTIFY PARTY:  OPEC");
        assertThat(address.getUnstructuredAddress03()).isEqualTo("PLASTICS JOINT STOCKCOMPANY  LOT ");
        assertThat(address.getUnstructuredAddress04()).isEqualTo("16, ROAD206-ZONE A,  PHO NOI A");
        assertThat(address.getStreet01()).isEqualTo("INDUSTRIALZONE,  DINH DU, VAN LAM,");
        assertThat(address.getStreet02()).isEqualTo("HUNG YEN, VI");
    }
    
    @Test
    public void testMissingPartyNameWithLine1FullAddressLinesAndBrokenWords(){
        Contract requestContract = new BookingRequestContract();
    
        Address address = Address.builder()
            .unstructuredAddress01("SALISBURY AVENUE MOUNT MAUNGANUI PO") 
            .unstructuredAddress02("TAURANGA").build();
        
        TransactionParty party1 = TransactionParty.builder()
            .partyRole(PartyRole.Forwarder.toString())
            .partyINTTRACompanyId("880664")
            .address(address)
            .build();
        
        requestContract.getTransactionParties().add(party1);
        printAddressLines(address);
        
        assertThat(party1.getPartyName1()).isNullOrEmpty();
        
        PartyNameAddressFormatter formatter = new PartyNameAddressFormatter();
        formatter.formatPartyAddressGeneralComments(requestContract);
        
        printAddressLines(address);
        
        assertThat(party1.getPartyName1()).isEqualTo("SALISBURY AVENUE MOUNT MAUNGANUI");
        assertThat(address.getUnstructuredAddress01()).isEqualTo("POTAURANGA");
        assertThat(address.getUnstructuredAddress02()).isNull();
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
