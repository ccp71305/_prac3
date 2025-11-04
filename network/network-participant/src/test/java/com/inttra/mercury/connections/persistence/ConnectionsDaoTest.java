package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.apache.ibatis.annotations.Delete;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ConnectionsDaoTest - Integration test for ConnectionsDao.
 * Extends NetworkParticipantIntegrationTestBase for shared database instance
 * optimization.
 */
@Category(IntegrationTest.class)
public class ConnectionsDaoTest extends NetworkParticipantIntegrationTestBase {

        private static final String MODULE = ModuleType.ContainerAllocationManagement.toString();
        private static final ConnectionType CONNECTION_TYPE = ConnectionType.CUSTOMER;
        private static final ModuleType MODULE_TYPE = ModuleType.ContainerAllocationManagement;
        private static final String GLOBAL_NP_NAME = "global";
        private static final String OTHER_NP_NAME = "other customer";
        private static final String CUSTOMER_NP_NAME = "customer";

        private static final NetworkParticipant globalParticipant = createNetworkParticipant(GLOBAL_NP_NAME, 123458);
        private static final NetworkParticipant otherParticipant = createNetworkParticipant(OTHER_NP_NAME, 123450);
        private static final NetworkParticipant customer = createNetworkParticipant(CUSTOMER_NP_NAME, 123490);

        private static ConnectionsMapper connectionsMapper;
        private static NetworkParticipantMapper npMapper;
        private static TestDataMapper testDataMapper;

        private ConnectionsDao connectionsDao;

        @BeforeClass
        public static void before() {
                connectionsMapper = getInstance(ConnectionsMapper.class);
                npMapper = getInstance(NetworkParticipantMapper.class);
                testDataMapper = getInstance(TestDataMapper.class);

                npMapper.insert(globalParticipant);
                otherParticipant.setGlobalParentId(globalParticipant.getId());

                npMapper.insert(otherParticipant);
                npMapper.insert(customer);
        }

        @Before
        public void setUp() throws Exception {
                connectionsDao = new ConnectionsDao(connectionsMapper);
        }

        private static NetworkParticipant createNetworkParticipant(final String name, final Integer inttraCompanyId) {
                NetworkParticipant networkParticipant = new NetworkParticipant();
                networkParticipant.setName(name);
                networkParticipant.setInttraCompanyId(inttraCompanyId);
                return networkParticipant;
        }

        @After
        public void tearDown() {
                testDataMapper.purge();
        }

        @Test
        public void shouldFindConnectionsByGlobalSubtree() {
                // given
                insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                                MODULE, CONNECTION_TYPE, true);
                insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(),
                                MODULE, CONNECTION_TYPE, true);

                final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                                CONNECTION_TYPE,
                                MODULE_TYPE,
                                otherParticipant.getGlobalParentId(),
                                null,
                                null,
                                false);

                // when
                final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

                // then
                assertThat(connections).isNotEmpty().hasSize(2);
        }

        @Test
        public void shouldFindOnlyConnectionsByGlobalParentId() {
                // given
                insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                                MODULE, CONNECTION_TYPE, true);
                // no association to global
                insert(otherParticipant.getId(), customer.getId(), otherParticipant.getId(),
                                MODULE, CONNECTION_TYPE, true);
                final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                                CONNECTION_TYPE,
                                MODULE_TYPE,
                                globalParticipant.getId(),
                                null,
                                null,
                                false);

                // when
                final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

                // then
                assertThat(connections).isNotEmpty().hasSize(1);
                final ConnectionDetails details = connections.get(0);
                assertThat(details.getSourceNetworkParticipantId()).isEqualTo(globalParticipant.getId());
                assertThat(details.getTargetNetworkParticipantId()).isEqualTo(customer.getId());
        }

        @Test
        public void shouldFindOnlyActiveConnections() {
                // given
                insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                                MODULE, CONNECTION_TYPE, false);
                insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(),
                                MODULE, CONNECTION_TYPE, true);

                final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                                CONNECTION_TYPE,
                                MODULE_TYPE,
                                globalParticipant.getId(),
                                null,
                                null,
                                false);

                // when
                final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

                // then
                assertThat(connections).isNotEmpty().hasSize(1);
                final ConnectionDetails details = connections.get(0);
                assertThat(details.getSourceNetworkParticipantId()).isEqualTo(otherParticipant.getId());
                assertThat(details.getTargetNetworkParticipantId()).isEqualTo(customer.getId());
        }

        @Test
        public void shouldFindOnlyConnectionsWithNamePattern() {
                // given
                insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                                MODULE, CONNECTION_TYPE, true);
                insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(),
                                MODULE, CONNECTION_TYPE, true);
                final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                                CONNECTION_TYPE,
                                MODULE_TYPE,
                                otherParticipant.getGlobalParentId(),
                                null,
                                "customer",
                                false);

                // when
                final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

                // then
                assertThat(connections).isNotEmpty().hasSize(2);
        }

        @Test
        public void shouldSearchAmongGlobalCustomersOnly() {
                // given
                insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                                MODULE, CONNECTION_TYPE, true);

                customer.setHeadquarter(true);
                npMapper.update(customer);
                NetworkParticipant branchCustomer = createNetworkParticipant("Branch Customer", 124567);
                branchCustomer.setGlobalParentId(customer.getId());
                npMapper.insert(branchCustomer);

                insert(globalParticipant.getId(), branchCustomer.getId(), globalParticipant.getId(),
                                MODULE, CONNECTION_TYPE, true);

                final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                                CONNECTION_TYPE,
                                MODULE_TYPE,
                                globalParticipant.getId(),
                                null,
                                null,
                                true);

                // when
                final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

                // then
                assertThat(connections).isNotEmpty().hasSize(1);
                assertThat(connections.get(0).getTargetNetworkParticipantId())
                                .isEqualTo(customer.getId());
        }

        void insert(int sourceNetworkParticipantId,
                        int targetNetworkParticipantId,
                        int globalNetworkParticipantId,
                        String module,
                        ConnectionType type,
                        boolean active) {
                ConnectionDetails details = new ConnectionDetails(sourceNetworkParticipantId,
                                targetNetworkParticipantId);
                details.setGlobalNetworkParticipantId(globalNetworkParticipantId);
                details.setModule(module);
                details.setLastModifiedBy("Admin");
                details.setActive(active);
                details.setType(type);
                connectionsDao.insert(details);
        }

        public interface TestDataMapper {
                @Delete("TRUNCATE Connections")
                void purge();
        }
}
