package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static org.apache.commons.lang3.ObjectUtils.firstNonNull;

@Singleton
public class ConnectionSearchService {
    private final ConnectionsDao connectionsDao;
    private final NetworkParticipantService networkParticipantService;
    private final ParticipantAliasMercuryService aliasService;
    private final Comparator<Connection> participantNameComparator = Comparator.comparing(connection ->
            connection.getParticipant().getName(), Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER));

    @Inject
    public ConnectionSearchService(final ConnectionsDao connectionsDao,
                                   final NetworkParticipantService networkParticipantService,
                                   final ParticipantAliasMercuryService aliasService) {
        this.connectionsDao = connectionsDao;
        this.networkParticipantService = networkParticipantService;
        this.aliasService = aliasService;
    }

    public List<Connection> search(final ConnectionType type,
                                   final ModuleType moduleType,
                                   final String name,
                                   final Integer inttraCompanyId,
                                   final boolean includeSourceGlobal,
                                   final boolean onlyGlobalCompanies) throws ClientNotFoundException {
        final Optional<NetworkParticipant> clientOptional = networkParticipantService.findNetworkParticipant(inttraCompanyId);
        NetworkParticipant client = clientOptional.orElseThrow(() -> new ClientNotFoundException(inttraCompanyId));

        ConnectionsSearchCriteria.ConnectionsSearchCriteriaBuilder builder = ConnectionsSearchCriteria.builder()
                .connectionType(type)
                .moduleType(moduleType)
                .namePattern(name)
                .onlyGlobalCompanies(onlyGlobalCompanies);

        if (includeSourceGlobal) {
            builder.globalParticipantId(firstNonNull(client.getGlobalParentId(), client.getId()));
        } else {
            builder.sourceParticipantId(client.getId());
        }

        ConnectionsSearchCriteria criteria = builder.build();

        final List<ConnectionDetails> connectionDetailsList = connectionsDao.searchConnectionDetails(criteria);

        Map<Integer, NetworkParticipant> firstLevelParticipants = loadParticipants(connectionDetailsList);
        Map<Integer, NetworkParticipant> nestedParticipants = loadNestedParticipants(connectionDetailsList, firstLevelParticipants);

        Map<Integer, NetworkParticipant> loadedParticipants = new HashMap<>();
        loadedParticipants.putAll(firstLevelParticipants);
        loadedParticipants.putAll(nestedParticipants);

        return connectionDetailsList.stream()
                .map(connectionDetails -> toConnection(connectionDetails, loadedParticipants))
                .map(this::enrichAliasInformation)
                .sorted(participantNameComparator)
                .collect(toList());
    }

    /**
     * Get Connected Carriers.
     * @param customerNetworkParticipantId
     * @return
     */
    public List<NetworkParticipant> getConnectedCarriers(int customerNetworkParticipantId) {
        List<ConnectionDetails> connectionDetailsList = connectionsDao.getConnections(ConnectionType.CARRIER, customerNetworkParticipantId);
        Map<Integer, NetworkParticipant> firstLevelParticipants = loadParticipants(connectionDetailsList);
        Map<Integer, NetworkParticipant> nestedParticipants = loadNestedParticipants(connectionDetailsList, firstLevelParticipants);

        Map<Integer, NetworkParticipant> loadedParticipants = new HashMap<>();
        loadedParticipants.putAll(firstLevelParticipants);
        loadedParticipants.putAll(nestedParticipants);

        List<Connection> approvedConnections = connectionDetailsList.stream()
                .map(connectionDetails -> toConnection(connectionDetails, loadedParticipants))
                .collect(toList());

        return Arrays.asList(approvedConnections.stream().map(Connection::getParticipant).filter(Objects::nonNull).collect(toList()),
                             approvedConnections.stream().map(Connection::getParentParticipant).filter(Objects::nonNull).collect(toList()))
                .stream().flatMap(List::stream).distinct().collect(Collectors.toList());
    }

    private Map<Integer, NetworkParticipant> loadNestedParticipants(List<ConnectionDetails> connectionDetailsList, Map<Integer, NetworkParticipant> firstLevelParticipants) {
        List<Integer> targetParticipantGlobalParentIds = gatherTargetParticipantsGlobalParentIds(connectionDetailsList, firstLevelParticipants);
        return networkParticipantService.getNetworkParticipants(targetParticipantGlobalParentIds).stream().collect(toMap(NetworkParticipant::getId, identity()));
    }

    private Map<Integer, NetworkParticipant> loadParticipants(List<ConnectionDetails> connectionDetailsList) {
        List<Integer> participantIds = gatherNetworkParticipantIds(connectionDetailsList);
        return networkParticipantService.getNetworkParticipants(participantIds).stream().collect(toMap(NetworkParticipant::getId, identity()));
    }

    public Map<Integer, Boolean> verifyConnectionBetweenParticipants(final Integer globalParticipantId,
                                                                     final Integer sourceId,
                                                                     final ConnectionType type,
                                                                     final ModuleType moduleType,
                                                                     final Set<Integer> idsToVerify) {
        final ConnectionsSearchCriteria criteria = ConnectionsSearchCriteria.builder()
                .connectionType(type)
                .moduleType(moduleType)
                .globalParticipantId(globalParticipantId)
                .sourceParticipantId(sourceId).build();

        final List<ConnectionDetails> connectionDetails = connectionsDao.searchConnectionDetails(criteria);
        final List<Integer> connectedEntities = connectionDetails.stream()
                .map(ConnectionDetails::getTargetNetworkParticipantId)
                .collect(Collectors.toList());

        return idsToVerify.stream()
                .collect(Collectors.toMap(Function.identity(), connectedEntities::contains));
    }

    private Connection toConnection(final ConnectionDetails connectionDetails,
                                    final Map<Integer, NetworkParticipant> participants) {
        final Connection connection = new Connection();
        connection.setManagingParticipant(participants.get(connectionDetails.getSourceNetworkParticipantId()));
        NetworkParticipant refParticipant = participants.get(connectionDetails.getTargetNetworkParticipantId());
        connection.setParticipant(refParticipant);
        if (refParticipant.getGlobalParentId() != null) {
            connection.setParentParticipant(participants.get(refParticipant.getGlobalParentId()));
        }
        return connection;
    }

    //Todo: Need review.
    private Connection enrichAliasInformation(final Connection connection) {
        final int globalParticipantId = NetworkParticipantService.getGlobalParentId(connection.getManagingParticipant());
        final int targetParticipantId = connection.getParticipant().getId();
        final Optional<Alias> aliasOpt = aliasService.getAliasBetweenParticipants(globalParticipantId, targetParticipantId);
        aliasOpt.ifPresent(alias -> connection.setAlias(alias.getAlias()));
        return connection;
    }

    private List<Integer> gatherNetworkParticipantIds(List<ConnectionDetails> connectionDetailsList) {
        return connectionDetailsList.stream()
                .flatMap(c -> Stream.of(c.getSourceNetworkParticipantId(), c.getTargetNetworkParticipantId()))
                .distinct()
                .collect(toList());
    }

    private List<Integer> gatherTargetParticipantsGlobalParentIds(List<ConnectionDetails> connectionDetails, Map<Integer, NetworkParticipant> loadedParticipants) {
        return connectionDetails.stream()
                .map(connection -> loadedParticipants.get(connection.getTargetNetworkParticipantId()).getGlobalParentId())
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    public boolean foundConnection(ParticipantConnection participantConnection) {

        NetworkParticipant sourceNetworkParticipant = getNetworkParticipant(participantConnection.getSourceNetworkParticipantId(),
                participantConnection.getSourceINTTRACompanyId());
        NetworkParticipant targetNetworkParticipant = getNetworkParticipant(participantConnection.getTargetNetworkParticipantId(),
                participantConnection.getTargetINTTRACompanyId());

        return connectionsDao.foundConnectionInDB(participantConnection.getModule().name(), participantConnection.getType(),
                sourceNetworkParticipant.getId(), targetNetworkParticipant.getId());
    }

    private NetworkParticipant getNetworkParticipant(Integer networkParticipantId, Integer inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipant = Optional.empty();
        if(networkParticipantId != null && networkParticipantId > 0) {
            networkParticipant = networkParticipantService.getNetworkParticipantById(networkParticipantId);
        } else if(inttraCompanyId != null && inttraCompanyId > 0) {
            networkParticipant =  Optional.ofNullable(networkParticipantService.getNetworkParticipant(inttraCompanyId.toString()));
        }
        return networkParticipant.orElseThrow(() -> new ParticipantNotFoundException(inttraCompanyId != null
                ? inttraCompanyId : networkParticipantId));
    }
}
