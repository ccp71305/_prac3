package com.inttra.mercury.booking.inbound;

import com.google.gson.Gson;
import com.google.inject.Inject;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.elasticsearch.Bool;
import com.inttra.mercury.booking.elasticsearch.CompositeQuery;
import com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.elasticsearch.Query;
import com.inttra.mercury.booking.elasticsearch.QueryComponent;
import com.inttra.mercury.booking.elasticsearch.SimpleQueryString;
import com.inttra.mercury.booking.elasticsearch.Term;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.resources.SearchFilters;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
/**
 * This component encapsulates the necessary checks to enable NIB (non-inttra booking) processing in cloud 
 * These checks or safe guards include 
 * <li>checks the ssm parameter value for config attribute "nonInttraEnabled" is true</li>
 * <li>checks the resolved carrier party in the CPD message has the OptionalValidation rule name "standAloneBookingMigrated" turned on</li>
 * Finally it will check that the given CPD message is a true non-inttra booking and not an INTTRA split reconfirm 
 * An Inttra Split reconfirm could present itself without an Inttra Reference number 
 */
public class NonInttraBookingValidator {
    private static final String STAND_ALONE_BOOKING_MIGRATED = "standAloneBookingMigrated";
    private final BookingConfig config;
    private final OptionalValidationsService optionalValidationsService;
    private final PartyLocator partyLocator;
    private JestClient jestClient;

    @Inject
    public NonInttraBookingValidator(BookingConfig config,
                                     OptionalValidationsService optionalValidationsService,
                                     PartyLocator partyLocator,
                                     JestClient jestClient) {
        this.config = config;
        this.optionalValidationsService = optionalValidationsService;
        this.partyLocator = partyLocator;
        this.jestClient = jestClient;
    }

    private static Party getResolvedCarrierParty(Party carrier, PartyLocator partyLocator) {
        // resolve the carrier party 
        Party resolvedParty = partyLocator.resolveCarrier(carrier);
        if (resolvedParty == null || StringUtils.isBlank(resolvedParty.getPartyId())) {
            log.error("Carrier party could not be resolved.");
            throw new RuntimeException("Carrier party could not be resolved.");
        }
        return resolvedParty;
    }

    public boolean shouldProcessNonInttraBooking(ConfirmPendingMessage carrierRequest, List<IndexedBooking> indexedBookings) {
        // if the booking exists in legacy/core then do not process in cloud to prevent duplicate processing
        Party carrierParty = carrierRequest.getParty(PartyRole.Carrier);
        boolean coreBookingExists = coreBookingExists(indexedBookings);
        boolean isNonInttraEnabled = isNonInttraProcessingEnabled();
        boolean isCarrierEnabled = isCarrierEnabled(carrierParty);
        boolean result = !coreBookingExists && isNonInttraEnabled && isCarrierEnabled;
        return result;
    }

    public List<IndexedBooking> checkforCarrierIdAndCarrierReference(ConfirmPendingMessage carrierRequest) {
        Party carrierParty = carrierRequest.getParty(PartyRole.Carrier);
        Party carrierResolvedParty = getResolvedCarrierParty(carrierParty, partyLocator);
        String carrierReferenceNumber = carrierRequest.getCarrierReferenceNumber();
        List<IndexedBooking> indexedBookings = null;

        if (!StringUtils.isEmpty(carrierReferenceNumber)) {

            log.info("Search for an IndexedBooking in ES with carrier id = {} and carrier reference number (CBN) = {}", carrierResolvedParty.getPartyId(), carrierReferenceNumber);

            SearchResult result = doSearch(carrierResolvedParty.getPartyId(), carrierReferenceNumber);

            if (result != null && result.isSucceeded() && result.getTotal() > 0) {
                // we got a hit
                try {
                    indexedBookings = result.getSourceAsStringList()
                            .stream()
                            .map(el -> {
                                try {
                                    return JsonSupport.fromJson(el, IndexedBooking.class);
                                } catch (Exception ex) {
                                    throw new RuntimeException(ex);
                                }
                            }).collect(Collectors.toList());

                } catch (Exception ex) {
                    ex.printStackTrace();
                    log.error("Exception during Json translation to IndexedBooking after positive search ES search with Carrier Id and CBN");
                }
                return indexedBookings;
            }
        }
        return indexedBookings;
    }

    private SearchResult doSearch(String carrierId, String carrierReferenceNumber) {
        try {
            List<QueryComponent<?>> must = new ArrayList<QueryComponent<?>>();

            SearchFilters filters = SearchFilters.builder()
                .carrierId(Arrays.asList(carrierId))                
                .build();
            
            // create CompositeQuery with Bool term matching carrier id 
            must.add(new CompositeQuery(new Bool(
                null,
                filters.getCarrierId()
                    .stream()
                    .map(y -> new Term<String>("carrierId", y))
                    .collect(Collectors.toList()),
                null)));
            
            // create SimpleQueryString with carrier reference number 
            SimpleQueryString simpleQS = new SimpleQueryString(carrierReferenceNumber, ElasticsearchSupport.SIMPLE_SEARCH_FIELDS);
            must.add(simpleQS);

            Query q;
            int from = ElasticsearchSupport.DEFAULT_FROM;

            int size = ElasticsearchSupport.DEFAULT_SIZE;

            q = ElasticsearchSupport.booleanQuery(
                    from,
                    size,
                    must.toArray(new QueryComponent<?>[must.size()]));

            String request = JsonSupport.toJson(q);
            log.info("OCBN search request to elastic ="+request);

            Search.Builder searchBuilder = new Search.Builder(request)
                .addIndex(ElasticsearchSupport.INDEX_NAME)
                .addType(ElasticsearchSupport.BOOKING_MAPPING_NAME);
            return jestClient.execute(searchBuilder.build());
        } catch (Exception e) {
            log.error("Elastic search for carrier id " + carrierId + " and carrier reference number " + carrierReferenceNumber + " failed " + e.getMessage());
            String str = "elastic search failed: ";
            SearchResult ret = new SearchResult((new Gson()));
            ret.setSucceeded(false);
            ret.setResponseCode(500);
            ret.setErrorMessage(str + ": " + e.toString());
            return ret;
        }
    }

    private boolean isCarrierEnabled(Party carrier) {
        Party resolvedParty = getResolvedCarrierParty(carrier, partyLocator);

        List<OptionalValidation> carrierOVs = this.optionalValidationsService.getOptionalValidations(resolvedParty.getPartyId());
        Optional<OptionalValidation> optionalValidation = Optional.empty();
        if (carrierOVs != null && carrierOVs.size() > 0) {
            optionalValidation = carrierOVs
                .stream()
                .filter(ov -> ov.getRuleName().equalsIgnoreCase(STAND_ALONE_BOOKING_MIGRATED))
                .findFirst();
        }
        log.info("OV rule 'standAloneBookingMigrated' for carrier id "+resolvedParty.getPartyId() 
            +" , is "+(optionalValidation.isPresent() ? "enabled" : "not enabled"));
        return optionalValidation.isPresent();

    }

    private boolean isNonInttraProcessingEnabled() {
        if (config != null) {
            log.info("nonInttraEnabled flag is set to "+config.getNonInttraEnabled());
            return Boolean.valueOf(config.getNonInttraEnabled());
        } else {
            log.info("Please configure a valid choice for non-Inttra processing.");
            return false;
        }
    }

    private boolean coreBookingExists(List<IndexedBooking> indexedBookings) {
        // check if there is a CORE booking with the carrier id and carrier reference number 
        if (indexedBookings == null || indexedBookings.isEmpty()) {
            return false;
        } else {
            boolean coreBookingFound = indexedBookings.stream()
                    .anyMatch(ib -> ib.isCoreBooking());
            if (coreBookingFound) log.info("A corebooking was found matching the carrier id and CBN.");

            return coreBookingFound;
        }
    }
}
