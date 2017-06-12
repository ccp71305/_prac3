package com.inttra.mercury.authentication.persistence;

import com.inttra.mercury.authentication.persistence.mapper.aurora.AuthenticationMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

/**
 *
 */
public class AuthenticationDaoTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(AuthenticationMapper.class),
          Collections.emptyList()
    );

    @Test
    public void createClient() throws Exception {
    }

    @Test
    public void updateClient() throws Exception {
    }

    @Test
    public void getAllClients() throws Exception {
    }

    @Test
    public void getClient() throws Exception {
    }

}