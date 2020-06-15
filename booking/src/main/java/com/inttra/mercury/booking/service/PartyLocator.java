package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;

/** Logic for deriving carrier identity from booking inputs. */
public class PartyLocator {

  public static final String INTTRA_ID = "1000";
  private NetworkParticipantService networkParticipantService;
  private ParticipantsAliasService aliasService;

  @Inject
  public PartyLocator(NetworkParticipantService participantService, ParticipantsAliasService aliasService) {
    this.networkParticipantService = participantService;
    this.aliasService = aliasService;
  }

  // TODO : temp method to expose networkParticipant, removed after migration.
  public Optional<NetworkParticipant> findNetworkParticipant(String inttraCompanyId) {
    return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
  }

  public TransactionParty resolveParty(Party party, String ownerId) {
    if (party == null) {
      return null;
    }

    if (StringUtils.isNotBlank(party.getPartyId())) {
      return resolveInttraCompanyId(party.calcPartyRole(), party.getPartyId());
    } else if (StringUtils.isNotBlank(party.getPartyAlias())) { // added if missed condition.
      if (party.calcPartyRole() == Carrier) {
        TransactionParty resolvedParty = resolveCarrierScac(party.getPartyAlias());
        if (resolvedParty == null) {
          resolvedParty = resolveAlias(Carrier, party.getPartyAlias(), ownerId, null);
        }
        return resolvedParty;
      } else {
        return resolveAlias(party.calcPartyRole(), party.getPartyAlias(), ownerId, null);
      }
    }
    return null;
  }

  public TransactionParty resolveParty(Party party, String ownerId, Booking booking) {
    if (party == null) {
      return null;
    }

    if (StringUtils.isNotBlank(party.getPartyId())) {
      return resolveInttraCompanyId(party.calcPartyRole(), party.getPartyId());
    } else if (StringUtils.isNotBlank(party.getPartyAlias())) { // added if missed condition.
      if (party.calcPartyRole() == Carrier) {
        TransactionParty resolvedParty = resolveCarrierScac(party.getPartyAlias());
        if (resolvedParty == null) {
          resolvedParty = resolveAlias(Carrier, party.getPartyAlias(), ownerId, booking);
        }
        return resolvedParty;
      } else {
        return resolveAlias(party.calcPartyRole(), party.getPartyAlias(), ownerId, booking);
      }
    }
    return null;
  }

  // if party inttra company id is present, validate if the id is valid inttra company id or not
  public TransactionParty resolveInttraCompanyId(PartyRole partyRole, String inttraCompanyId) {
    final Optional<NetworkParticipant> networkParticipantOptional = networkParticipantService.getByInttraCompanyId(inttraCompanyId);
    return networkParticipantOptional
        .map(networkParticipant ->
            TransactionParty.builder()
            .partyRole(partyRole.toString())
            .partyINTTRACompanyId(networkParticipant.getInttraCompanyId())
            .partyName1(networkParticipant.getName1())
            .partyName2(networkParticipant.getName2())
            .partyScac(networkParticipant.getScacCode())
            .address(getFirstAddressFromNetwork(networkParticipant))
            .contacts(getContactFromNetwork(networkParticipant))
            .build())
        .orElse(TransactionParty.builder().partyRole(partyRole.toString()).build());
  }

  private List<Contact> getContactFromNetwork(NetworkParticipant networkParticipant){
    if(networkParticipant.getContact() != null) {
      return Collections.singletonList(Contact.builder()
              .emails(Collections.singletonList(networkParticipant.getContact().getEmailAddress()))
              .phones(Collections.singletonList(networkParticipant.getContact().getPrimaryPhone()))
              .faxes(Collections.singletonList(networkParticipant.getContact().getFax()))
              .name(getContactName(networkParticipant.getContact().getFirstName(), networkParticipant.getContact().getSurname()))
              .contactType(ContactType.InformationContact)
              .build());
    }
    return Collections.emptyList();
  }

  private String getContactName(String firstName, String surName){
    return (StringUtils.isNotBlank(firstName) ? firstName : "") + " " + (StringUtils.isNotBlank(surName) ? surName : "");
  }

  // resolve carrier by scac if alias is provided
  private TransactionParty resolveCarrierScac(String scac) {
    final Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByScacCode(scac);

    return networkParticipant.map(x -> TransactionParty.builder()
    		  .partyRole(Carrier.toString())
    		  .partyINTTRACompanyId(x.getInttraCompanyId())
    		  .partyName1(x.getName1())
              .partyName2(x.getName2())
    		  .partyScac(x.getScacCode())
              .address(getFirstAddressFromNetwork(x))
    		  .build())
    .orElse(null);
  }

  // if party alias is present, resolve the alias to valid inttra company ID
  private TransactionParty resolveAlias(PartyRole partyRole, String alias, String ownerId, Booking booking) {
    //Need to revisit this, returning an empty party to capture missing PartyRole for later validations makes this an
    //implicit contract bound to cause bugs.
    final TransactionParty emptyParty = TransactionParty.builder().partyRole(partyRole.toString()).build();
    final Optional<NetworkParticipant> networkParticipant = networkParticipantService
            .getByInttraCompanyId(ownerId);

    Optional<List<Alias>> aliases = networkParticipant
                    .map(aliasOwner -> aliasService.getByAliasName(alias, aliasOwner.getId())
                    .orElse(null));

    if(!aliases.isPresent() || aliases.get().size() == 0){
      return emptyParty;
    }

    if(aliases.get().size() == 1) {
      return getTransactionPartyByParticipantId(aliases.get().get(0).getRefId(), partyRole);
    } else {
      TransactionParty latestCustomerResolvedParty = getLatestCustomerResolvedParty(booking, partyRole);
      if(latestCustomerResolvedParty == null) {
        return aliases.get()
                .stream()
                .filter(Alias::isDefaultCompany)
                .map(x -> getTransactionPartyByParticipantId(x.getRefId(), partyRole))
                .findFirst()
                .orElse(emptyParty);
      } else {
        return latestCustomerResolvedParty;
      }
    }
  }

  private TransactionParty getTransactionPartyByParticipantId(int id, PartyRole partyRole) {
    final TransactionParty emptyParty = TransactionParty.builder().partyRole(partyRole.toString()).build();
    return networkParticipantService.getByNetworkParticipantId(id).map(x -> TransactionParty.builder()
            .partyRole(partyRole.toString())
            .partyINTTRACompanyId(x.getInttraCompanyId())
            .partyName1(x.getName1())
            .partyName2(x.getName2())
            .partyScac(x.getScacCode())
            .address(getFirstAddressFromNetwork(x))
            .build())
            .orElse(emptyParty);
  }

  private Address getFirstAddressFromNetwork(NetworkParticipant networkParticipant) {
      if(networkParticipant != null && networkParticipant.getAddress() != null) {
        return networkParticipant.getAddress().stream().filter(Objects::nonNull)
            .findFirst().map(nwAddress -> Address.builder().city(nwAddress.getCity()).postalCode(nwAddress.getPostalCode())
            .state(nwAddress.getSubdivision()).unstructuredAddress01(nwAddress.getStreet1()).unstructuredAddress02(nwAddress.getStreet2())
            .unstructuredAddress03(nwAddress.getStreet3())            
            .country(Country.builder().countryName(nwAddress.getCountry()).build()).build()).orElse(null);
      }
      return null;
  }

  private TransactionParty getLatestCustomerResolvedParty(Booking booking, PartyRole partyRole) {
    if(booking != null) {
      BookingDetail latestCustomerBookingDetail = booking.getLatestCustomerBookingDetail();

      if (latestCustomerBookingDetail != null) {
        return getLatestCustomerResolvedParty(latestCustomerBookingDetail.getEnrichedAttributes().getTransactionPartyList(), partyRole);
      }
    }
    return  null;
  }

  private TransactionParty getLatestCustomerResolvedParty(List<TransactionParty> latestCustomerResolvedParties, PartyRole partyRole) {
    if(latestCustomerResolvedParties != null ) {
      return latestCustomerResolvedParties.stream()
              .filter(p -> p.calcPartyRole() != null && p.calcPartyRole().equals(partyRole))
              .findFirst()
              .orElse(null);
    }
    return null;
  }
}
