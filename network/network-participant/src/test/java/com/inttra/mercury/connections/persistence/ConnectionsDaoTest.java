package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.ParticipantAliasMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.model.MigrationCustomer;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.apache.ibatis.annotations.Delete;
import org.junit.After;
import org.junit.Before;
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

    private static final String MODULE = ModuleType.ContainerAllocationManagement.toString();
    private static final ConnectionType CONNECTION_TYPE = ConnectionType.CUSTOMER;
    private static final ModuleType MODULE_TYPE = ModuleType.ContainerAllocationManagement;
    private static final String GLOBAL_NP_NAME = "global";
    private static final String OTHER_NP_NAME = "other customer";
    private static final String CUSTOMER_NP_NAME = "customer";

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(
                    ConnectionsMapper.class,
                    NetworkParticipantMapper.class,
                    ParticipantAliasMapper.class,
                    TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    private static final NetworkParticipant globalParticipant = createNetworkParticipant(GLOBAL_NP_NAME);
    private static final NetworkParticipant otherParticipant = createNetworkParticipant(OTHER_NP_NAME);
    private static final NetworkParticipant customer = createNetworkParticipant(CUSTOMER_NP_NAME);

    private static ConnectionsMapper connectionsMapper;
    private static NetworkParticipantMapper npMapper;
    private static ParticipantAliasMapper aliasMapper;
    private static TestDataMapper testDataMapper;

    private ConnectionsDao connectionsDao;

    @BeforeClass
    public static void before() {
        connectionsMapper = databaseRule.getInstance(ConnectionsMapper.class);
        npMapper = databaseRule.getInstance(NetworkParticipantMapper.class);
        aliasMapper = databaseRule.getInstance(ParticipantAliasMapper.class);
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
        insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                MODULE, CONNECTION_TYPE, true);
        insert(otherParticipant.getId(), customer.getId(), otherParticipant.getGlobalParentId(),
                MODULE, CONNECTION_TYPE, true);

        final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                MODULE_TYPE,
                otherParticipant.getGlobalParentId(),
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
        NetworkParticipant branchCustomer = createNetworkParticipant("Branch Customer");
        branchCustomer.setGlobalParentId(customer.getId());
        npMapper.insert(branchCustomer);

        insert(globalParticipant.getId(), branchCustomer.getId(), globalParticipant.getId(),
                MODULE, CONNECTION_TYPE, true);

        final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                MODULE_TYPE,
                globalParticipant.getId(),
                null,
                true);

        // when
        final List<ConnectionDetails> connections = connectionsDao.searchConnectionDetails(criteria);

        // then
        assertThat(connections).isNotEmpty().hasSize(1);
        assertThat(connections.get(0).getTargetNetworkParticipantId())
                .isEqualTo(customer.getId());
    }

    @Test
    public void shouldFetchMigrationCustomer() {
        //given
        insert(globalParticipant.getId(), customer.getId(), globalParticipant.getId(),
                MODULE, CONNECTION_TYPE, true);
        Alias alias = new Alias();
        alias.setOwnerId(globalParticipant.getId());
        alias.setRefId(customer.getId());
        alias.setOwnerType(OwnerEntityType.PARTICIPANT);
        alias.setAlias("Alias Me");
        aliasMapper.create(alias);
        npMapper.insertAddress(Address.builder()
                .networkParticipantId(customer.getId())
                .city("NJ")
                .subdivision("NJ")
                .country("USA")
                .geoLocationId("2345456")
                .street1("Lakefield 51")
                .build());

        //when
        List<MigrationCustomer> migrationCustomers = connectionsMapper.fetchMigrationCustomers(0, 10);

        //then
        assertThat(migrationCustomers).isNotEmpty();
        migrationCustomers.forEach(customer ->
                assertThat(customer.getAddress()).isNotNull()
        );
    }

    void insert(int sourceNetworkParticipantId,
                int targetNetworkParticipantId,
                int globalNetworkParticipantId,
                String module,
                ConnectionType type,
                boolean active) {
        ConnectionDetails details = new ConnectionDetails(sourceNetworkParticipantId, targetNetworkParticipantId);
        details.setGlobalNetworkParticipantId(globalNetworkParticipantId);
        details.setModule(module);
        details.setLastModifiedBy("Admin");
        details.setActive(active);
        details.setType(type);
        connectionsDao.insert(details);
    }

    interface TestDataMapper {
        @Delete("TRUNCATE Connections")
        void purge();
    }
}