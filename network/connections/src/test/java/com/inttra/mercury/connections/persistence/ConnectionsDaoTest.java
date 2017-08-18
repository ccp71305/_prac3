package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.aliases.persistence.mapper.AliasesMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class ConnectionsDaoTest {

    private static final String MODULE = "CAM";
    private static final String CONNECTION_TYPE = ConnectionType.CUSTOMER.name().toLowerCase();
    private static final String GLOBAL_NP_NAME = "global";
    private static final String OTHER_NP_NAME = "other customer";
    private static final String CUSTOMER_NP_NAME = "customer";

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(ConnectionsMapper.class, NetworkParticipantMapper.class, AliasesMapper.class, TestDataMapper.class),
            Collections.emptyList()
    );

    private static final NetworkParticipant globalParticipant = createNetworkParticipant(GLOBAL_NP_NAME);
    private static final NetworkParticipant otherParticipant = createNetworkParticipant(OTHER_NP_NAME);
    private static final NetworkParticipant customer = createNetworkParticipant(CUSTOMER_NP_NAME);

    private static ConnectionsMapper connectionsMapper;
    private static NetworkParticipantMapper npMapper;
    private static TestDataMapper testDataMapper;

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
        testDataMapper.insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(), MODULE, CONNECTION_TYPE, true);
        testDataMapper.insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(), MODULE, CONNECTION_TYPE, true);

        // when
        final List<Connection> connections = connectionsMapper.search(otherParticipant.getGlobalParentId(), CONNECTION_TYPE, null);

        // then
        assertThat(connections).isNotEmpty().hasSize(2);
    }

    @Test
    public void shouldFindOnlyConnectionsByGlobalParentId() {
        // given
        testDataMapper.insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(), MODULE, CONNECTION_TYPE, true);
        // no association to global
        testDataMapper.insert(otherParticipant.getId(), customer.getId(), 0, MODULE, CONNECTION_TYPE, true);

        // when
        final List<Connection> connections = connectionsMapper.search(globalParticipant.getId(), CONNECTION_TYPE, null);

        // then
        assertThat(connections).isNotEmpty().hasSize(1);
        assertConnection(connections.get(0), globalParticipant.getId(), GLOBAL_NP_NAME, customer.getId(), CUSTOMER_NP_NAME);
    }

    @Test
    public void shouldFindOnlyActiveConnections() {
        // given
        testDataMapper.insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(), MODULE, CONNECTION_TYPE, false);
        testDataMapper.insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(), MODULE, CONNECTION_TYPE, true);

        // when
        final List<Connection> connections = connectionsMapper.search(globalParticipant.getId(), CONNECTION_TYPE, null);

        // then
        assertThat(connections).isNotEmpty().hasSize(1);
        assertConnection(connections.get(0), otherParticipant.getId(), OTHER_NP_NAME, customer.getId(), CUSTOMER_NP_NAME);
    }

    @Test
    public void shouldFindOnlyConnectionsWithNamePattern() {
        // given
        testDataMapper.insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(), MODULE, CONNECTION_TYPE, true);
        testDataMapper.insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(), MODULE, CONNECTION_TYPE, true);

        // when
        final List<Connection> connections = connectionsMapper.search(otherParticipant.getGlobalParentId(), CONNECTION_TYPE, "%customer%");

        // then
        assertThat(connections).isNotEmpty().hasSize(2);
    }

    private void assertConnection(final Connection connection,
                                  final int mId,
                                  final String mName,
                                  final int pId,
                                  final String pName) {
        assertThat(connection).isNotNull();
        final NetworkParticipant managingParticipant = connection.getManagingParticipant();
        assertThat(managingParticipant).isNotNull();
        assertThat(managingParticipant.getId()).isEqualTo(mId);
        assertThat(managingParticipant.getName()).isEqualTo(mName);

        final NetworkParticipant participant = connection.getParticipant();
        assertThat(participant).isNotNull();
        assertThat(participant.getId()).isEqualTo(pId);
        assertThat(participant.getName()).isEqualTo(pName);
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