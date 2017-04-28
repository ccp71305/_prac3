package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import org.junit.*;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Created by rnd001 on 4/28/2017.
 */
public class GeographyDaoTest {

    private static GeographyDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(GeographyMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(GeographyDao.class);
    }

    @Test
    public void getAllGeography() throws Exception {
        List<Geography> geographyList = persistenceLayer.getAllGeography();
    }

    @Test
    public void getGeography() throws Exception {
    }

}