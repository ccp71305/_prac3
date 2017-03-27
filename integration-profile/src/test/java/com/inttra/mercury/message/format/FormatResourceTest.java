package com.inttra.mercury.message.format;


import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.message.resources.FormatResource;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.mockito.Mock;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;

import java.util.Random;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class FormatResourceTest {

    @Mock private static FormatDao formatDao = mock(FormatDao.class);
    private static FormatResource instance;

    @BeforeClass
    public static void before() {
        instance = new FormatResource(formatDao);
    }

    /**
     * Resource should return a status of Notfound
     */
    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    /**
     * Happy Path!
     */
    @Test
    public void getcountryById() {
        when(formatDao.getFormatById(anyInt())).thenReturn(Format.builder().id(anyInt()).build());
        Format f = instance.getFormatById("0");
        assert(f.getId() == 0);
    }

    /**
     * No data
     */
    @Test
    public void getCountryByIdNoResult() {
        expectedException.expect(WebApplicationException.class);
        expectedException.expectMessage("HTTP 404");
        when(formatDao.getFormatById(0)).thenReturn(null);
        Format f = instance.getFormatById("0");
    }

    /**
     * Bad Input
     */
    @Test
    public void getCountryByIdBadInput() {
        expectedException.expect(WebApplicationException.class);
        expectedException.expectMessage("HTTP 404");
        when(formatDao.getFormatById(0)).thenReturn(null);
        Format f = instance.getFormatById("notanumber");
    }
}
