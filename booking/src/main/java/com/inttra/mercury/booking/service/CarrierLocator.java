package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import javax.inject.Inject;

/** Logic for deriving carrier identity from booking inputs. */
public class CarrierLocator implements PartyLocator {

    private PlatformService platformService;

    @Inject
    public CarrierLocator(PlatformService platformService) {
        this.platformService = platformService;
    }

    @Override
    public Party getParty(Contract input) {
        BookerLocator bookerLocator = new BookerLocator(this.platformService);
        Party booker = bookerLocator.getParty(input);
        return getParty(input.getCarrier(), booker);
    }

    public Party getParty(Party party, Party booker) {
        if (party == null) {
            return null;
        }

        if (!isNullOrEmpty(party.getPartyId())) {
            NetworkParticipant partyNetworkNetworkParticpantFromId =
                platformService.resolveInttraId(party.getPartyId());
            if (partyNetworkNetworkParticpantFromId != null) {
                return new SimpleParty(
                        party.getPartyRole(),
                    partyNetworkNetworkParticpantFromId.getInttraCompanyId(),
                    partyNetworkNetworkParticpantFromId.getName());
            } else {
                throw new IllegalArgumentException(
                    String.format(party.getPartyRole() + " identifier '%s' is an invalid INTTRA Company ID.", party.getPartyId()));
            }
        } else if (!isNullOrEmpty(party.getPartyAlias())) {
            NetworkParticipant carrierNetworkParticipantFromScac =
                platformService.resolveScac(party.getPartyAlias());
            if (carrierNetworkParticipantFromScac != null) {
                return new SimpleParty(
                    PartyRole.Carrier,
                    carrierNetworkParticipantFromScac.getInttraCompanyId(),
                    carrierNetworkParticipantFromScac.getName());
            } else {
                if (booker == null) {
                    throw new IllegalArgumentException(
                        String.format(
                            "Carrier identifier '%s' is invalid. It must be a valid SCAC or a valid Partner Alias configured in INTTRA.",
                            party.getPartyAlias()));
                }

                NetworkParticipant partyNetworkParticipantFromAlias =
                    platformService.resolvePartyAlias(booker.getPartyId(), party.getPartyAlias());
                if (partyNetworkParticipantFromAlias != null) {
                    return new SimpleParty(
                        party.getPartyRole(),
                        partyNetworkParticipantFromAlias.getInttraCompanyId(),
                        partyNetworkParticipantFromAlias.getName());
                } else {
                    throw new IllegalArgumentException(
                        String.format(party.getPartyRole() + " identifier '%s' is invalid. It must be a valid Partner Alias configured in INTTRA."
                                , party.getPartyAlias()));
                }
            }
        }
        return null;
    }

    private Boolean isNullOrEmpty(String value) {
        if (value == null || value.isEmpty()) {
            return true;
        } else {
            return false;
        }
    }
}
