package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EdifactVoyageTest {
    private EdifactVoyage edifactVoyage;

    @Before
    public void setUp() throws Exception {
        edifactVoyage = new EdifactVoyage();
        edifactVoyage.setVoyageType("A");
        edifactVoyage.setVoyageValue("B");
    }

    @Test
    public void setVoyageType() {
        edifactVoyage.setVoyageType("1");
        assertEquals(edifactVoyage.getVoyageType(), "1");
    }

    @Test
    public void setVoyageValue() {
        edifactVoyage.setVoyageValue("1");
        assertEquals(edifactVoyage.getVoyageValue(), "1");
    }

    @Test
    public void getVoyageType() {
        assertEquals(edifactVoyage.getVoyageType(), "A");
    }

    @Test
    public void getVoyageValue() {
        assertEquals(edifactVoyage.getVoyageValue(), "B");
    }
}