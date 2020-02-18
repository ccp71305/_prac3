package com.inttra.mercury.booking.carrierspotrates.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesDao;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesToInttraRefDao;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Price;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SaveSpotRateRef;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.ScheduleRate;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.SpotRateCarrierConfig;
import com.inttra.mercury.booking.config.SpotRateConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.preferences.SpotRatePreference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Singleton
@Slf4j
public class CarrierSpotRatesService {
    private SpotRateConfig spotRatesConfig;
    private NetworkParticipantService networkParticipantService;
    private MaerskApiClient maerskApiClient;
    private SpotRatesToInttraRefDao spotRatesToInttraRefDao;
    private SpotRatesDao spotRatesDao;
    private SpotRatePreference spotRatePreference;

    @Inject
    public CarrierSpotRatesService(BookingConfig bookingConfig,
                                   NetworkParticipantService networkParticipantService,
                                   MaerskApiClient maerskApiClient,
                                   SpotRatesToInttraRefDao spotRatesToInttraRefDao,
                                   SpotRatesDao spotRatesDao,
                                   SpotRatePreference spotRatePreference) {
        this.spotRatesConfig = bookingConfig.getSpotRatesConfig();
        this.networkParticipantService = networkParticipantService;
        this.maerskApiClient = maerskApiClient;
        this.spotRatesToInttraRefDao = spotRatesToInttraRefDao;
        this.spotRatesDao = spotRatesDao;
        this.spotRatePreference = spotRatePreference;
    }

    public SpotRates getOffers(InttraPrincipal actor,
                                       String inttraCompanyId,
                                       String carrierScac,
                                       String departureDate,
                                       List<Container> containers,
                                       String originUnloc,
                                       String destinationUnloc) {
        if (StringUtils.isBlank(carrierScac)) {
            Optional<NetworkParticipant> networkParticipant = this.networkParticipantService.getByInttraCompanyId(inttraCompanyId);
            if (networkParticipant.isPresent()) {
                carrierScac = networkParticipant.get().getScacCode();
            } else {
                log.error("No Scac found for Inttra Company Id : " + inttraCompanyId);
                return null;
            }
        }

        // check if processing is enabled and required params are available
        if (isSpotRate(inttraCompanyId, String.valueOf(actor.getCompanyId()), carrierScac)) {
            Audit audit = new Audit(actor);
            String integration = this.spotRatesConfig.getCarrierScacWithIntegration().get(carrierScac);
            SpotRateCarrierConfig carrierConfig = this.spotRatesConfig.getIntegrationConfig().get(integration);

            String preferredLanguage = StringUtils.EMPTY;
            if (actor instanceof User) {
                preferredLanguage = StringUtils.defaultIfBlank(((User) actor).getPreferredLanguage(), StringUtils.EMPTY);
            }
            
            return callCarrierService(inttraCompanyId, carrierScac, carrierConfig, integration, departureDate, containers,
                    originUnloc, destinationUnloc, preferredLanguage, audit);
          
        }
        // this carrier doesn't offer any spot rates.
        return null;
    }

    private SpotRates callCarrierService(String inttraCompanyId,
                                         String scac,
                                         SpotRateCarrierConfig carrierConfig,
                                         String integration,
                                         String departureDate,
                                         List<Container> containers,
                                         String originUnloc,
                                         String destinationUnloc,
                                         String preferredLanguage,
                                         Audit audit) {

        if (StringUtils.isNotBlank(integration)) {
            switch (integration) {
                case "MAERSK":
                    return this.maerskApiClient.getSpotRates(inttraCompanyId, scac, carrierConfig, departureDate, 
                            containers, originUnloc, destinationUnloc, preferredLanguage, audit);
                default:
                    log.error("Spot Rate: No API found for integration: " + integration);
            }
        } else {
            log.error("Spot Rate: No integration provided for Carrier InttraCompanyID: " + inttraCompanyId);
        }
        return null;
    }

    public boolean saveSpotRateLinkToInttraReference(Audit audit,
                                                     SaveSpotRateRef spotRateRef) {
        try {
            List<SpotRatesDetail> spotRatesDetails = this.spotRatesDao.findBySpotRateId(spotRateRef.getSpotRateId());
            if (spotRatesDetails != null && spotRatesDetails.size() > 0) {
                this.spotRatesToInttraRefDao.saveSpotRatesToInttraRef(spotRateRef.getInttraReference(), audit, spotRateRef.getSpotRateId(), spotRatesDetails.get(0).getCarrierId(), spotRateRef.getPriceId());
                log.info("Spot Rate Booking successfully submitted with Spot Rate ID:"
                        + spotRateRef.getSpotRateId()
                        + " Price ID: " + spotRateRef.getPriceId()
                        + " Inttra Reference: " + spotRateRef.getInttraReference()
                        + " Booker ID: " + audit.getCreatedById());
                return true;
            }

        } catch (Exception ex) {
            log.error("Error Saving Spot rate to Inttra ref : " + spotRateRef.getInttraReference(), ex);
        }
        return false;
    }

    public SpotRates isSpotRateBooking(String inttraReference) {
        try {
            List<SpotRatesToInttraRefDetail> spotRatesToInttraRefDetails = this.spotRatesToInttraRefDao.findByInttraReference(inttraReference);
            if (spotRatesToInttraRefDetails != null && spotRatesToInttraRefDetails.size() > 0) {
                List<SpotRatesDetail> spotRatesDetails = this.spotRatesDao.findBySpotRateId(spotRatesToInttraRefDetails.get(0).getSpotRateId());
                if (spotRatesDetails != null && spotRatesDetails.size() > 0) {
                    SpotRates spotRates = spotRatesDetails.get(0).getSpotRates();

                    for (ScheduleRate scheduleRate : spotRates.getScheduleRates()) {
                        for (Price price : scheduleRate.getPrices()) {
                            if (price.getPriceId().equalsIgnoreCase(spotRatesToInttraRefDetails.get(0).getPriceId())) {
                                spotRates.setScheduleRates(Collections.singletonList(ScheduleRate
                                        .builder()
                                        .schedule(scheduleRate.getSchedule())
                                        .prices(Collections.singletonList(price))
                                        .build()));
                                return spotRates;
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Error in finding Spot Rates for Inttra Ref : " + inttraReference, ex);
        }
        return null;
    }

    private boolean isSpotRate(String carrierId, String bookerId, String carrierScac) {
        try {
            return spotRatesConfig.isSpotRatesEnabled()
                    && carrierId != null
                    && spotRatesConfig.getCarrierScacWithIntegration().size() > 0
                    && spotRatesConfig.getCarrierScacWithIntegration().containsKey(carrierScac)
                    && spotRatePreference.isSpotRateBookingAllowed(carrierId, bookerId);
        } catch (Exception ex) {
            log.error("Error in checking, whether spot rates is enabled or not for Carrier Id :" + carrierId + "\n Booker Id :" + bookerId, ex);
            return false;
        }
    }
}
