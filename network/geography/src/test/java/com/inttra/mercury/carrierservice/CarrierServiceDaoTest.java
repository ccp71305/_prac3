package com.inttra.mercury.carrierservice;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class CarrierServiceDaoTest {
    private static CarrierServiceDao carrierServiceDao;
    private static TestDataMapper testDataMapper;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(CarrierServiceMapper.class, TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void beforeAll() {
        carrierServiceDao = databaseRule.getInstance(CarrierServiceDao.class);
        testDataMapper = databaseRule.getInstance(TestDataMapper.class);

        testDataMapper.setupCountryToContinent(1, Continent.AF);
        testDataMapper.setupCountryToContinent(2, Continent.AS);
    }

    @After
    public void afterEach() {
        testDataMapper.truncatePorts();
        testDataMapper.truncateServices();
    }

    @Test
    public void shouldFindServicesByCarrierNetworkParticipantId() {
        //given
        insertCarrierServiceAndPorts(carrierService1);
        insertCarrierServiceAndPorts(carrierService2);

        //when
        List<CarrierService> carrierServices = carrierServiceDao.getCarrierServices(AFRICA_TO_ASIA_CARRIER);

        //then
        assertThat(carrierServices).isNotEmpty().hasSize(1);
        List<String> serviceNames = carrierServices.stream()
                .map(CarrierService::getName)
                .collect(Collectors.toList());
        assertThat(serviceNames).containsExactly(AF_AS_SERVICE_NAME);
    }

    @Test
    public void testGetServiceById() {
        //given
        insertCarrierServiceAndPorts(carrierService1);
        insertCarrierServiceAndPorts(carrierService2);

        //when
        CarrierService serviceById = carrierServiceDao.getCarrierServiceById(AFRICA_ASIA_SERVICE_ID_1);

        //then
        assertThat(serviceById).isNotNull();
        assertThat(serviceById.getId()).isEqualTo(AFRICA_ASIA_SERVICE_ID_1);
        assertThat(serviceById.getName()).isEqualTo(AF_AS_SERVICE_NAME);
        assertThat(serviceById.getPorts())
                .containsExactly(servicePortFromAfrica, servicePortToAsia);
    }

    @Test
    public void shouldSearchServiceByTradeLane() {
        //given
        insertCarrierServiceAndPorts(carrierService1);
        insertCarrierServiceAndPorts(carrierService2);

        //when
        List<CarrierService> africaToAsiaServices = carrierServiceDao.getCarrierServicesByTradeLane(AFRICA_TO_ASIA_CARRIER, Continent.AF, Continent.AS);
        List<CarrierService> asiaToAfricaServices = carrierServiceDao.getCarrierServicesByTradeLane(ASIA_TO_AFRICA_CARRIER, Continent.AS, Continent.AF);

        //then
        assertThat(africaToAsiaServices).hasSize(1);
        CarrierService africaToAsiaService = africaToAsiaServices.get(0);
        assertThat(africaToAsiaService.getId()).isEqualTo(AFRICA_ASIA_SERVICE_ID_1);
        assertThat(africaToAsiaService.getName()).isEqualTo(AF_AS_SERVICE_NAME);
        assertThat(africaToAsiaService.getCarrierParticipantId()).isEqualTo(AFRICA_TO_ASIA_CARRIER);

        assertThat(asiaToAfricaServices).hasSize(1);
        CarrierService asiaToAfricaService = asiaToAfricaServices.get(0);
        assertThat(asiaToAfricaService.getId()).isEqualTo(ASIA_AFRICA_SERVICE_ID_2);
        assertThat(asiaToAfricaService.getName()).isEqualTo(AS_AF_SERVICE_NAME);
        assertThat(asiaToAfricaService.getCarrierParticipantId()).isEqualTo(ASIA_TO_AFRICA_CARRIER);
    }

    @Test
    public void shouldReturnMatchingServicesByPorts() {
        //given
        final Set<Integer> locationA = ImmutableSet.of(16001);
        final Set<Integer> locationB = ImmutableSet.of(16002);
        final Set<Integer> locationC = ImmutableSet.of(16003);
        final Set<Integer> locationD = ImmutableSet.of(16004);
        final Set<Integer> locationE = ImmutableSet.of(16005);
        final Set<Integer> locationF = ImmutableSet.of(16006);
        final int carrierAId = 30292;
        final int carrierBId = 30293;
        final CarrierService carrierServiceA = createCarrierService(7001, carrierAId, locationA, locationC, locationD, locationE);
        insertCarrierServiceAndPorts(carrierServiceA);
        final CarrierService carrierServiceB = createCarrierService(7002, carrierBId, locationB, locationC, locationD, locationF);
        insertCarrierServiceAndPorts(carrierServiceB);

        //when
        Set<Integer> locationCD = ImmutableSet.<Integer>builder()
                .addAll(locationC).addAll(locationD)
                .build();
        Set<Integer> locationDE = ImmutableSet.<Integer>builder()
                .addAll(locationD).addAll(locationE)
                .build();
        List<CarrierService> services = carrierServiceDao.getCarrierServicesByPorts(locationCD, locationDE, null);

        //then
        assertThat(services).containsExactly(
                new CarrierService(carrierServiceA.getId(), carrierServiceA.getName(), carrierServiceA.getCarrierParticipantId(), null),
                new CarrierService(carrierServiceB.getId(), carrierServiceB.getName(), carrierServiceB.getCarrierParticipantId(), null));
    }

    @Test
    public void shouldReturnMatchingServicesByPortsAndCarrier() {
        //given
        final Set<Integer> locationA = ImmutableSet.of(6001);
        final Set<Integer> locationB = ImmutableSet.of(6002);
        final Set<Integer> locationC = ImmutableSet.of(6003);
        final Set<Integer> locationD = ImmutableSet.of(6004);
        final Set<Integer> locationE = ImmutableSet.of(6005);
        final Set<Integer> locationF = ImmutableSet.of(6006);
        final int carrierAId = 40292;
        final int carrierBId = 40293;
        final CarrierService carrierServiceA = createCarrierService(8001, carrierAId, locationA, locationC, locationD, locationE);
        insertCarrierServiceAndPorts(carrierServiceA);
        final CarrierService carrierServiceB = createCarrierService(8002, carrierBId, locationB, locationC, locationD, locationF);
        insertCarrierServiceAndPorts(carrierServiceB);

        //when
        List<CarrierService> services = carrierServiceDao.getCarrierServicesByPorts(locationC, locationD, carrierBId);

        //then
        assertThat(services).containsExactly(new CarrierService(carrierServiceB.getId(), carrierServiceB.getName(), carrierServiceB.getCarrierParticipantId(), null));
    }

    @Test
    public void shouldNotReturnDuplicateServices() {
        //given
        final Set<Integer> locationA = ImmutableSet.of(5001);
        final Set<Integer> locationB = ImmutableSet.of(5002);
        final Set<Integer> locationC = ImmutableSet.of(5003);
        final CarrierService carrierService = createCarrierService(9001, 56482, locationA, locationB, locationC, locationB);
        insertCarrierServiceAndPorts(carrierService);

        //when
        List<CarrierService> services = carrierServiceDao.getCarrierServicesByPorts(locationA, locationB, null);

        //then
        assertThat(services).containsExactly(new CarrierService(carrierService.getId(), carrierService.getName(), carrierService.getCarrierParticipantId(), null));
    }

    @Test
    public void shouldNotReturnServiceOfReverseOrder() {
        //given
        final Set<Integer> locationA = ImmutableSet.of(5001);
        final Set<Integer> locationB = ImmutableSet.of(5002);
        final Set<Integer> locationC = ImmutableSet.of(5003);
        final CarrierService carrierService = createCarrierService(9001, 56482, locationC, locationB, locationA);
        insertCarrierServiceAndPorts(carrierService);

        //when
        List<CarrierService> services = carrierServiceDao.getCarrierServicesByPorts(locationB, locationC, null);

        //then
        assertThat(services).isEmpty();
    }

    @SafeVarargs
    private final CarrierService createCarrierService(int serviceId, int carrierId, Set<Integer>... locationIds) {
        final int order[] = {0};
        List<ServicePort> servicePorts = Stream.of(locationIds).flatMap(Set::stream)
                .map(locationId -> new ServicePort(serviceId, 1, locationId, Direction.E, order[0]++, -1, Continent.AF))
                .collect(Collectors.toList());
        return new CarrierService(serviceId, UUID.randomUUID().toString(), carrierId, servicePorts);
    }

    private void insertCarrierServiceAndPorts(CarrierService carrierService) {
        testDataMapper.insert(carrierService);
        carrierService.getPorts().forEach(testDataMapper::insertPort);
    }

    private static final int AFRICA_TO_ASIA_CARRIER = 100000000;
    private static final int ASIA_TO_AFRICA_CARRIER = 200000000;

    private static final int AFRICA_ASIA_SERVICE_ID_1 = 999999998;
    private static final int ASIA_AFRICA_SERVICE_ID_2 = 999999999;

    private static final String AF_AS_SERVICE_NAME = "Africa To Asia Express #1";
    private static final String AS_AF_SERVICE_NAME = "Asia To Africa Express #2";

    private final static ServicePort servicePortFromAfrica = new ServicePort(AFRICA_ASIA_SERVICE_ID_1, 1, 1234, Direction.E, 1, 1, Continent.AF);
    private final static ServicePort servicePortToAsia = new ServicePort(AFRICA_ASIA_SERVICE_ID_1, 2, 2234, Direction.W, 2, 1, Continent.AS);
    private final static ServicePort servicePortFromAsia = new ServicePort(ASIA_AFRICA_SERVICE_ID_2, 2, 2234, Direction.W, 1, 1, Continent.AS);
    private final static ServicePort servicePortToAfrica = new ServicePort(ASIA_AFRICA_SERVICE_ID_2, 1, 1234, Direction.E, 2, 1, Continent.AF);

    private final static CarrierService carrierService1 = new CarrierService(AFRICA_ASIA_SERVICE_ID_1, AF_AS_SERVICE_NAME, AFRICA_TO_ASIA_CARRIER,
            Arrays.asList(servicePortFromAfrica, servicePortToAsia));
    private final static CarrierService carrierService2 = new CarrierService(ASIA_AFRICA_SERVICE_ID_2, AS_AF_SERVICE_NAME, ASIA_TO_AFRICA_CARRIER,
            Arrays.asList(servicePortFromAsia, servicePortToAfrica));

    interface TestDataMapper {

        @Insert({"INSERT INTO CountryContinents (countryId, continentCode) VALUES (#{countryId}, #{continentCode})"})
        void setupCountryToContinent(@Param("countryId") int countryId, @Param("continentCode") Continent continent);

        @Insert({"INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (#{id}, #{name}, #{carrierParticipantId})"})
        void insert(CarrierService service);

        @Insert({"INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime)",
                "VALUES (#{serviceId}, #{countryId}, #{locationId}, #{direction}, #{portOrder}, #{transitTime})"})
        void insertPort(ServicePort servicePort);

        @Delete({"DELETE FROM CarrierService"})
        void truncateServices();

        @Delete({"DELETE FROM CarrierServicePort"})
        void truncatePorts();
    }
}
