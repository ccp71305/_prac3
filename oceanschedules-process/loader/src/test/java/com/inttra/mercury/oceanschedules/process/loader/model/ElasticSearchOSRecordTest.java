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
        assertEquals(stringValue, elasticSearchOSRecord.getSCHEDULE_ID());
    }

    @Test
    public void getCarrier_id() {
        assertEquals(stringValue, elasticSearchOSRecord.getCARRIER_ID());
    }

    @Test
    public void getCompany_name() {
        assertEquals(stringValue, elasticSearchOSRecord.getCOMPANY_NAME());
    }

    @Test
    public void getVessel_name() {
        assertEquals(stringValue, elasticSearchOSRecord.getVESSEL_NAME());
    }

    @Test
    public void getVoyage_number() {
        assertEquals(stringValue, elasticSearchOSRecord.getVOYAGE_NUMBER());
    }

    @Test
    public void getLloyds_number() {
        assertEquals(stringValue, elasticSearchOSRecord.getLLOYDS_NUMBER());
    }

    @Test
    public void getLoad_port_id() {
        assertEquals(stringValue, elasticSearchOSRecord.getLOAD_PORT_ID());
    }

    @Test
    public void getLoad_port_description() {
        assertEquals(stringValue, elasticSearchOSRecord.getLOAD_PORT_DESCRIPTION());
    }

    @Test
    public void getLoad_port_un_code() {
        assertEquals(stringValue, elasticSearchOSRecord.getLOAD_PORT_UN_CODE());
    }

    @Test
    public void getLoad_departure_date() {
        assertEquals(stringValue, elasticSearchOSRecord.getLOAD_DEPARTURE_DATE());
    }

    @Test
    public void getDestination_port_id() {
        assertEquals(stringValue, elasticSearchOSRecord.getDESTINATION_PORT_ID());
    }

    @Test
    public void getDestination_port_description() {
        assertEquals(stringValue, elasticSearchOSRecord.getDESTINATION_PORT_DESCRIPTION());
    }

    @Test
    public void getDestination_port_un_code() {
        assertEquals(stringValue, elasticSearchOSRecord.getDESTINATION_PORT_UN_CODE());
    }

    @Test
    public void getDestination_arrival_date() {
        assertEquals(stringValue, elasticSearchOSRecord.getDESTINATION_ARRIVAL_DATE());
    }

    @Test
    public void getService_name() {
        assertEquals(stringValue, elasticSearchOSRecord.getSERVICE_NAME());
    }

    @Test
    public void getLegs() {
        assertEquals(legs, elasticSearchOSRecord.getLEGS());
    }

    @Test
    public void setSchedule_id() {
        elasticSearchOSRecord.setSCHEDULE_ID(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getSCHEDULE_ID());
    }

    @Test
    public void setCarrier_id() {
        elasticSearchOSRecord.setCARRIER_ID(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getCARRIER_ID());
    }

    @Test
    public void setCompany_name() {
        elasticSearchOSRecord.setCOMPANY_NAME(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getCOMPANY_NAME());
    }

    @Test
    public void setVessel_name() {
        elasticSearchOSRecord.setVESSEL_NAME(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getVESSEL_NAME());
    }

    @Test
    public void setVoyage_number() {
        elasticSearchOSRecord.setVOYAGE_NUMBER(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getVOYAGE_NUMBER());
    }

    @Test
    public void setLloyds_number() {
        elasticSearchOSRecord.setLLOYDS_NUMBER(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLLOYDS_NUMBER());
    }

    @Test
    public void setLoad_port_id() {
        elasticSearchOSRecord.setLOAD_PORT_ID(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLOAD_PORT_ID());
    }

    @Test
    public void setLoad_port_description() {
        elasticSearchOSRecord.setLOAD_PORT_DESCRIPTION(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLOAD_PORT_DESCRIPTION());
    }

    @Test
    public void setLoad_port_un_code() {
        elasticSearchOSRecord.setLOAD_PORT_UN_CODE(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLOAD_PORT_UN_CODE());
    }

    @Test
    public void setLoad_departure_date() {
        elasticSearchOSRecord.setLOAD_DEPARTURE_DATE(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getLOAD_DEPARTURE_DATE());
    }

    @Test
    public void setDestination_port_id() {
        elasticSearchOSRecord.setDESTINATION_PORT_ID(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getDESTINATION_PORT_ID());
    }

    @Test
    public void setDestination_port_description() {
        elasticSearchOSRecord.setDESTINATION_PORT_DESCRIPTION(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getDESTINATION_PORT_DESCRIPTION());
    }

    @Test
    public void setDestination_port_un_code() {
        elasticSearchOSRecord.setDESTINATION_PORT_UN_CODE(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getDESTINATION_PORT_UN_CODE());
    }

    @Test
    public void setDestination_arrival_date() {
        elasticSearchOSRecord.setDESTINATION_ARRIVAL_DATE(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getDESTINATION_ARRIVAL_DATE());
    }

    @Test
    public void setService_name() {
        elasticSearchOSRecord.setSERVICE_NAME(stringValue2);
        assertEquals(stringValue2, elasticSearchOSRecord.getSERVICE_NAME());
    }

    @Test
    public void setLegs() {
        elasticSearchOSRecord.setLEGS(legs2);
        assertEquals(legs2, elasticSearchOSRecord.getLEGS());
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
        assertEquals(stringValue2, elasticSearchOSRecord2.getSERVICE_NAME());
        assertEquals(legs2, elasticSearchOSRecord2.getLEGS());
    }
}
