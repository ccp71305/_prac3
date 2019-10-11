package com.inttra.mercury.booking.carrierspotrates.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.SpotRateConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Singleton
@Slf4j
public class CarrierSpotRatesService {
    private SpotRateConfig spotRatesConfig;
    private NetworkParticipantService networkParticipantService;
    private MaerskApiClient maerskApiClient;

    @Inject
    public CarrierSpotRatesService(BookingConfig bookingConfig,
                                   NetworkParticipantService networkParticipantService,
                                   MaerskApiClient maerskApiClient) {
        this.spotRatesConfig = bookingConfig.getSpotRatesConfig();
        this.networkParticipantService = networkParticipantService;
        this.maerskApiClient = maerskApiClient;
    }

    public SpotRates getSpotRateOffersForInttraCompanyId(InttraPrincipal actor,
                                                         String inttraCompanyId,
                                                         String carrierScac,
                                                         String departureDate,
                                                         List<Container> containers,
                                                         String originUnloc,
                                                         String destinationUnloc) {

        // check if processing is enabled and required params are available
        if (spotRatesConfig.isSpotRatesEnabled()
                && inttraCompanyId != null
                && spotRatesConfig.getCarrierCompanyIds().size() > 0
                && spotRatesConfig.getCarrierCompanyIds().contains(inttraCompanyId)) {

            if (StringUtils.isBlank(carrierScac)) {
                Optional<NetworkParticipant> networkParticipant = this.networkParticipantService.getByInttraCompanyId(inttraCompanyId);
                if (networkParticipant.isPresent()) {
                    carrierScac = networkParticipant.get().getScacCode();
                } else {
                    log.warn("No Scac found for Inttra Company Id : " + inttraCompanyId);
                    return null;
                }
            }
            Audit audit = new Audit(actor);
            Map<String, String> carrierConfig = this.spotRatesConfig.getCarrierConfig().get(Integer.valueOf(inttraCompanyId));
            if (carrierConfig != null) {
               return callCarrierService(inttraCompanyId, carrierScac, departureDate, containers, originUnloc, destinationUnloc, audit, carrierConfig);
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
                                        Audit audit,
                                        Map<String, String> carrierConfig) {
        switch (scac.toUpperCase()) {
            case "MAEU":
            case "SAFM":
                return this.maerskApiClient.getSpotRates(inttraCompanyId, scac, departureDate, containers, originUnloc, destinationUnloc, audit, carrierConfig);
            default:
                throw new IllegalArgumentException("Carrier scac not found for Calling service : " + scac);
        }
    }


}
