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

    public Party getParty(Party carrier, Party booker) {
        if (carrier == null) {
            return null;
        }

        if (!isNullOrEmpty(carrier.getPartyId())) {
            NetworkParticipant carrierNetworkNetworkParticpantFromId =
                platformService.resolveInttraId(carrier.getPartyId());
            if (carrierNetworkNetworkParticpantFromId != null) {
                return new SimpleParty(
                    PartyRole.Carrier,
                    carrierNetworkNetworkParticpantFromId.getInttraCompanyId(),
                    carrierNetworkNetworkParticpantFromId.getName());
            } else {
                throw new IllegalArgumentException(
                    String.format("Invalid carrierId: %s", carrier.getPartyId()));
            }
        } else if (!isNullOrEmpty(carrier.getPartyAlias())) {
            NetworkParticipant carrierNetworkParticipantFromScac =
                platformService.resolveScac(carrier.getPartyAlias());
            if (carrierNetworkParticipantFromScac != null) {
                return new SimpleParty(
                    PartyRole.Carrier,
                    carrierNetworkParticipantFromScac.getInttraCompanyId(),
                    carrierNetworkParticipantFromScac.getName());
            } else {
                if (booker == null) {
                    throw new IllegalArgumentException(
                        String.format(
                            "Alias owned not resolved\found hence carrier resolution failed for:  %s",
                            carrier.getPartyAlias()));
                }

                NetworkParticipant carrierNetworkParticipantFromAlias =
                    platformService.resolvePartyAlias(booker.getPartyId(), carrier.getPartyAlias());
                if (carrierNetworkParticipantFromAlias != null) {
                    return new SimpleParty(
                        PartyRole.Carrier,
                        carrierNetworkParticipantFromAlias.getInttraCompanyId(),
                        carrierNetworkParticipantFromAlias.getName());
                } else {
                    throw new IllegalArgumentException(
                        String.format("Can't resolve carrier from partyAlias %s", carrier.getPartyAlias()));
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
