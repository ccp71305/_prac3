package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.Country;
import com.e2open.watermill.proto.logistics.PartyDetails;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.watermill.booking.type.ContactTypeMap;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.stream.Collectors;

public class TransformerHelper {
    public static PartyDetails buildPartyDetails(TransactionParty party) {
        PartyDetails.Builder builder = PartyDetails.newBuilder();
        if (party.getPartyId() != null) {
            builder.setPartyCompanyId(party.getPartyId());
        }

        if (party.getPartyName() != null) {
            builder.setPartyName(party.getPartyName());
        }

        if (party.getPartyName1() != null) {
            builder.setPartyName1(party.getPartyName1());
        }

        if (party.getPartyName2() != null) {
            builder.setPartyName2(party.getPartyName2());
        }

        if (party.getPartyScac() != null) {
            builder.setPartyScac(party.getPartyScac());
        }

        if (party.getPassThroughCode() != null) {
            builder.setPassThroughCode(party.getPassThroughCode());
        }
        if(party.getDunsNumber() !=null){
            builder.setDunsNumber(party.getDunsNumber());
        }

        if (party.getAddress() != null) {
            Address address = party.getAddress();
            PartyDetails.Address.Builder addressBuilder = com.e2open.watermill.proto.logistics.PartyDetails.Address.newBuilder();
            if (address.getUnstructuredAddress01() != null) {
                addressBuilder.setUnstructuredAddress01(address.getUnstructuredAddress01());
            }
            if (address.getUnstructuredAddress02() != null) {
                addressBuilder.setUnstructuredAddress02(address.getUnstructuredAddress02());
            }
            if (address.getUnstructuredAddress03() != null) {
                addressBuilder.setUnstructuredAddress03(address.getUnstructuredAddress03());
            }
            if (address.getUnstructuredAddress04() != null) {
                addressBuilder.setUnstructuredAddress04(address.getUnstructuredAddress04());
            }
            if (address.getStreet01() != null) {
                addressBuilder.setStreet01(address.getStreet01());
            }
            if (address.getStreet02() != null) {
                addressBuilder.setStreet02(address.getStreet02());
            }
            if (address.getCity() != null) {
                addressBuilder.setCity(address.getCity());
            }
            if (address.getCountry() != null) {
                Country.Builder countryBuilder = Country.newBuilder();
                if (address.getCountry().getCountryCodeValue() != null)
                    countryBuilder.setCodeValue(address.getCountry().getCountryCodeValue());
                if (address.getCountry().getCountryName() != null)
                    countryBuilder.setCountryName(address.getCountry().getCountryName());

                addressBuilder.setCountry(countryBuilder.build());
            }
            if (address.getPostalCode() != null) {
                addressBuilder.setPostalCode(address.getPostalCode());
            }
            if (address.getState() != null) {
                addressBuilder.setState(address.getState());
            }
            builder.setAddress(addressBuilder.build());
        }

        if (party.getContacts() != null) {
            for (Contact contact : party.getContacts()) {
                builder.addContacts(TransformerHelper.buildContactBuilder(contact));
            }
        }
        return builder.build();
    }

    public static com.e2open.watermill.proto.logistics.Contact buildContactBuilder(com.inttra.mercury.booking.model.Common.Artifacts.Contact contact) {
        com.e2open.watermill.proto.logistics.Contact.Builder protoContactBuilder = com.e2open.watermill.proto.logistics.Contact.newBuilder();
        if (contact.getName() != null)
            protoContactBuilder.setName(contact.getName());
        if (contact.getContactType() != null)
            protoContactBuilder.setContactType(ContactTypeMap.resolve(contact.getContactType()));
        if (contact.getEmails() != null)
            protoContactBuilder.addAllEmails(contact.getEmails().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        if (contact.getFaxes() != null)
            protoContactBuilder.addAllFaxes(contact.getFaxes().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        if (contact.getPhones() != null)
            protoContactBuilder.addAllPhones(contact.getPhones().stream().filter(Objects::nonNull).collect(Collectors.toList()));
        return protoContactBuilder.build();
    }

    public static com.e2open.watermill.proto.common.LocalDateTime buildDateTime(LocalDateTime date) {
        return
                com.e2open.watermill.proto.common.LocalDateTime.newBuilder()
                        .setDay(date.getDayOfMonth())
                        .setMonth(date.getMonthValue())
                        .setYear(date.getYear())
                        .setHour(date.getHour())
                        .setMinute(date.getMinute())
                        .setSecond(date.getSecond())
                        .build();
    }
}
