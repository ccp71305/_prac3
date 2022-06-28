package com.inttra.mercury.booking.outbound.model;


import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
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
    public void testAddCodedParty_withNullParty() {
        // negative test 
        MultiVersionAttributes mva = new MultiVersionAttributes();
        assertThat(mva.hasCodedParties()).isFalse();
        
        mva.addCodedParty(PartyRole.MessageRecipient, null);
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(0);
    }
    
    @Test
    public void testAddCodedParty() {
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty msgRecipientCoded = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        mva.addCodedParty(PartyRole.MessageRecipient, msgRecipientCoded);
        
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);        
    }
    
    @Test
    public void testAddCodedParty_NegativeTest() {
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty msgRecipientCoded = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);        
        mva.addCodedParty(PartyRole.MessageRecipient, msgRecipientCoded);
        
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    
        // negative test should not break .. set the company id to null
        TransactionParty msgRecipientCoded_2 = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        msgRecipientCoded_2.setPartyINTTRACompanyId(null);
        assertThat(msgRecipientCoded_2.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addCodedParty(PartyRole.MessageRecipient, msgRecipientCoded_2);
    
        // no effect on MVA
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1); // this should remain same
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    }
    
    @Test
    public void testAddCodedParty_SameRole_DiffCompanyId() {
        // In different versions, a party can be added in a same role but with differfent company id
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty shipperCodedParty = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact, ContactType.NotificationContact);
        mva.addCodedParty(PartyRole.Shipper, shipperCodedParty);
    
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    
        TransactionParty shipperCodedParty_2 = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact, ContactType.NotificationContact);
        mva.addCodedParty(PartyRole.Shipper, shipperCodedParty_2);
        
        assertThat(mva.hasCodedParties()).isTrue();        
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(2); // shipper role now has two different companies
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);        
    }
    
    @Test
    public void testAddCodedParty_SameRole_SameCompany_WithoutPushNTEmails() {
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty shipperCodedParty = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        assertThat(shipperCodedParty.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addCodedParty(PartyRole.Shipper, shipperCodedParty);
    
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    
        TransactionParty shipperCodedPartyWithoutPushNT = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact);
        // set company id to be same 
        shipperCodedPartyWithoutPushNT.setPartyINTTRACompanyId(shipperCodedParty.getPartyINTTRACompanyId());
    
        assertThat(shipperCodedPartyWithoutPushNT.getPushNotificationEmailAddresses()).isNotNull().isEmpty();
        mva.addCodedParty(PartyRole.Shipper, shipperCodedPartyWithoutPushNT);
        
        assertThat(mva.hasCodedParties()).isTrue();
        // role and company id same, but latest version do not have push NT emails, so not over-ridden
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(1); 
        assertThat(mva.getShipper().collect(Collectors.toList()).get(0).getPushNotificationEmailAddresses()).containsExactlyInAnyOrderElementsOf(shipperCodedParty.getPushNotificationEmailAddresses());
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    }
    
    @Test
    public void testAddCodedParty_SameRole_SameCompany_WithPushNTEmails() {
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty shipperCodedParty = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact, ContactType.NotificationContact);
    
        assertThat(shipperCodedParty.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addCodedParty(PartyRole.Shipper, shipperCodedParty);
    
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    
        TransactionParty shipperCodedPartyWithPushNT = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact, ContactType.NotificationContact);
        // set company id to be same 
        shipperCodedPartyWithPushNT.setPartyINTTRACompanyId(shipperCodedParty.getPartyINTTRACompanyId());
        // set the push NT email to something else so we can assert 
        shipperCodedPartyWithPushNT.getNotificationContacts().get(0).setEmails(Arrays.asList("testPushNT@e2open.com"));
    
        assertThat(shipperCodedPartyWithPushNT.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addCodedParty(PartyRole.Shipper, shipperCodedPartyWithPushNT);
    
        assertThat(mva.hasCodedParties()).isTrue();
        // role and company id same, but latest version does have push NT emails, so it is over-ridden
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(1);
        assertThat(mva.getShipper().collect(Collectors.toList()).get(0).getPushNotificationEmailAddresses()).doesNotContainAnyElementsOf(shipperCodedParty.getPushNotificationEmailAddresses());
        assertThat(mva.getShipper().collect(Collectors.toList()).get(0).getPushNotificationEmailAddresses()).containsExactly("testPushNT@e2open.com");
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    }
    
    @Test
    public void addNullCodedParty_To_MVA_WithNonCodedParty_InSameRole() {
        // Negative test  
        // MVA has { MessageRecipient = [{Party 1, company id = some value ..}, {Party 2, company id = null ..}]
        
        MultiVersionAttributes mva = new MultiVersionAttributes();
        
        TransactionParty msgRecipientNonCoded = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty msgRecipientCoded = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCoded); // add party with null company first 
        mva.addCodedParty(PartyRole.MessageRecipient, msgRecipientCoded);
        
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
        
        // attempt to add a null coded party will have no effect 
        mva.addCodedParty(PartyRole.MessageRecipient, null);
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
    }
    
    @Test
    public void addSameCodedParty_InSameRole_To_MVA_Having_NonCodedParty_InSameRole() {
        // Negative test (null check was added post QA finding) 
        // MVA has { MessageRecipient = [{Party 1, company id = some value ..}, {Party 2, company id = null ..}]
        MultiVersionAttributes mva = new MultiVersionAttributes();
        
        TransactionParty msgRecipientNonCoded = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty msgRecipientCoded = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCoded); // add party with null company first 
        mva.addCodedParty(PartyRole.MessageRecipient, msgRecipientCoded);
        
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
        
        // Add the same coded party with non-null push NT email. 
        // (a new booking version can add/update new push NT for same party with same role)
        TransactionParty msgRecipientCoded2 = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        // set the company id to the id of the prev instance 
        msgRecipientCoded2.setPartyINTTRACompanyId(msgRecipientCoded.getPartyINTTRACompanyId());
        
        // no effect and no NPE. NPE was check added post QA testing 
        // for coded parties, the entry in MVA is updated, if latest version has push NT emails 
        mva.addCodedParty(PartyRole.MessageRecipient, msgRecipientCoded2);
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
    }
    
    @Test
    public void testAddNonCodedParty_withNullParty() {
        // negative test 
        MultiVersionAttributes mva = new MultiVersionAttributes();
        assertThat(mva.hasCodedParties()).isFalse();
        
        mva.addNonCodedParty(PartyRole.MessageRecipient, null);
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(0);
    }    
    
    @Test
    public void testAddNonCodedParty() {
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty msgRecipentNonCoded = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipentNonCoded);
        
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    }
    
    @Test
    public void testAddNonCodedParty_DiffRole() {
         
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty msgRecipientNonCodedParty = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCodedParty);
        
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
        
        TransactionParty mainNotifyParty = buildSingleNonCodedPartywithContact(PartyRole.MainNotifyParty,
            ContactType.InformationContact, ContactType.NotificationContact);
        mva.addNonCodedParty(PartyRole.MainNotifyParty, mainNotifyParty);
        
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.MainNotifyParty)).isEqualTo(1);        
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0); 
    }
    
    @Test
    public void testAddNonCodedParty_SameRole_WithoutPushNTEmails() {
        
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty msgRecipientNonCodedParty = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        assertThat(msgRecipientNonCodedParty.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCodedParty);
        
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
        
        TransactionParty msgRecipientNonCodedParty_2 = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact);
    
        assertThat(msgRecipientNonCodedParty_2.getPushNotificationEmailAddresses()).isNotNull().isEmpty();
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCodedParty_2);
    
        // role same, but latest version do not have push NT emails, so not over-ridden
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.getMessageRecipient().collect(Collectors.toList()).get(0).getPushNotificationEmailAddresses())
            .containsExactlyInAnyOrderElementsOf(msgRecipientNonCodedParty.getPushNotificationEmailAddresses());
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    }
    
    @Test
    public void testAddNonCodedParty_SameRole_WithPushNTEmails() {
        
        MultiVersionAttributes mva = new MultiVersionAttributes();
        TransactionParty msgRecipientNonCodedParty = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        assertThat(msgRecipientNonCodedParty.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCodedParty);
        
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
        
        TransactionParty msgRecipientNonCodedParty_2 = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);    
        // set the push NT email to something else so we can assert 
        msgRecipientNonCodedParty_2.getNotificationContacts().get(0).setEmails(Arrays.asList("testPushNT@e2open.com"));
        
        assertThat(msgRecipientNonCodedParty_2.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCodedParty_2);
        
        // role same, but latest version does have push NT emails, so it is over-ridden
        assertThat(mva.hasCodedParties()).isFalse();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(1);
        assertThat(mva.getMessageRecipient().collect(Collectors.toList()).get(0).getPushNotificationEmailAddresses()).doesNotContainAnyElementsOf(msgRecipientNonCodedParty.getPushNotificationEmailAddresses());
        assertThat(mva.getMessageRecipient().collect(Collectors.toList()).get(0).getPushNotificationEmailAddresses()).containsExactly("testPushNT@e2open.com");
        assertThat(mva.sizeForPartyRole(PartyRole.Booker)).isEqualTo(0);
    }


    @Test
    public void addNullNonCodedParty_To_MVA_WithNonCodedParty_InSameRole() {
        // Negative test 
        MultiVersionAttributes mva = new MultiVersionAttributes();
        
        TransactionParty msgRecipientNonCoded = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty msgRecipientCoded = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCoded); // add party with null company first 
        mva.addCodedParty(PartyRole.MessageRecipient, msgRecipientCoded);
        
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
        
        // attempt to add a null non-coded party will have no effect. No NPE
        mva.addNonCodedParty(PartyRole.MessageRecipient, null);
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
    }
    
    @Test
    public void addNonCodedParty_InSameRole_To_MVA_Having_NonCodedParty_InSameRole() {
        // Negative test (null check was added post QA finding) 
        // MVA has { MessageRecipient = [{Party 1, company id = some value ..}, {Party 2, company id = null ..}]
        MultiVersionAttributes mva = new MultiVersionAttributes();
        
        TransactionParty msgRecipientNonCoded = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        TransactionParty msgRecipientCoded = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCoded); // add party with null company first 
        mva.addCodedParty(PartyRole.MessageRecipient, msgRecipientCoded);
        
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
        
        // add a non-coded party now with same role and non-null push NT email 
        TransactionParty msgRecipientNonCoded2 = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        // for non-coded parties, the entry is updated if latest version has push NT emails  
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientNonCoded2);
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
    }
    
    @Test
    public void test_addCodedPartiesWithoutOverride_withPushNT() {
        
        MultiVersionAttributes mva = new MultiVersionAttributes();
        
        // Shipper 1 with Push NT (consider we are mocking request version)
        TransactionParty shipperFromRequestVersion = buildSinglePartywithContact(PartyRole.Shipper, ContactType.InformationContact, ContactType.NotificationContact);
        assertThat(shipperFromRequestVersion.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addCodedParty(PartyRole.Shipper, shipperFromRequestVersion);
    
        // Shipper 2, also with Push NT (consider we are mocking carrier version, we do not need to override this push NT) 
        TransactionParty shipperFromCarrierVersion = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact, ContactType.NotificationContact);
        // set company id to be same 
        shipperFromCarrierVersion.setPartyINTTRACompanyId(shipperFromRequestVersion.getPartyINTTRACompanyId());
        // set the push NT email to something else so we can assert 
        shipperFromCarrierVersion.getNotificationContacts().get(0).setEmails(Arrays.asList("testPushNT@e2open.com"));
        
        // add to MVA 
        mva.addCodedPartyWithoutOverride(PartyRole.Shipper, shipperFromCarrierVersion);
    
        assertThat(mva.hasCodedParties()).isTrue();
        // role and company id same, but carrier version also had push NT emails
        // Expectation is to NOT override but add to MVA 
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(2);
        
        // match push NT from Request version 
        assertThat(mva.getShipper().collect(Collectors.toList()).get(0).getPushNotificationEmailAddresses()).containsExactlyInAnyOrderElementsOf(shipperFromRequestVersion.getPushNotificationEmailAddresses());
        
        // match push NT from Carrier version 
        assertThat(mva.getShipper().collect(Collectors.toList()).get(1).getPushNotificationEmailAddresses()).containsExactlyInAnyOrderElementsOf(shipperFromCarrierVersion.getPushNotificationEmailAddresses());
    }
    
    @Test
    public void test_addCodedPartiesWithoutOverride_withoutPushNT() {
        MultiVersionAttributes mva = new MultiVersionAttributes();
    
        // Shipper 1 with Push NT (consider we are mocking request version)
        TransactionParty shipperFromRequestVersion = buildSinglePartywithContact(PartyRole.Shipper, ContactType.InformationContact, ContactType.NotificationContact);
        assertThat(shipperFromRequestVersion.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addCodedParty(PartyRole.Shipper, shipperFromRequestVersion);
    
        // Shipper 2, WITHOUT Push NT  (consider we are mocking carrier version) 
        TransactionParty shipperFromCarrierVersion = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact);
        // set company id to be same 
        shipperFromCarrierVersion.setPartyINTTRACompanyId(shipperFromRequestVersion.getPartyINTTRACompanyId());
            
        // add to MVA - this will not add since there is NO Push NT in carrier version 
        mva.addCodedPartyWithoutOverride(PartyRole.Shipper, shipperFromCarrierVersion);
    
        assertThat(mva.hasCodedParties()).isTrue();
        // role and company id same, but carrier version do NOT have Push NT
        // Expectation is MVA will only contain the Request Version party 
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(1);
    
        // match push NT from Request version 
        assertThat(mva.getShipper().collect(Collectors.toList()).get(0).getPushNotificationEmailAddresses()).containsExactlyInAnyOrderElementsOf(shipperFromRequestVersion.getPushNotificationEmailAddresses());
    }
    
    @Test
    public void testGetAllParties_CustomerStatuses() {
        // if the MVA party map, for a given role, contains a List of TransactionParty with size > 1,
        // with the same non-null Inttra Company id or null Inttra Company id, then the first entry 
        // will always be the customer status version (request/amend). 
        // Any subsequent entry if present will have been entered during carrier status version (confirm/pending)
    
        MultiVersionAttributes mva = new MultiVersionAttributes();
    
        // Shipper 1 with Push NT (consider we are mocking request version)
        TransactionParty shipperFromRequestVersion = buildSinglePartywithContact(PartyRole.Shipper, ContactType.InformationContact, ContactType.NotificationContact);
        assertThat(shipperFromRequestVersion.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addCodedParty(PartyRole.Shipper, shipperFromRequestVersion);
        
        // MessageRecipient 1 (non-coded) with Push NT (.. request version) 
        TransactionParty msgRecipientRequestVersion = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient, ContactType.InformationContact, ContactType.NotificationContact);
        assertThat(msgRecipientRequestVersion.getPushNotificationEmailAddresses()).isNotNull().isNotEmpty();
        mva.addNonCodedParty(PartyRole.MessageRecipient, msgRecipientRequestVersion);
    
        // Shipper 2, also with Push NT (consider we are mocking carrier version, we do not need to override this push NT) 
        TransactionParty shipperFromCarrierVersion = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact, ContactType.NotificationContact);
        // set company id to be same 
        shipperFromCarrierVersion.setPartyINTTRACompanyId(shipperFromRequestVersion.getPartyINTTRACompanyId());
        // set the push NT email to something else so we can assert 
        shipperFromCarrierVersion.getNotificationContacts().get(0).setEmails(Arrays.asList("testShipperPushNTFromCarrier@e2open.com"));
    
        // add to MVA 
        mva.addCodedPartyWithoutOverride(PartyRole.Shipper, shipperFromCarrierVersion);
    
        // MessageRecipient 2 (non-coded) with Push NT (.. carrier version) 
        TransactionParty msgRecipientCarrierVersion = buildSingleNonCodedPartywithContact(PartyRole.MessageRecipient, ContactType.InformationContact, ContactType.NotificationContact);
        // set the push NT email to something else so we can assert 
        msgRecipientCarrierVersion.getNotificationContacts().get(0).setEmails(Arrays.asList("testMRPushNTFromCarrier@e2open.com"));
        
        // add to MVA
        mva.addNonCodedPartyWithoutOverride(PartyRole.MessageRecipient, msgRecipientCarrierVersion);
        
        assertThat(mva.hasCodedParties()).isTrue();
        assertThat(mva.sizeForPartyRole(PartyRole.Shipper)).isEqualTo(2);
        assertThat(mva.sizeForPartyRole(PartyRole.MessageRecipient)).isEqualTo(2);
        
        List<TransactionParty> customerStatusParties = mva.getAllCustomerStatusParties().collect(Collectors.toList());
        assertThat(customerStatusParties.size()).isEqualTo(2);
        assertThat(customerStatusParties)
            .filteredOn(party -> party.getPartyRole().equalsIgnoreCase(PartyRole.Shipper.name())).isNotNull();
        
        TransactionParty custStatusShipperActual = customerStatusParties.stream()
            .filter(party -> party.getPartyRole().equalsIgnoreCase(PartyRole.Shipper.name()))
            .collect(Collectors.toList()).get(0);
        assertThat(custStatusShipperActual).isSameAs(shipperFromRequestVersion);
        
        TransactionParty custStatusMsgRecipientActual = customerStatusParties.stream()
            .filter(party -> party.getPartyRole().equalsIgnoreCase(PartyRole.MessageRecipient.name()))
            .collect(Collectors.toList()).get(0);
        assertThat(custStatusMsgRecipientActual).isSameAs(msgRecipientRequestVersion);        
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
    
    private TransactionParty buildSinglePartywithContact(PartyRole role, ContactType... contactTypes) {
        TransactionParty party = TestSupport.getTransactionParty(role);
        assertThat(party.getPartyRole()).isEqualTo(role.toString());
        assertThat(party.getPartyINTTRACompanyId()).isNotNull();
        for (ContactType type : contactTypes) {
            party.addContact(buildContactWithPhoneFax(String.join("_", role.name(), type.name()), type));
        }
        return party;
    }
    
    private TransactionParty buildSingleNonCodedPartywithContact(PartyRole role, ContactType... contactTypes) {
        TransactionParty party = TestSupport.getNonCodedTransactionParty(role);
        assertThat(party.getPartyRole()).isEqualTo(role.toString());
        assertThat(party.getPartyINTTRACompanyId()).isNull();
        for (ContactType type : contactTypes) {
            party.addContact(buildContactWithPhoneFax(String.join("_", role.name(), type.name()), type));
        }
        return party;
    }
    
    private Contact buildContactWithPhoneFax(String name, ContactType type) {
        return Contact.builder()
            .contactType(type)
            .emails(Arrays.asList(name+"@e2open.com"))
            .phones(Arrays.asList("111-222-3333"))
            .faxes(Arrays.asList("444-555-6666"))
            .build();
    }
    
    private Contact buildContactWithEmptyStrings(String name, ContactType type) {
        return Contact.builder()
            .contactType(type)
            .emails(Arrays.asList(""))
            .phones(Arrays.asList(""))
            .faxes(Arrays.asList(""))
            .build();
    }
    
    
    @After
    public void cleanup(){
        
    }
    
    @FunctionalInterface
    interface TransactionPartyFunction{
        Stream<TransactionParty> accept();
    }
}