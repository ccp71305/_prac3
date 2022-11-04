package com.inttra.mercury.carrierservice;

import com.inttra.mercury.base.GuiceDatabaseRule;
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

import javax.ws.rs.WebApplicationException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CarrierServiceResourceTest {
    private static CarrierServiceDao carrierServiceDao;
    private static GeographyDao geographyDao;

    private static CarrierServiceResource carrierServiceResource;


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
    public void shouldAcceptOptionallyTradeLane() throws IOException {
        List<CarrierService> carrierServiceList = carrierServiceResource.getServices(null, null, 120, null, null);
        assertThat(carrierServiceList != null);
        assertThat(carrierServiceList.isEmpty());
    }

    @Test
    public void shouldAcceptValidTradeLaneParameter() throws IOException {
        List<CarrierService> carrierServiceList = carrierServiceResource.getServices(null, null, 120, "AS-AS", null);
        assertThat(carrierServiceList != null);
        assertThat(carrierServiceList.isEmpty());
    }

    @Test
    public void shouldReturnPortsByService() throws IOException {
        List<ServicePort> servicePortList = carrierServiceResource.getServicePorts(150, "AS-AS");
        assertThat(servicePortList != null);
        assertThat(servicePortList.isEmpty());
    }

    @Test
    public void shouldReturnServicesByName() throws IOException {
        List<CarrierService> carrierServiceList = carrierServiceResource.getServices(null, null, 120, null, "RANDOM");
        assertThat(carrierServiceList != null);
        assertThat(carrierServiceList.isEmpty());
    }

    @Test
    public void shouldReturnServicesByPorts() throws IOException {
        List<CarrierService> carrierServiceList = carrierServiceResource.getServices(24522, 22339, 120, null, null);
        assertThat(carrierServiceList != null);
        assertThat(carrierServiceList.isEmpty());
    }

    @Test(expected = WebApplicationException.class)
    public void shouldFailOnTradelaneParameterWithExtras() throws IOException {
        carrierServiceResource.getServices(24522, null, 120, "AS-AS", null);
    }

    @Test(expected = WebApplicationException.class)
    public void shouldFailOnNameParameterWithExtras() throws IOException {
        carrierServiceResource.getServices(24522, null, 120, null, "AS-AS");
    }

    @Test(expected = WebApplicationException.class)
    public void shouldFailOnLoadParameterWithoutDischarge() throws IOException {
        carrierServiceResource.getServices(14525, null, 120, null, null);
    }

    @Test(expected = WebApplicationException.class)
    public void shouldFailOnDischargeParameterWithoutLoad() throws IOException {
        carrierServiceResource.getServices(null, 14525, 120, null, null);
    }
}
