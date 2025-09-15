package com.inttra.mercury.oceanschedules.client.networkservices.participant;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierDataField;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierNetworkFunctionCode;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.SchedulesProStagingDao;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.TermsAggregation;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * this class calls and manages carrier data retrieved from Participant Service
 */
@Singleton
@Slf4j
public class NetworkParticipantClient {

    public static final String SCAC_KEYWORD = "scac.keyword";
    private static final String CACHE_KEY = "os_carriers";
    private static final String AGGREGATE_TERM = "unique_carrier_id";
    private static final String CARRIER_ID = "carrierId";
    private static final int RESULT_SIZE = 500;

    private static final String PARTICIPANT_SERVICE_KEY = "participants";
    private static final String NETWORK_FUNCTION_CODE = "networkFunctionCode";
    private static final GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {};
    public static final String SCHEDULE_SOURCE_KEYWORD = "scheduleSource.keyword";
    private final ServiceDefinition participantServiceDefinition;
    private final NetworkServiceClient networkServiceClient;
    private final OceanSchedulesConfig oceanSchedulesConfig;
    private final JestClient jestClient;
    private final ServiceCache<String, List<CarrierData>> osCarrierData;
    private final Map<String, CarrierData> carrierDataByScac = new ConcurrentHashMap<>();
    private final Map<String, CarrierData> carrierDataByCarrierId = new ConcurrentHashMap<>();
    private final PortPairDao portPairDao;
    private final SchedulesProStagingDao schedulesProStagingDao;

    @Inject
    public NetworkParticipantClient(@Named(PARTICIPANT_SERVICE_KEY) final ServiceDefinition participantServiceDefinition,
                                    final NetworkServiceClient networkServiceClient,
                                    OceanSchedulesConfig oceanSchedulesConfig,
                                    JestClient jestClient, PortPairDao portPairDao, SchedulesProStagingDao schedulesProStagingDao) {
        this.participantServiceDefinition = participantServiceDefinition;
        this.networkServiceClient = networkServiceClient;
        this.oceanSchedulesConfig = oceanSchedulesConfig;
        this.jestClient = jestClient;
        this.portPairDao = portPairDao;
        this.schedulesProStagingDao = schedulesProStagingDao;
        this.osCarrierData = new ServiceCache<>(createCacheLoaderForCarrierData());
        //initialize cache
        getOsCarrierData();
    }

    /**
     * This method lists all OS carriers
     *
     * @return List of CarrierData objects representing all OS carriers (API and/or EDI)
     */
    public List<CarrierData> getOsCarrierData() {
        List<CarrierData> osCarriers = osCarrierData.getValue(CACHE_KEY);
        setCarrierDataByScac(osCarriers);
        setCarrierDataByCarrierId(osCarriers);
        return osCarriers;
    }

    /**
     * Find CarrierData object for the given Scac Code
     * @param scacCode Carrier SCAC Code
     * @return CarrierData Object with matching scac code
     */
    public CarrierData getCarrierDataByScacCode(String scacCode) {
        if (Strings.isNullOrEmpty(scacCode)) {
            log.warn("Cannot search for a null scac code");
            return null;
        }
        return carrierDataByScac.get(scacCode.toUpperCase());
    }

    /**
     * Find CarrierData object for the given Carrier Id
     * @param carrierId Carrier Id
     * @return CarrierData Object with matching Carrier Id
     */
    public CarrierData getCarrierDataByCarrierId(String carrierId) {
        if (Strings.isNullOrEmpty(carrierId)) {
            log.warn("Cannot search for a null carrierId");
            return null;
        }
        return carrierDataByCarrierId.get(carrierId);
    }

    /**
     * Get scac codes for OS Carriers
     * @return Set<String> represetning OS Carrier Scac Codes
     */
    public Set<String> getScacCodes() {
        return carrierDataByScac.keySet();
    }

    /**
     * Gets all carriers from Participant API
     * Collects CarreirData objects with matching scac codes from the requestedScacCodes listt
     * @param requestedScacCodes List of scac codes that should be retained
     * @return List of CarrierData objects with a scac code matching one of the request scac codes.
     */
    public List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
        if (requestedScacCodes == null) {
            return Collections.emptyList();
        }
        List<CarrierData> carrierDataList = getOsCarrierData();
        return carrierDataList
                .stream()
                .filter((CarrierData carrierData) -> requestedScacCodes.contains(carrierData.getScacCode()))
                .collect(Collectors.toList());
    }

    /**
     * Get list of carrier participants (VO and NVO)
     * - map from NetworkParticipant to CarrierData Object
     * - identify OS Carriers (API and/or EDI)
     */
    private CacheLoader<String, List<CarrierData>> createCacheLoaderForCarrierData() {
        return new CacheLoader<String, List<CarrierData>>() {
            @Override
            public List<CarrierData> load(final String cacheKey) throws Exception {
                Set<String> apiCarriers = getApiScacSet();
                Set<String> ediCarriers = getEdiScacSet();
                Set<NetworkParticipant> participants = new HashSet<>();
                participants.addAll(getNetworkParticipantByNetworkFunctionCode(CarrierNetworkFunctionCode.CARRIER_VO.getAttribute()));
                participants.addAll(getNetworkParticipantByNetworkFunctionCode(CarrierNetworkFunctionCode.CARRIER_NVO.getAttribute()));

                List<CarrierData> osCarriers = new ArrayList<>();
                for (NetworkParticipant participant : participants) {
                    if (participant != null) {
                        CarrierData carrierData = mapCarrierData(participant);
                        if (apiCarriers.contains(carrierData.getScacCode())) {
                            carrierData.getOsDataSourceType().add(SharedConstants.API);
                        }
                        if (ediCarriers.contains(carrierData.getScacCode())) {
                            carrierData.getOsDataSourceType().add(SharedConstants.EDI);
                        }
                        if (carrierData.getOsDataSourceType().size() > 0) {
                            osCarriers.add(carrierData);
                        }
                    }
                }
                return osCarriers;
            }
        };
    }

    private CarrierData mapCarrierData(NetworkParticipant networkParticipant) {
        CarrierData carrierData = new CarrierData();
        carrierData.setId(networkParticipant.getId());
        carrierData.setGlobalId(networkParticipant.getGlobalId());
        carrierData.setCarrierName(networkParticipant.getName());
        carrierData.setOsDataSourceType(new HashSet<>());
        List<Identifier> identifiers = networkParticipant.getIdentifier();
        if (null != identifiers && !identifiers.isEmpty()) {
            identifiers.forEach((Identifier identifier) -> {
                if (CarrierDataField.INTTRA_COMPANY_ID_TYPE.getField().equalsIgnoreCase(identifier.getType())) {
                    carrierData.setInttraCompanyId(identifier.getValue());
                } else if (CarrierDataField.CARRIER_ID_TYPE.getField().equalsIgnoreCase(identifier.getType())) {
                    carrierData.setCarrierId(identifier.getValue());
                } else if (CarrierDataField.SCAC_CODE_TYPE.getField().equalsIgnoreCase(identifier.getType())) {
                    carrierData.setScacCode(identifier.getValue().toUpperCase());
                }
            });
        }
        return carrierData;
    }

    public Set<String> getApiScacSet() {
        TermsAggregationBuilder aggTerm = AggregationBuilders.terms(AGGREGATE_TERM).field(SCAC_KEYWORD).size(RESULT_SIZE);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query( QueryBuilders.boolQuery()
                .must(QueryBuilders.termsQuery(SCHEDULE_SOURCE_KEYWORD, "API")));
        searchSourceBuilder.aggregation(aggTerm);
        searchSourceBuilder.size(0);
        return getCarrierAggregationFromElastic(searchSourceBuilder);
    }

    private Set<String> getEdiScacSet() {
        TermsAggregationBuilder aggTerm = AggregationBuilders.terms(AGGREGATE_TERM).field(SCAC_KEYWORD).size(RESULT_SIZE);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query( QueryBuilders.boolQuery()
                .must(QueryBuilders.termsQuery(SCHEDULE_SOURCE_KEYWORD, "EDI")));
        searchSourceBuilder.aggregation(aggTerm);
        searchSourceBuilder.size(0);
        return getCarrierAggregationFromElastic(searchSourceBuilder);
    }


    private Set<String> getCarrierAggregationFromElastic(SearchSourceBuilder searchSourceBuilder) {
        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(oceanSchedulesConfig.getElasticSearchConfig().getOceanschedulesIndex())
                .build();
        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                SearchResult response = jestClient.execute(search);
                if (response.isSucceeded()) {
                    TermsAggregation aggregateTerm = response.getAggregations().getTermsAggregation(AGGREGATE_TERM);
                    return aggregateTerm.getBuckets().parallelStream().map(TermsAggregation.Entry::getKey).collect(Collectors.toSet());
                }
                log.warn("Carrier ID Elasticsearch search request failed due to {}", response.getErrorMessage());
                break;
            } catch (Exception e) {
                log.warn("Attempt {}: Could not retrieve list of Carrier Id from ElasticSearch", attempt, e);
                if (attempt == maxRetries) {
                    break;
                }
            }
        }
        return Collections.emptySet();
    }

    private List<NetworkParticipant> getNetworkParticipantByNetworkFunctionCode(String networkFunctionCode) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
        params.add(NETWORK_FUNCTION_CODE, networkFunctionCode);
        final List<NetworkParticipant> participants = networkServiceClient.get(
                participantServiceDefinition.getUri(),
                params,
                PARTICIPANT_LIST_TYPE);
        if (participants == null || participants.isEmpty()) {
            log.warn("Could not find any carriers for given Network Function Code {}", networkFunctionCode);
            return Collections.emptyList();
        }
        return participants;
    }

    private void setCarrierDataByScac(List<CarrierData> osCarriers) {
        carrierDataByScac.clear();
        carrierDataByScac.putAll(
                osCarriers
                        .stream().filter(carrierData -> carrierData.getScacCode() != null)
                        .collect(Collectors.toMap(CarrierData::getScacCode, carrierData -> carrierData)));
    }

    private void setCarrierDataByCarrierId(List<CarrierData> osCarriers) {
        carrierDataByCarrierId.clear();
        carrierDataByCarrierId.putAll(
                osCarriers
                        .stream().filter(carrierData -> carrierData.getCarrierId() != null)
                        .collect(Collectors.toMap(CarrierData::getCarrierId, Function.identity())));
    }
}
