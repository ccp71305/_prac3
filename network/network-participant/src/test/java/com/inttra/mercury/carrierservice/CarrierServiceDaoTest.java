package com.inttra.mercury.carrierservice;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class CarrierServiceDaoTest {
    public static final int CARRIER_PARTICIPANT_ID_1 = 100000000;
    public static final int CARRIER_PARTICIPANT_ID_2 = 200000000;
    public static final int SERVICE_ID_1 = 999999998;
    public static final int SERVICE_ID_2 = 999999999;
    public static final String CARRIER_SERVICE_1 = "Carrier Service #1";
    public static final String CARRIER_SERVICE_2 = "Carrier Service #2";
    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(CarrierServiceMapper.class, TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    private static CarrierServiceDao carrierServiceDao;
    private static TestDataMapper testDataMapper;

    // test ports
    private final ServicePort servicePort1 = new ServicePort(SERVICE_ID_1, 1234, Direction.E, 1, 1);
    private final ServicePort servicePort2 = new ServicePort(SERVICE_ID_1, 1234, Direction.W, 2, 1);

    @BeforeClass
    public static void before() {
        carrierServiceDao = databaseRule.getInstance(CarrierServiceDao.class);
        testDataMapper = databaseRule.getInstance(TestDataMapper.class);
    }

    @Before
    public void setUp() {
        CarrierService carrierService1 = new CarrierService(SERVICE_ID_1, CARRIER_SERVICE_1, CARRIER_PARTICIPANT_ID_1,
                Arrays.asList(servicePort1, servicePort2));
        CarrierService carrierService2 = new CarrierService(SERVICE_ID_2, CARRIER_SERVICE_2, CARRIER_PARTICIPANT_ID_2,
                Collections.singletonList(servicePort1));
        testDataMapper.insert(carrierService1);
        testDataMapper.insert(carrierService2);
        testDataMapper.insertPort(servicePort1);
        testDataMapper.insertPort(servicePort2);
    }

    @After
    public void tearDown() {
        testDataMapper.deletePort(SERVICE_ID_1);
        testDataMapper.deletePort(SERVICE_ID_2);
        testDataMapper.delete(CARRIER_PARTICIPANT_ID_1);
        testDataMapper.delete(CARRIER_PARTICIPANT_ID_2);
    }

    @Test
    public void shouldFindServicesByCarrierNetworkParticipantId() {
        // when
        List<CarrierService> carrierServices = carrierServiceDao.getCarrierServices(CARRIER_PARTICIPANT_ID_1);

        // then
        assertThat(carrierServices).isNotEmpty().hasSize(1);
        List<String> serviceNames = carrierServices.stream()
                .map(CarrierService::getName)
                .collect(Collectors.toList());
        assertThat(serviceNames).containsExactly(CARRIER_SERVICE_1);
    }

    @Test
    public void testGetServiceById() {
        //when
        CarrierService serviceById = carrierServiceDao.getServiceById(SERVICE_ID_1);

        //then
        assertThat(serviceById).isNotNull();
        assertThat(serviceById.getId()).isEqualTo(SERVICE_ID_1);
        assertThat(serviceById.getName()).isEqualTo(CARRIER_SERVICE_1);
        assertThat(serviceById.getPorts())
                .containsExactly(servicePort1, servicePort2);
    }

    interface TestDataMapper {
        @Insert({"INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (#{id}, #{name}, #{carrierParticipantId})"})
        void insert(CarrierService service);

        @Insert({"INSERT INTO CarrierServicePort (serviceId, locationId, direction, portOrder, transitTime)",
                "VALUES (#{serviceId}, #{locationId}, #{direction}, #{portOrder}, #{transitTime})"})
        void insertPort(ServicePort servicePort);

        @Delete("DELETE FROM CarrierService WHERE carrierParticipantId = #{carrierParticipantId}")
        void delete(@Param("carrierParticipantId") int carrierParticipantId);

        @Delete("DELETE FROM CarrierServicePort WHERE serviceId = #{serviceId}")
        void deletePort(@Param("serviceId") int serviceId);
    }
}
