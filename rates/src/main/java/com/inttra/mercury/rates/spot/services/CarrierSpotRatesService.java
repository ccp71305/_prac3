package com.inttra.mercury.rates.spot.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.config.RatesConfig;
import com.inttra.mercury.rates.config.SpotRateConfig;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskApiClient;
import com.inttra.mercury.rates.spot.dao.SpotRatesDao;
import com.inttra.mercury.rates.spot.model.Audit;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class CarrierSpotRatesService {
    private SpotRateConfig spotRatesConfig;
    private NetworkParticipantClient networkParticipantService;
    private MaerskApiClient maerskApiClient;
    private SpotRatesDao spotRatesDao;

    @Inject
    public CarrierSpotRatesService(RatesConfig ratesConfig,
                                   NetworkParticipantClient networkParticipantService,
                                   MaerskApiClient maerskApiClient,
                                   SpotRatesDao spotRatesDao) {
        this.spotRatesConfig = ratesConfig.getSpotRateConfig();
        this.networkParticipantService = networkParticipantService;
        this.maerskApiClient = maerskApiClient;
        this.spotRatesDao = spotRatesDao;
    }

    public SpotRates getSpotRateOffersByScac(InttraPrincipal actor,
                                             String carrierScac,
                                             String departureDate,
                                             List<Container> containers,
                                             String originUnloc,
                                             String destinationUnloc) {
      Audit audit = new Audit(actor);
      Map<String, String> carrierConfig = this.spotRatesConfig.getCarrierConfig().get(carrierScac);
      if (carrierConfig == null) {
          log.error("Carrier Config not found for SCAC Code : {}", carrierScac);
          return null;
      }
      return callCarrierService(carrierScac, carrierConfig, departureDate, containers, originUnloc, destinationUnloc, audit);
    }

    //TODO remove hard coded values and use injection to get external api
    private SpotRates callCarrierService(String scac,
                                         Map<String, String> carrierConfig,
                                         String departureDate,
                                         List<Container> containers,
                                         String originUnloc,
                                         String destinationUnloc,
                                         Audit audit) {
        switch (scac.toUpperCase()) {
            case "MAEU":
            case "SAFM":
                return this.maerskApiClient.getSpotRates(scac, carrierConfig, departureDate, containers, originUnloc, destinationUnloc, audit);
            default:
                throw new IllegalArgumentException("Carrier scac not found for Calling service : " + scac);
        }
    }

}
