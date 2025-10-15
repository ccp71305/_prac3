package com.inttra.mercury.carrierservice;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.carrierservice.resources.CarrierServiceResource;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import jakarta.ws.rs.WebApplicationException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class CarrierServiceResourceTest {
    private static CarrierServiceDao carrierServiceDao;
    private static GeographyDao geographyDao;

    private static CarrierServiceResource carrierServiceResource;
    private static int carrierNetworkParticipantId = 120;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(CarrierServiceMapper.class, GeographyMapper.class, CountryToContinentMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.GEOGRAPHY
    );

    @BeforeClass
    public static void setUp() {
        carrierServiceDao = databaseRule.getInstance(CarrierServiceDao.class);
        geographyDao = databaseRule.getInstance(GeographyDao.class);
        carrierServiceResource = new CarrierServiceResource(carrierServiceDao, geographyDao);
    }

    @Test
    public void shouldAcceptOptionallyTradeLane() {
        // TL is pass as Null
        List<CarrierService> carrierServiceList = carrierServiceResource.getServices(null, null, carrierNetworkParticipantId, null, null);
        assertThat(carrierServiceList != null);
        assertThat(carrierServiceList.isEmpty());
    }

    @Test
    public void shouldAcceptValidTradeLaneParameter() {
        String tradeLane = "AS-AS";
        List<CarrierService> carrierServiceList = carrierServiceResource.getServices(null, null, carrierNetworkParticipantId, tradeLane, null);
        assertThat(carrierServiceList != null);
        assertThat(carrierServiceList.isEmpty());
    }

    @Test
    public void shouldReturnPortsByService() {
        int serviceId = 150;
        String tradeLane = "AS-AS";
        List<ServicePort> servicePortList = carrierServiceResource.getServicePorts(serviceId, tradeLane);
        assertThat(servicePortList != null);
        assertThat(servicePortList.isEmpty());
    }

    @Test
    public void shouldReturnServicesByName() throws IOException {
        // Pass random servicename
        List<CarrierService> carrierServiceList = carrierServiceResource.getServices(null, null, carrierNetworkParticipantId, null, "RANDOM");
        assertThat(carrierServiceList != null);
        assertThat(carrierServiceList.isEmpty());
    }

    @Test
    public void shouldReturnServicesByPorts() throws IOException {
        int loadLocationId = 24522;
        int dischargeLocationId = 22339;
        List<CarrierService> carrierServiceList = carrierServiceResource.getServices(loadLocationId, dischargeLocationId, carrierNetworkParticipantId, null, null);
        assertThat(carrierServiceList != null);
        assertThat(carrierServiceList.isEmpty());
    }

    @Test(expected = WebApplicationException.class)
    public void shouldFailOnTradelaneParameterWithExtras() throws IOException {
        int loadLocationId = 24522;
        String tradeLane = "AS-AS";
        carrierServiceResource.getServices(loadLocationId, null, carrierNetworkParticipantId, tradeLane, null);
    }

    @Test(expected = WebApplicationException.class)
    public void shouldFailOnNameParameterWithExtras() throws IOException {
        int loadLocationId = 24522;
        carrierServiceResource.getServices(loadLocationId, null, carrierNetworkParticipantId, null, "AS-AS");
    }

    @Test(expected = WebApplicationException.class)
    public void shouldFailOnLoadParameterWithoutDischarge() throws IOException {
        int loadLocationId = 24522;
        carrierServiceResource.getServices(loadLocationId, null, carrierNetworkParticipantId, null, null);
    }

    @Test(expected = WebApplicationException.class)
    public void shouldFailOnDischargeParameterWithoutLoad() throws IOException {
        int dischargeLocationId = 24522;
        carrierServiceResource.getServices(null, dischargeLocationId, carrierNetworkParticipantId, null, null);
    }
}
