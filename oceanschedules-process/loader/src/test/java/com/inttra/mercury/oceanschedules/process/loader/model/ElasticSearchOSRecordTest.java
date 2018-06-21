package com.inttra.mercury.oceanschedules.process.loader.model;

import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mockit.integration.junit4.JMockit;
import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class ElasticSearchOSRecordTest {

    private ElasticSearchOSRecord elasticSearchOSRecord;
    private String stringValue;
    private List<Map<String, Object>> legs = new ArrayList<>();
    private String stringValue2;
    private List<Map<String, Object>> legs2 = new ArrayList<>();

    @Before
    public void setUp() {
        Map<String, Object> leg = new HashMap<>();
        leg.put("key1", "value1");
        leg.put("key2", "value2");
        legs.add(leg);
        stringValue = "test";

        Map<String, Object> leg2 = new HashMap<>();
        leg2.put("key3", "value3");
        leg2.put("key4", "value4");
        legs2.add(leg2);
        stringValue2 = "another test";

        elasticSearchOSRecord = ModelHelper.createElasticSearchOSRecord(stringValue, legs);
    }

    @Test
    public void getSchedule_id() {
        assertEquals(stringValue, elasticSearchOSRecord.getSchedule_id());
    }

    @Test
    public void getCarrier_id() {
        assertEquals(stringValue, elasticSearchOSRecord.getCarrier_id());
    }

    @Test
    public void getCompany_name() {
        assertEquals(stringValue, elasticSearchOSRecord.getCompany_name());
    }

    @Test
    public void getVessel_name() {
        assertEquals(stringValue, elasticSearchOSRecord.getVessel_name());
    }

    @Test
    public void getVoyage_number() {
        assertEquals(stringValue, elasticSearchOSRecord.getVoyage_number());
    }

    @Test
    public void getLloyds_number() {
        assertEquals(stringValue, elasticSearchOSRecord.getLloyds_number());
    }

    @Test
    public void getLoad_port_id() {
        assertEquals(stringValue, elasticSearchOSRecord.getLoad_port_id());
    }

    @Test
    public void getLoad_port_description() {
        assertEquals(stringValue, elasticSearchOSRecord.getLoad_port_description());
    }

    @Test
    public void getLoad_port_un_code() {
        assertEquals(stringValue, elasticSearchOSRecord.getLoad_port_un_code());
    }

    @Test
    public void getLoad_departure_date() {
        assertEquals(stringValue, elasticSearchOSRecord.getLoad_departure_date());
    }

    @Test
    public void getDestination_port_id() {
        assertEquals(stringValue, elasticSearchOSRecord.getDestination_port_id());
    }

    @Test
    public void getDestination_port_description() {
        assertEquals(stringValue, elasticSearchOSRecord.getDestination_port_description());
    }

    @Test
    public void getDestination_port_un_code() {
        assertEquals(stringValue, elasticSearchOSRecord.getDestination_port_un_code());
    }

    @Test
    public void getDestination_arrival_date() {
        assertEquals(stringValue, elasticSearchOSRecord.getDestination_arrival_date());
    }

    @Test
    public void getService_name() {
        assertEquals(stringValue, elasticSearchOSRecord.getService_name());
    }

    @Test
    public void getLegs() {
        assertEquals(legs, elasticSearchOSRecord.getLegs());
    }

    @Test
    public void setSchedule_id() {
        elasticSearchOSRecord.setSchedule_id(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getSchedule_id());
    }

    @Test
    public void setCarrier_id() {
        elasticSearchOSRecord.setCarrier_id(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getCarrier_id());
    }

    @Test
    public void setCompany_name() {
        elasticSearchOSRecord.setCompany_name(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getCompany_name());
    }

    @Test
    public void setVessel_name() {
        elasticSearchOSRecord.setVessel_name(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getVessel_name());
    }

    @Test
    public void setVoyage_number() {
        elasticSearchOSRecord.setVoyage_number(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getVoyage_number());
    }

    @Test
    public void setLloyds_number() {
        elasticSearchOSRecord.setLloyds_number(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLloyds_number());
    }

    @Test
    public void setLoad_port_id() {
        elasticSearchOSRecord.setLoad_port_id(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLoad_port_id());
    }

    @Test
    public void setLoad_port_description() {
        elasticSearchOSRecord.setLoad_port_description(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLoad_port_description());
    }

    @Test
    public void setLoad_port_un_code() {
        elasticSearchOSRecord.setLoad_port_un_code(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLoad_port_un_code());
    }

    @Test
    public void setLoad_departure_date() {
        elasticSearchOSRecord.setLoad_departure_date(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLoad_departure_date());
    }

    @Test
    public void setDestination_port_id() {
        elasticSearchOSRecord.setDestination_port_id(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getDestination_port_id());
    }

    @Test
    public void setDestination_port_description() {
        elasticSearchOSRecord.setDestination_port_description(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getDestination_port_description());
    }

    @Test
    public void setDestination_port_un_code() {
        elasticSearchOSRecord.setDestination_port_un_code(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getDestination_port_un_code());
    }

    @Test
    public void setDestination_arrival_date() {
        elasticSearchOSRecord.setDestination_arrival_date(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getDestination_arrival_date());
    }

    @Test
    public void setService_name() {
        elasticSearchOSRecord.setService_name(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getService_name());
    }

    @Test
    public void setLegs() {
        elasticSearchOSRecord.setLegs(legs2);
        assertEquals(legs2, elasticSearchOSRecord.getLegs());
    }

    /**
     * Test new instance with all inputs
     */
    @Test
    public void newInstanceWithAllInputs() {
        ElasticSearchOSRecord elasticSearchOSRecord2 = new ElasticSearchOSRecord(
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                stringValue2,
                legs2);
        assertEquals(stringValue2, elasticSearchOSRecord2.getService_name());
        assertEquals(legs2, elasticSearchOSRecord2.getLegs());
    }
}
