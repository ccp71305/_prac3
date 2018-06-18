package com.inttra.mercury.menus.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.users.persistence.UserDao;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class MenuResourceTest {

    private static MenuResource menuResource;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        menuResource = databaseRule.getInstance(MenuResource.class);
    }

    @Test
    public void getMenuItems() {
        System.out.println(menuResource.getMenuItems(null));
    }

    @Test
    public void getHeaderItems() {
        System.out.println(menuResource.getHeaderItems(null));
    }
}