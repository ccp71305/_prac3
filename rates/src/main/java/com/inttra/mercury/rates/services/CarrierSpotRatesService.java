package com.inttra.mercury.rates.services;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.config.RatesConfig;
import com.inttra.mercury.rates.config.SpotRateConfig;
import com.inttra.mercury.rates.spot.model.canonical.SaveSpotRateRef;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.dynamodb.Audit;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Singleton
@Slf4j
public class CarrierSpotRatesService {
    private SpotRateConfig spotRatesConfig;
    private NetworkParticipantClient networkParticipantService;
    private MaerskApiClient maerskApiClient;
    private SpotRatesToInttraRefDao spotRatesToInttraRefDao;
    private SpotRatesDao spotRatesDao;
    private SpotRatePreference spotRatePreference;

    @Inject
    public CarrierSpotRatesService(RatesConfig ratesConfig,
                                   NetworkParticipantClient networkParticipantService,
                                   MaerskApiClient maerskApiClient,
                                   SpotRatesToInttraRefDao spotRatesToInttraRefDao,
                                   SpotRatesDao spotRatesDao,
                                   SpotRatePreference spotRatePreference) {
        this.spotRatesConfig = ratesConfig.getSpotRatesConfig();
        this.networkParticipantService = networkParticipantService;
        this.maerskApiClient = maerskApiClient;
        this.spotRatesToInttraRefDao = spotRatesToInttraRefDao;
        this.spotRatesDao = spotRatesDao;
        this.spotRatePreference = spotRatePreference;
    }

    public SpotRates getSpotRateOffersForInttraCompanyId(InttraPrincipal actor,
                                                         String inttraCompanyId,
                                                         String carrierScac,
                                                         String departureDate,
                                                         List<Container> containers,
                                                         String originUnloc,
                                                         String destinationUnloc) {

        // check if processing is enabled and required params are available
        if (isSpotRate(inttraCompanyId, String.valueOf(actor.getCompanyId()))) {
            if (Strings.isNullOrEmpty(carrierScac)) {
                Optional<NetworkParticipant> networkParticipant = this.networkParticipantService.getParticipantByInttraCompanyId(inttraCompanyId);
                if (networkParticipant.isPresent()) {
                    carrierScac = networkParticipant.get().getScacCode();
                } else {
                    log.error("No Scac found for Inttra Company Id : " + inttraCompanyId);
                    return null;
                }
            }
            Audit audit = new Audit(actor);
            Map<String, String> carrierConfig = this.spotRatesConfig.getCarrierConfig().get(Integer.valueOf(inttraCompanyId));
            if (carrierConfig != null) {
               return callCarrierService(inttraCompanyId, carrierScac, departureDate, containers, originUnloc, destinationUnloc, audit);
            } else {
                log.error("Carrier Config not found for inttraCompanyId :" + inttraCompanyId);
            }
        }
        // this carrier doesn't offer any spot rates.
        return null;
    }

    private SpotRates callCarrierService(String inttraCompanyId,
                                         String scac,
                                         String departureDate,
                                         List<Container> containers,
                                         String originUnloc,
                                         String destinationUnloc,
                                         Audit audit) {
        switch (scac.toUpperCase()) {
            case "MAEU":
            case "SAFM":
                return this.maerskApiClient.getSpotRates(inttraCompanyId, scac, departureDate, containers, originUnloc, destinationUnloc, audit);
            default:
                throw new IllegalArgumentException("Carrier scac not found for Calling service : " + scac);
        }
    }

    private boolean isSpotRate(String carrierId, String bookerId) {
        try {
            return spotRatesConfig.isSpotRatesEnabled()
                    && carrierId != null
                    && spotRatesConfig.getCarrierCompanyIds().size() > 0
                    && spotRatesConfig.getCarrierCompanyIds().contains(carrierId)
                    && spotRatePreference.isSpotRateBookingAllowed(carrierId, bookerId);
        } catch (Exception ex) {
            log.error("Error in checking, whether spot rates is enabled or not for Carrier Id :" + carrierId + "\n Booker Id :" + bookerId, ex);
            return false;
        }
    }
}
