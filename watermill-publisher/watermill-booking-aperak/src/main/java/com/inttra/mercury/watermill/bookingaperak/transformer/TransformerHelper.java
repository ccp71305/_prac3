package com.inttra.mercury.watermill.bookingaperak.transformer;

import com.e2open.watermill.proto.logistics.Country;
import com.e2open.watermill.proto.logistics.LocationIdentifierType;
import com.e2open.watermill.proto.logistics.PartyDetails;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.watermill.bookingaperak.type.ChargeTypeMap;
import com.inttra.mercury.watermill.bookingaperak.type.ContactTypeMap;
import com.inttra.mercury.watermill.bookingaperak.type.CountryCodeTypeMap;
import com.inttra.mercury.watermill.bookingaperak.type.PaymentTermTypeMap;
import com.inttra.mercury.watermill.bookingaperak.type.TransactionLocationTypeMap;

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

        if (party.getAddress() != null) {
            Address address = party.getAddress();
            PartyDetails.Address.Builder addressBuilder = PartyDetails.Address.newBuilder();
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

            if(party.getCharges()!=null){
                for(Charge charge: party.getCharges()){
                    builder.addCharges(transformCharge(charge));
                }
            }
        }

        if (party.getContacts() != null) {
            for (Contact contact : party.getContacts()) {
                builder.addContacts(TransformerHelper.buildContactBuilder(contact));
            }
        }
        return builder.build();
    }

    private static com.e2open.watermill.proto.logistics.Charge transformCharge(Charge charge) {
        com.e2open.watermill.proto.logistics.Charge.Builder chargeBuilder =  com.e2open.watermill.proto.logistics.Charge.newBuilder();
        if(charge.getChargeType()!=null){
            chargeBuilder.setChargeType(ChargeTypeMap.resolve(charge.getChargeType()));
        }
        if(charge.getPaymentTerm()!=null){
            chargeBuilder.setPaymentTerm(PaymentTermTypeMap.resolve(charge.getPaymentTerm()));
        }
        if(charge.getChargeLocation()!=null){
            chargeBuilder.setChargeLocation(transformLocation(charge.getChargeLocation()));
            if(charge.getChargeLocation().getLocationType()!=null){
                chargeBuilder.setChargeLocationType(TransactionLocationTypeMap.resolve(charge.getChargeLocation().getLocationType()));

            }
        }

        return chargeBuilder.build();
    }

    public static com.e2open.watermill.proto.logistics.Contact buildContactBuilder(Contact contact) {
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

    public static com.e2open.watermill.proto.logistics.LocationDetails transformLocation(Location location) {
        com.e2open.watermill.proto.logistics.LocationDetails.Builder locationDetailsBuilder =
                com.e2open.watermill.proto.logistics.LocationDetails.newBuilder();
        if (location.getIdentifierValue() != null) {
            locationDetailsBuilder.setIdentifierValue(location.getIdentifierValue());
            locationDetailsBuilder.setIdentifierType(LocationIdentifierType.LOCATION_IDENTIFIER_TYPE_UNLOC);
        }
        if (location.getCity() != null) {
            locationDetailsBuilder.setCity(location.getCity());
        }
        if (location.getSubdivision() != null) {
            locationDetailsBuilder.setSubDivision(location.getSubdivision());
        }
        if (location.getCountry() != null) {
            Country.Builder countryBuilder = Country.newBuilder();
            if(location.getCountry().getCountryName() != null) {
                countryBuilder.setCountryName(location.getCountry().getCountryName());
            }
            if(location.getCountry().getCountryCodeValue() != null) {
                countryBuilder.setCodeValue(location.getCountry().getCountryCodeValue());
            }
            if(location.getCountry().getCountryCodeType() != null) {
                countryBuilder.setCodeType(CountryCodeTypeMap.resolve(location.getCountry().getCountryCodeType()));
            }
            Country country = countryBuilder.build();
            locationDetailsBuilder.setCountry(country);
        }
        if (location.getLocationSystemLiteral() != null) {
            locationDetailsBuilder.setLocationSystemLiteral(location.getLocationSystemLiteral());
        }
        return locationDetailsBuilder.build();
    }
}
