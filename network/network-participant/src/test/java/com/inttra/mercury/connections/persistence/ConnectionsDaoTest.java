package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class ConnectionsDaoTest {

    private static final String MODULE = "CAM";
    private static final ConnectionType CONNECTION_TYPE = ConnectionType.CUSTOMER;
    private static final String CONNECTION_TYPE_NAME = ConnectionType.CUSTOMER.name().toLowerCase();
    private static final String GLOBAL_NP_NAME = "global";
    private static final String OTHER_NP_NAME = "other customer";
    private static final String CUSTOMER_NP_NAME = "customer";

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(
                    ConnectionsMapper.class,
                    NetworkParticipantMapper.class,
                    TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    private static final NetworkParticipant globalParticipant = createNetworkParticipant(GLOBAL_NP_NAME);
    private static final NetworkParticipant otherParticipant = createNetworkParticipant(OTHER_NP_NAME);
    private static final NetworkParticipant customer = createNetworkParticipant(CUSTOMER_NP_NAME);

    private static ConnectionsMapper connectionsMapper;
    private static NetworkParticipantMapper npMapper;
    private static TestDataMapper testDataMapper;

    private ConnectionsDao connectionsDao;

    @BeforeClass
    public static void before() {
        connectionsMapper = databaseRule.getInstance(ConnectionsMapper.class);
        npMapper = databaseRule.getInstance(NetworkParticipantMapper.class);
        testDataMapper = databaseRule.getInstance(TestDataMapper.class);

        npMapper.insert(globalParticipant);
        otherParticipant.setGlobalParentId(globalParticipant.getId());

        npMapper.insert(otherParticipant);
        npMapper.insert(customer);
    }

    @Before
    public void setUp() throws Exception {
        connectionsDao = new ConnectionsDao(connectionsMapper);
    }

    private static NetworkParticipant createNetworkParticipant(final String name) {
        final NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setName(name);
        return networkParticipant;
    }

    @After
    public void tearDown() {
        testDataMapper.purge();
    }


    @Test
    public void shouldFindConnectionsByGlobalSubtree() {
        // given
        testDataMapper.insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                              MODULE, CONNECTION_TYPE_NAME, true);
        testDataMapper.insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(),
                              MODULE, CONNECTION_TYPE_NAME, true);

        final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                otherParticipant.getGlobalParentId(),
                null);

        // when
        final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

        // then
        assertThat(connections).isNotEmpty().hasSize(2);
    }

    @Ignore
    @Test
    public void shouldFindOnlyConnectionsByGlobalParentId() {
        // given
        testDataMapper.insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                              MODULE, CONNECTION_TYPE_NAME, true);
        // no association to global
        testDataMapper.insert(otherParticipant.getId(), customer.getId(), otherParticipant.getId(),
                              MODULE, CONNECTION_TYPE_NAME, true);
        final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                globalParticipant.getId(),
                null);
        
        // when
        final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

        // then
        assertThat(connections).isNotEmpty().hasSize(1);
        final ConnectionDetails details = connections.get(0);
        assertThat(details.getManagingParticipantId()).isEqualTo(globalParticipant.getId());
        assertThat(details.getParticipantId()).isEqualTo(customer.getId());
    }

    @Test
    public void shouldFindOnlyActiveConnections() {
        // given
        testDataMapper.insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                              MODULE, CONNECTION_TYPE_NAME, false);
        testDataMapper.insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(),
                              MODULE, CONNECTION_TYPE_NAME, true);

        final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                globalParticipant.getId(),
                null);
        
        // when
        final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

        // then
        assertThat(connections).isNotEmpty().hasSize(1);
        final ConnectionDetails details = connections.get(0);
        assertThat(details.getManagingParticipantId()).isEqualTo(otherParticipant.getId());
        assertThat(details.getParticipantId()).isEqualTo(customer.getId());
    }

    @Test
    public void shouldFindOnlyConnectionsWithNamePattern() {
        // given
        testDataMapper.insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                              MODULE, CONNECTION_TYPE_NAME, true);
        testDataMapper.insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(),
                              MODULE, CONNECTION_TYPE_NAME, true);
        final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                otherParticipant.getGlobalParentId(),
                "customer");
        
        // when
        final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

        // then
        assertThat(connections).isNotEmpty().hasSize(2);
    }

    interface TestDataMapper {
        @Insert({"INSERT INTO Connections (sourceNetworkParticipantId, targetNetworkParticipantId, globalNetworkParticipantId, module, type, active)",
                "VALUES (#{sourceNetworkParticipantId}, #{targetNetworkParticipantId}, #{globalNetworkParticipantId}, #{module}, #{type}, #{active})"})
        void insert(@Param("sourceNetworkParticipantId") int sourceNetworkParticipantId,
                    @Param("targetNetworkParticipantId") int targetNetworkParticipantId,
                    @Param("globalNetworkParticipantId") int globalNetworkParticipantId,
                    @Param("module") String module,
                    @Param("type") String type,
                    @Param("active") boolean active);

        @Delete("TRUNCATE Connections")
        void purge();
    }
}