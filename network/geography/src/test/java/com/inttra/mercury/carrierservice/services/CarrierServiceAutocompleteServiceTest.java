package com.inttra.mercury.carrierservice.services;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.carrierservice.TestDataMapper;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.CarrierServiceAutocomplete;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.Continent;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class CarrierServiceAutocompleteServiceTest {

        private static final int COUNTRY_ID_BELGIUM = 1863;
        private static final int COUNTRY_ID_MEXICO = 1999;
        private static final int COUNTRY_ID_JAPAN = 1956;

        @ClassRule
        public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
                        Arrays.asList(CarrierServiceMapper.class, TestDataMapper.class),
                        Collections.emptyList(),
                        ServiceName.NETWORK_PARTICIPANT);

        private static TestDataMapper testDataMapper;
        private static CarrierServiceAutocompleteService carrierServiceAutocompleteService;

        @BeforeClass
        public static void beforeAll() {
                testDataMapper = databaseRule.getInstance(TestDataMapper.class);
                carrierServiceAutocompleteService = databaseRule.getInstance(CarrierServiceAutocompleteService.class);

                testDataMapper.setupCountryToContinent(COUNTRY_ID_MEXICO, Continent.NA);
                testDataMapper.setupCountryToContinent(COUNTRY_ID_JAPAN, Continent.AS);
                testDataMapper.setupCountryToContinent(COUNTRY_ID_BELGIUM, Continent.EU);
        }

        @Before
        public void beforeEach() {
                testDataMapper.truncatePorts();
                testDataMapper.truncateServices();
        }

        @Test
        public void shouldCreateValidCarrierServiceAutocomplete() {
                // given
                final ServicePort.ServicePortBuilder portEU = createServicePortBuilder(COUNTRY_ID_BELGIUM);
                final ServicePort.ServicePortBuilder portAS = createServicePortBuilder(COUNTRY_ID_JAPAN);
                final ServicePort.ServicePortBuilder portNA = createServicePortBuilder(COUNTRY_ID_MEXICO);
                final CarrierService carrierService1 = createCarrierService(9001, 56482,
                                portAS, portAS, portAS, portEU, portAS, portNA, portNA);
                final CarrierService carrierService2 = createCarrierService(9002, 56483,
                                portNA, portNA, portAS, portAS, portAS, portNA);
                Stream.of(carrierService1, carrierService2).forEach(this::insertCarrierServiceAndPorts);

                // when
                final List<CarrierServiceAutocomplete> carrierServiceAutocompletes = carrierServiceAutocompleteService
                                .getCarrierServiceAutocompletes();

                // then
                assertThat(carrierServiceAutocompletes).isEqualTo(Arrays.asList(
                                CarrierServiceAutocomplete.builder()
                                                .serviceId(carrierService1.getId())
                                                .serviceName(carrierService1.getName())
                                                .carrierId(carrierService1.getCarrierParticipantId())
                                                .squashedTradeLane(Arrays.asList(Continent.AS, Continent.AS,
                                                                Continent.EU, Continent.AS,
                                                                Continent.NA, Continent.NA))
                                                .build(),
                                CarrierServiceAutocomplete.builder()
                                                .serviceId(carrierService2.getId())
                                                .serviceName(carrierService2.getName())
                                                .carrierId(carrierService2.getCarrierParticipantId())
                                                .squashedTradeLane(Arrays.asList(Continent.NA, Continent.NA,
                                                                Continent.AS, Continent.AS, Continent.NA))
                                                .build()));
        }

        private ServicePort.ServicePortBuilder createServicePortBuilder(int countryId) {
                return ServicePort.builder()
                                .countryId(countryId)
                                .serviceId(0)
                                .transitTime(-1)
                                .direction(Direction.E)
                                .portOrder(0)
                                .locationId(new Random().nextInt());
        }

        private CarrierService createCarrierService(int serviceId, int carrierId,
                        ServicePort.ServicePortBuilder... portBuilders) {
                final List<ServicePort> ports = IntStream.range(0, portBuilders.length)
                                .mapToObj(portOrder -> portBuilders[portOrder].serviceId(serviceId).portOrder(portOrder)
                                                .build())
                                .collect(toList());
                return CarrierService.builder()
                                .id(serviceId)
                                .name(UUID.randomUUID().toString())
                                .carrierParticipantId(carrierId)
                                .ports(ports)
                                .build();
        }

        private void insertCarrierServiceAndPorts(CarrierService carrierService) {
                testDataMapper.insert(carrierService);
                carrierService.getPorts().forEach(testDataMapper::insertPort);
        }
}
