package com.inttra.mercury.carrierservice;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class CarrierServiceDaoTest {
    private static final int AFRICA_TO_ASIA_CARRIER = 100000000;
    private static final int ASIA_TO_AFRICA_CARRIER = 200000000;
    private static final int AFRICA_ASIA_ID_1 = 999999998;
    private static final int ASIA_AFRICA_ID_2 = 999999999;
    private static final String AF_AS_SERVICE = "Africa To Asia Express #1";
    private static final String AS_AF_SERVICE = "Asia To Africa Express #2";
    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(CarrierServiceMapper.class, TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    private static CarrierServiceDao carrierServiceDao;

    // test ports
    private final static ServicePort servicePortFromAfrica = new ServicePort(AFRICA_ASIA_ID_1, 1, 1234, Direction.E, 1, 1, Continent.AF);
    private final static ServicePort servicePortToAsia = new ServicePort(AFRICA_ASIA_ID_1, 2,2234, Direction.W, 2, 1, Continent.AS);

    private final static ServicePort servicePortFromAsia = new ServicePort(ASIA_AFRICA_ID_2, 2,2234, Direction.W, 1, 1, Continent.AS);
    private final static ServicePort servicePortToAfrica = new ServicePort(ASIA_AFRICA_ID_2, 1, 1234, Direction.E, 2, 1, Continent.AF);

    @BeforeClass
    public static void before() {
        carrierServiceDao = databaseRule.getInstance(CarrierServiceDao.class);
        TestDataMapper testDataMapper = databaseRule.getInstance(TestDataMapper.class);

        testDataMapper.setupCountryToContinent(1, Continent.AF);
        testDataMapper.setupCountryToContinent(2, Continent.AS);
        CarrierService carrierService1 = new CarrierService(AFRICA_ASIA_ID_1, AF_AS_SERVICE, AFRICA_TO_ASIA_CARRIER,
                Arrays.asList(servicePortFromAfrica, servicePortToAsia));
        CarrierService carrierService2 = new CarrierService(ASIA_AFRICA_ID_2, AS_AF_SERVICE, ASIA_TO_AFRICA_CARRIER,
                Arrays.asList(servicePortFromAsia, servicePortToAfrica));
        testDataMapper.insert(carrierService1);
        testDataMapper.insert(carrierService2);
        testDataMapper.insertPort(servicePortFromAfrica);
        testDataMapper.insertPort(servicePortToAsia);
        testDataMapper.insertPort(servicePortFromAsia);
        testDataMapper.insertPort(servicePortToAfrica);
    }

    @Test
    public void shouldFindServicesByCarrierNetworkParticipantId() {
        // when
        List<CarrierService> carrierServices = carrierServiceDao.getCarrierServices(AFRICA_TO_ASIA_CARRIER);

        // then
        assertThat(carrierServices).isNotEmpty().hasSize(1);
        List<String> serviceNames = carrierServices.stream()
                .map(CarrierService::getName)
                .collect(Collectors.toList());
        assertThat(serviceNames).containsExactly(AF_AS_SERVICE);
    }

    @Test
    public void testGetServiceById() {
        //when
        CarrierService serviceById = carrierServiceDao.getServiceById(AFRICA_ASIA_ID_1);

        //then
        assertThat(serviceById).isNotNull();
        assertThat(serviceById.getId()).isEqualTo(AFRICA_ASIA_ID_1);
        assertThat(serviceById.getName()).isEqualTo(AF_AS_SERVICE);
        assertThat(serviceById.getPorts())
                .containsExactly(servicePortFromAfrica, servicePortToAsia);
    }

    @Test
    public void shouldSearchServiceByTradeLane() {
        //when
        List<CarrierService> africaToAsiaServices = carrierServiceDao.getCarrierServicesByTradeLane(AFRICA_TO_ASIA_CARRIER, Continent.AF, Continent.AS);
        List<CarrierService> asiaToAfricaServices = carrierServiceDao.getCarrierServicesByTradeLane(ASIA_TO_AFRICA_CARRIER, Continent.AS, Continent.AF);

        //then
        assertThat(africaToAsiaServices).hasSize(1);
        CarrierService africaToAsiaService = africaToAsiaServices.get(0);
        assertThat(africaToAsiaService.getId()).isEqualTo(AFRICA_ASIA_ID_1);
        assertThat(africaToAsiaService.getName()).isEqualTo(AF_AS_SERVICE);
        assertThat(africaToAsiaService.getCarrierParticipantId()).isEqualTo(AFRICA_TO_ASIA_CARRIER);

        assertThat(asiaToAfricaServices).hasSize(1);
        CarrierService asiaToAfricaService = asiaToAfricaServices.get(0);
        assertThat(asiaToAfricaService.getId()).isEqualTo(ASIA_AFRICA_ID_2);
        assertThat(asiaToAfricaService.getName()).isEqualTo(AS_AF_SERVICE);
        assertThat(asiaToAfricaService.getCarrierParticipantId()).isEqualTo(ASIA_TO_AFRICA_CARRIER);
    }

    interface TestDataMapper {
        @Insert({"INSERT INTO CountryContinents (countryId, continentCode) VALUES (#{countryId}, #{continentCode})"})
        void setupCountryToContinent(@Param("countryId") int countryId, @Param("continentCode") Continent continent);

        @Insert({"INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (#{id}, #{name}, #{carrierParticipantId})"})
        void insert(CarrierService service);

        @Insert({"INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime)",
                "VALUES (#{serviceId}, #{countryId}, #{locationId}, #{direction}, #{portOrder}, #{transitTime})"})
        void insertPort(ServicePort servicePort);
    }
}
